package net.ritasister.wgrp.command.tab;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.api.tab.TabProvider;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class RegionTabProvider implements TabProvider<CommandSender> {

    private static final String UNKNOWN_REGION = "unknown-region";

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    public RegionTabProvider(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Contract(pure = true)
    @Override
    public @NotNull @Unmodifiable List<String> provide(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        return Collections.emptyList();
    }

    @Override
    public @NotNull List<String> provide(
            @NotNull CommandSender sender,
            String @NotNull [] args,
            @NotNull String subCommand
    ) {
        return switch (subCommand) {
            case "protect" -> getPlayerRegion(sender, true);
            case "unprotect" -> getPlayerRegion(sender, false);
            case "addregion", "removeregion" ->
                    getServerRegions(sender, args, subCommand);
            default -> Collections.emptyList();
        };
    }

    // =========================================================
    // Player protection
    // =========================================================
    private @NotNull List<String> getPlayerRegion(@NotNull CommandSender sender, boolean protect) {
        if (!(sender instanceof Player player)) {
            return Collections.emptyList();
        }

        final String world = player.getWorld().getName();

        final String region = wgrpPlugin.getRegionAdapter()
                .getProtectRegionName(player.getLocation());

        if (region == null || region.isBlank()
                || region.equalsIgnoreCase(UNKNOWN_REGION)) {
            return Collections.emptyList();
        }

        if (!wgrpPlugin.getRegionAdapter()
                .isOwnerRegion(player.getLocation(), player.getUniqueId())) {
            return Collections.emptyList();
        }

        final Map<String, List<String>> playerRegions =
                wgrpPlugin.getConfigProvider().get()
                        .getPlayerRegionProtectMap();

        final Map<String, List<String>> serverRegions =
                wgrpPlugin.getConfigProvider().get()
                        .getRegionProtectMap();

        final boolean alreadyPlayerProtected =
                playerRegions.getOrDefault(
                        world,
                        Collections.emptyList()
                ).contains(region);

        final boolean alreadyServerProtected =
                serverRegions.getOrDefault(
                        world,
                        Collections.emptyList()
                ).contains(region);

        if (protect) {
            return alreadyPlayerProtected || alreadyServerProtected
                    ? Collections.emptyList()
                    : List.of(region);
        }

        return alreadyPlayerProtected && !alreadyServerProtected
                ? List.of(region)
                : Collections.emptyList();
    }

    // =========================================================
    // Server region management
    // =========================================================
    private @NotNull List<String> getServerRegions(
            @NotNull CommandSender sender,
            String @NotNull [] args,
            @NotNull String subCommand
    ) {
        if (args.length == 1) {
            return getFirstArgumentSuggestions(sender, subCommand);
        }

        if (args.length == 2) {
            final World world = getWorld(args[0]);

            if (world == null) {
                return Collections.emptyList();
            }

            return getRegions(world, subCommand);
        }

        return Collections.emptyList();
    }

    private @NotNull @Unmodifiable List<String> getFirstArgumentSuggestions(@NotNull CommandSender sender, @NotNull String subCommand) {
        final List<String> worlds = Bukkit.getWorlds()
                .stream()
                .map(World::getName)
                .toList();

        if (!(sender instanceof Player player)) {
            return worlds;
        }

        return Stream.concat(
                        worlds.stream(),
                        getRegions(player.getWorld(), subCommand).stream()
                )
                .distinct()
                .toList();
    }

    private @NotNull List<String> getRegions(@NotNull World world, @NotNull String subCommand) {
        return switch (subCommand) {
            case "addregion" -> getAvailableRegions(world);
            case "removeregion" -> getServerProtectedRegions(world);
            default -> Collections.emptyList();
        };
    }

    // =========================================================
    // WorldGuard regions
    // =========================================================

    private @NotNull List<String> getAvailableRegions(@NotNull World world) {
        final RegionManager regionManager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(world));

        if (regionManager == null) {
            return Collections.emptyList();
        }

        final List<String> protectedRegions =
                wgrpPlugin.getConfigProvider().get()
                        .getRegionProtectMap()
                        .getOrDefault(
                                world.getName(),
                                Collections.emptyList()
                        );

        return regionManager.getRegions()
                .keySet()
                .stream()
                .filter(region -> !protectedRegions.contains(region))
                .toList();
    }

    // =========================================================
    // Config regions
    // =========================================================
    private @NotNull @Unmodifiable List<String> getServerProtectedRegions(@NotNull World world) {
        return wgrpPlugin.getConfigProvider().get()
                .getRegionProtectMap()
                .getOrDefault(
                        world.getName(),
                        Collections.emptyList()
                )
                .stream()
                .toList();
    }

    // =========================================================
    // World
    // =========================================================
    private World getWorld(@NotNull String worldName) {
        return Bukkit.getWorlds()
                .stream()
                .filter(world -> world.getName().equalsIgnoreCase(worldName))
                .findFirst()
                .orElse(null);
    }
}
