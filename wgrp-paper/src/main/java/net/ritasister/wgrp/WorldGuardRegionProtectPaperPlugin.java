package net.ritasister.wgrp;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.ritasister.wgrp.api.WorldGuardRegionProtect;
import net.ritasister.wgrp.api.config.provider.ConfigProvider;
import net.ritasister.wgrp.api.config.provider.MessageProvider;
import net.ritasister.wgrp.api.config.version.ConfigVersionReader;
import net.ritasister.wgrp.api.config.version.VersionChecker;
import net.ritasister.wgrp.api.manager.RegionAdapterManager;
import net.ritasister.wgrp.api.manager.regions.RegionAction;
import net.ritasister.wgrp.api.messaging.MessagingService;
import net.ritasister.wgrp.api.metadata.WorldGuardRegionProtectMetadata;
import net.ritasister.wgrp.api.model.entity.EntityCheckType;
import net.ritasister.wgrp.api.model.permissions.PermissionCheck;
import net.ritasister.wgrp.api.platform.Platform;
import net.ritasister.wgrp.handler.CommandHandler;
import net.ritasister.wgrp.handler.ListenerHandler;
import net.ritasister.wgrp.handler.TaskHandler;
import net.ritasister.wgrp.loader.PluginDisabler;
import net.ritasister.wgrp.loader.WGRPCompatibilityCheck;
import net.ritasister.wgrp.loader.plugin.LoadPlaceholderAPI;
import net.ritasister.wgrp.loader.plugin.LoadWorldGuard;
import net.ritasister.wgrp.manager.region.RegionAdapterManagerPaper;
import net.ritasister.wgrp.manager.tools.ToolsAdapterManagerPaper;
import net.ritasister.wgrp.model.PlayerPermissionsImpl;
import net.ritasister.wgrp.plugin.AbstractWorldGuardRegionProtectPlugin;
import net.ritasister.wgrp.rslibs.core.RSApiImpl;
import net.ritasister.wgrp.rslibs.updater.UpdateDownloaderGitHub;
import net.ritasister.wgrp.rslibs.updater.UpdateNotify;
import net.ritasister.wgrp.rslibs.worldguard.CheckIntersection;
import net.ritasister.wgrp.rslibs.worldguard.UtilCommandWE;
import net.ritasister.wgrp.rslibs.worldguard.UtilWEImpl;
import net.ritasister.wgrp.util.config.files.Config;
import net.ritasister.wgrp.util.config.files.Messages;
import net.ritasister.wgrp.util.config.files.UpdateFile;
import net.ritasister.wgrp.util.config.loader.ConfigLoader;
import net.ritasister.wgrp.util.config.provider.MessagesProvider;
import net.ritasister.wgrp.util.config.provider.ZonedDateProvider;
import net.ritasister.wgrp.util.config.version.ConfigCheckVersion;
import net.ritasister.wgrp.util.config.version.ConfigVersionReaderImpl;
import net.ritasister.wgrp.util.config.version.MessageCheckVersion;
import net.ritasister.wgrp.util.config.version.VersionUpdateService;
import net.ritasister.wgrp.util.file.config.ConfigType;
import net.ritasister.wgrp.util.schedulers.FoliaRunnable;
import net.ritasister.wgrp.util.utility.UtilityClass;
import net.ritasister.wgrp.util.utility.platform.PlatformDetector;
import net.ritasister.wgrp.util.utility.version.MinecraftVersionChecker;
import org.bstats.bukkit.Metrics;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

public class WorldGuardRegionProtectPaperPlugin extends AbstractWorldGuardRegionProtectPlugin {

    private final WGRPBootstrap bootstrap;

    // --- Platform ---
    private PlatformDetector platformDetector;

    // --- Adventure ---
    private BukkitAudiences adventure;

    // --- Metadata / API ---
    private WorldGuardRegionProtectMetadata wgrpMetadata;
    private RSApiImpl rsApi;
    private PlayerPermissionsImpl playerPermissions;

    // --- Managers ---
    private RegionAction regionAction;
    private RegionAdapterManagerPaper regionAdapter;
    private ToolsAdapterManagerPaper toolsAdapter;

    // --- WorldGuard ---
    private CheckIntersection checkIntersection;
    private UtilWEImpl playerUtilWE;

    // --- Gameplay ---
    private List<UUID> spyLog;
    private EntityCheckType<Entity, EntityType> entityCheckType;
    private MessagingService<Player> messagingService;

    // --- Registries ---
    private Map<Class<? extends Listener>, Listener> listenerHandlerMap;
    private Map<String, CommandExecutor> commandMap;
    private Map<Class<? extends FoliaRunnable>, FoliaRunnable> taskMap;

    // --- Updater ---
    private UpdateDownloaderGitHub downloader;
    private UpdateNotify updateNotify;

    // --- Version ---
    private MinecraftVersionChecker versionCheck;

    // --- Configuration ---
    private ConfigLoader configLoader;
    private ConfigProvider<WorldGuardRegionProtectPaperPlugin, Config> configProvider;
    private MessageProvider<WorldGuardRegionProtectPaperPlugin, Messages> messageProvider;

    public WorldGuardRegionProtectPaperPlugin(@NotNull WorldGuardRegionProtectPaperBase wgrpBase) {
        this.bootstrap = new WGRPBootstrap(wgrpBase, this);
    }

    // =========================================================
    // Lifecycle
    // =========================================================
    public void onEnable() {
        // --- Infrastructure ---
        load();

        this.adventure = BukkitAudiences.create(this.bootstrap.getLoader());

        initializeMaps();
        loadConfigsAndMessages();
        initializeCoreServices();

        // --- Compatibility ---
        if (compatibleChecking()) {
            return;
        }

        // --- Integrations ---
        initializeMetrics();
        loadPluginIntegrations();

        // --- Features ---
        initializeTasks();
        registerCommands();
        registerListeners();

        // --- WorldGuard ---
        initializeAdapters();
        initializeWorldEdit();

        // --- Startup ---
        logStartupTime();
    }

    public void onDisable() {
        try {
            unLoad();
        } catch (Exception exception) {
            this.getLogger().severe(
                    "Failed to unload resources: ",
                    exception
            );
        }

        configProvider.get().saveConfigFiles();

        this.getLogger().info("Saved complete. Good luck and thanks for using WorldGuardRegionProtect!");
    }

    // =========================================================
    // Infrastructure
    // =========================================================
    private void initializeMaps() {
        this.listenerHandlerMap = new HashMap<>();
        this.commandMap = new HashMap<>();
        this.taskMap = new HashMap<>();
    }

    private void loadConfigsAndMessages() {
        this.configProvider = new net.ritasister.wgrp.util.config.provider.ConfigProvider();
        this.messageProvider = new MessagesProvider();

        this.configLoader = configLoader();
        this.configLoader.loadFiles(this);
    }

    private void initializeCoreServices() {
        this.versionCheck = new MinecraftVersionChecker(this.bootstrap);

        this.spyLog = new ArrayList<>();

        this.rsApi = new RSApiImpl(this);
        this.playerPermissions = new PlayerPermissionsImpl();

        this.downloader = new UpdateDownloaderGitHub(this);
        this.updateNotify = new UpdateNotify(this);
    }

    // =========================================================
    // Compatibility
    // =========================================================
    private boolean compatibleChecking() {
        final MinecraftVersionChecker versionChecker = this.versionCheck;
        this.platformDetector = new PlatformDetector(this.getLogger());
        final PluginDisabler pluginDisabler = new PluginDisabler(this);
        final WGRPCompatibilityCheck compatibilityCheck =
                new WGRPCompatibilityCheck(
                        versionChecker,
                        platformDetector,
                        pluginDisabler
                );

        return !compatibilityCheck.performCompatibilityChecks();
    }

    // =========================================================
    // Integrations
    // =========================================================
    private void initializeMetrics() {
        final int pluginId = 12975;
        new Metrics(this.bootstrap.getLoader(), pluginId);
    }

    private void loadPluginIntegrations() {
        final LoadWorldGuard loadWorldGuard = new LoadWorldGuard(this);
        loadWorldGuard.loadPlugin();

        final LoadPlaceholderAPI loadPlaceholderAPI = new LoadPlaceholderAPI(this);
        loadPlaceholderAPI.loadPlugin();
    }

    // =========================================================
    // Features
    // =========================================================

    private void initializeTasks() {
        new TaskHandler(this).handle();
    }

    private void registerCommands() {
        new CommandHandler(this).handle();
    }

    private void registerListeners() {
        new ListenerHandler(this).handle();
    }

    // =========================================================
    // WorldGuard
    // =========================================================
    private void initializeAdapters() {
        this.regionAdapter = new RegionAdapterManagerPaper();
        this.toolsAdapter = new ToolsAdapterManagerPaper();
    }

    private void initializeWorldEdit() {
        this.playerUtilWE = new UtilWEImpl(this);
        this.checkIntersection = playerUtilWE.setUpWorldGuardVersionSeven();
    }

    // =========================================================
    // Configuration
    // =========================================================

    private @NonNull ConfigLoader configLoader() {
        final VersionUpdateService versionUpdateService = getVersionUpdateService();

        final VersionChecker<WorldGuardRegionProtectPaperPlugin> configCheckVersion = new ConfigCheckVersion(versionUpdateService);
        final VersionChecker<WorldGuardRegionProtectPaperPlugin> langCheckVersion = new MessageCheckVersion(versionUpdateService);

        return new ConfigLoader(
                configProvider,
                messageProvider,
                configCheckVersion,
                langCheckVersion
        );
    }

    @Contract("-> new")
    private @NonNull VersionUpdateService getVersionUpdateService() {
        final ConfigVersionReader<ConfigType, YamlConfiguration> versionReader = new ConfigVersionReaderImpl();
        final ZonedDateProvider dateProvider = new ZonedDateProvider();
        final UpdateFile updateFile = new UpdateFile(dateProvider);

        return new VersionUpdateService(
                versionReader,
                updateFile
        );
    }

    // =========================================================
    // Startup
    // =========================================================
    private void logStartupTime() {
        final Duration timeTaken = Duration.between(
                bootstrap.getStartupTime(),
                Instant.now()
        );

        getLogger().info("Successfully enabled. (took "
                + timeTaken.toMillis()
                + "ms)"
        );
    }

    // =========================================================
    // API Registration
    // =========================================================
    @Override
    protected void registerApiOnPlatform(final WorldGuardRegionProtect api) {
        this.bootstrap.getServer()
                .getServicesManager()
                .register(
                        WorldGuardRegionProtect.class,
                        api,
                        this.bootstrap.getLoader(),
                        ServicePriority.Normal
                );
    }

    // =========================================================
    // Basic Getters
    // =========================================================
    public WGRPBootstrap getBootstrap() {
        return this.bootstrap;
    }

    public List<UUID> getSpyLog() {
        return spyLog;
    }

    public RSApiImpl getRsApi() {
        return rsApi;
    }

    public CheckIntersection getCheckIntersection() {
        return checkIntersection;
    }

    public PlatformDetector getPlatformDetector() {
        return platformDetector;
    }

    public UpdateDownloaderGitHub getDownloader() {
        return downloader;
    }

    public MinecraftVersionChecker getVersionCheck() {
        return versionCheck;
    }

    public UpdateNotify getUpdateNotify() {
        return updateNotify;
    }

    public ConfigLoader getConfigLoader() {
        return configLoader;
    }

    // =========================================================
    // Platform / API
    // =========================================================
    @Override
    public Platform.Type getType() {
        final String platformClass = Stream.of(
                        "io.papermc.paper.threadedregions.RegionizedServer",
                        "com.destroystokyo.paper.ParticleBuilder",
                        "org.spigotmc.SpigotConfig"
                )
                .filter(UtilityClass::isClassPresent)
                .findFirst()
                .orElse("");

        return switch (platformClass) {
            case "io.papermc.paper.threadedregions.RegionizedServer" -> Platform.Type.FOLIA;
            case "com.destroystokyo.paper.ParticleBuilder" -> Platform.Type.PAPER;
            case "org.spigotmc.SpigotConfig" -> Platform.Type.SPIGOT;
            default -> Platform.Type.BUKKIT;
        };
    }

    @Override
    public PermissionCheck getPermissionCheck() {
        return playerPermissions;
    }

    @Override
    public WorldGuardRegionProtectMetadata getMetaData() {
        return wgrpMetadata;
    }

    @Override
    public RegionAction getRegionAction() {
        return this.regionAction;
    }

    @Override
    public ToolsAdapterManagerPaper getToolsAdapter() {
        return this.toolsAdapter;
    }

    @SuppressWarnings("unchecked")
    @Override
    public EntityCheckType<Entity, EntityType> getEntityChecker() {
        return this.entityCheckType;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RegionAdapterManager<Location, Player, World> getRegionAdapter() {
        return regionAdapter;
    }

    // =========================================================
    // Listener Registry
    // =========================================================
    public Map<Class<? extends Listener>, Listener> getListenerHandlerMap() {
        return listenerHandlerMap;
    }

    public <T extends Listener> T getListener(@NotNull Class<T> listenerClass) {
        return listenerClass.cast(listenerHandlerMap.get(listenerClass));
    }

    // =========================================================
    // Command Registry
    // =========================================================
    public Map<String, CommandExecutor> getCommandMap() {
        return commandMap;
    }

    // =========================================================
    // Task Registry
    // =========================================================
    public Map<Class<? extends FoliaRunnable>, FoliaRunnable> getTaskMap() {
        return taskMap;
    }

    // =========================================================
    // Messaging / Adventure
    // =========================================================
    public void messageToCommandSender(
            final @NotNull CommandSender commandSender,
            final String message
    ) {
        final Audience audience = adventure.sender(commandSender);
        final MiniMessage miniMessage = MiniMessage.miniMessage();
        final Component parsed = miniMessage.deserialize(message);

        audience.sendMessage(parsed);
    }

    @Override
    public MessagingService<Player> getMessagingService() {
        return this.messagingService;
    }

    // =========================================================
    // WorldEdit
    // =========================================================
    public UtilCommandWE getPlayerUtilWE() {
        return this.playerUtilWE;
    }

    // =========================================================
    // Configuration Getters
    // =========================================================
    public ConfigProvider<WorldGuardRegionProtectPaperPlugin, Config> getConfigProvider() {
        return configProvider;
    }

    public MessageProvider<WorldGuardRegionProtectPaperPlugin, Messages> getMessageProvider() {
        return messageProvider;
    }
}
