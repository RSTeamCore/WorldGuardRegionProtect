package net.ritasister.wgrp.util.config.files;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.util.config.field.ConfigFields;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Config implements net.ritasister.wgrp.api.config.Config {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    private Map<String, List<String>> regionProtect;
    private Map<String, List<String>> playerRegionProtect;
    private Map<String, List<String>> regionProtectAllow;
    private Map<String, List<String>> regionProtectOnlyBreakAllow;

    public Config(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;

        this.reloadConfig();
    }

    // =========================================================
    // Configuration
    // =========================================================
    public void reloadConfig() {
        this.regionProtect = new HashMap<>();
        this.playerRegionProtect = new HashMap<>();
        this.regionProtectAllow = new HashMap<>();
        this.regionProtectOnlyBreakAllow = new HashMap<>();

        final var loader = wgrpPlugin.getBootstrap().getLoader();

        loader.saveDefaultConfig();
        loader.reloadConfig();

        final Configuration configFile = loader.getConfig();
        for (ConfigFields field : ConfigFields.values()) {
            try {
                final Object value = getValue(field);
                configFile.set(field.getPath(), value);
            } catch (Exception e) {
                wgrpPlugin.getLogger().severe(
                        "Could not load config.yml for "
                                + field.name()
                                + "! Error: "
                                + e.getMessage()
                );
            }
        }
        loader.saveConfig();
        loadRegionProtectConfig();
    }

    private Object getValue(@NotNull ConfigFields field) {
        return switch (field.getFieldType()) {
            case STRING -> field.asString(wgrpPlugin);
            case BOOLEAN -> field.asBoolean(wgrpPlugin);
            case INTEGER -> field.asInt(wgrpPlugin);
            case DOUBLE -> field.asDouble(wgrpPlugin);
            case LONG -> field.asLong(wgrpPlugin);
            case FLOAT -> field.asFloat(wgrpPlugin);
            case STRING_LIST -> field.asStringList(wgrpPlugin);
            case INTEGER_LIST -> field.asIntegerList(wgrpPlugin);
            case DOUBLE_LIST -> field.asDoubleList(wgrpPlugin);
            case LONG_LIST -> field.asLongList(wgrpPlugin);
            case FLOAT_LIST -> field.asFloatList(wgrpPlugin);
            case BOOLEAN_LIST -> field.asBooleanList(wgrpPlugin);
        };
    }

    private void saveConfig(final String path, final Object field) {
        try {
            final var loader = wgrpPlugin.getBootstrap().getLoader();

            loader.getConfig().set(path, field);
            loader.saveConfig();
        } catch (Exception e) {
            wgrpPlugin.getLogger().severe(
                    "Could not save config.yml! Error: " + e.getMessage()
            );
        }
    }

    public void saveConfigFiles() {
        wgrpPlugin.getLogger().info(
                "Saving all configuration files before the plugin shuts down..."
        );

        final var loader = wgrpPlugin.getBootstrap().getLoader();
        final Configuration configFile = loader.getConfig();

        for (ConfigFields field : ConfigFields.values()) {
            try {
                final Object value = getValue(field);
                this.saveConfig(field.getPath(), value);
                configFile.set(field.getPath(), value);
                final String safeValue = maskIfSensitive(field, value);

                wgrpPlugin.getLogger().info(
                        String.format(
                                "Saved config field: %s = %s",
                                field.name(),
                                safeValue
                        )
                );
            } catch (Exception e) {
                wgrpPlugin.getLogger().severe(
                        "Could not save config.yml for field "
                                + field.name()
                                + "! Error: "
                                + e.getMessage()
                );
            }
        }

        writeRegionProtectConfig(configFile);
        loader.saveConfig();
        logRegionProtectConfig();
    }

    private @NotNull String maskIfSensitive(@NotNull ConfigFields field, Object value) {
        if (value == null) {
            return "null";
        }

        final String name = field.name().toUpperCase();

        if (name.contains("PASSWORD")
                || name.contains("TOKEN")
                || name.contains("KEY")
                || name.contains("SECRET")
                || name.contains("WEBHOOK")) {
            return "****";
        }

        final String stringValue = String.valueOf(value);

        if (stringValue.length() > 120) {
            return stringValue.substring(0, 120) + "...";
        }

        return stringValue;
    }

    // =========================================================
    // Region protection maps
    // =========================================================
    @Override
    public Map<String, List<String>> getRegionProtectMap() {
        return regionProtect;
    }

    @Override
    public void setRegionProtectMap(@NotNull Map<String, List<String>> value) {
        this.regionProtect = value;
        saveRegionProtectConfig();
    }

    public Map<String, List<String>> getPlayerRegionProtectMap() {
        return playerRegionProtect;
    }

    public void setPlayerRegionProtectMap(@NotNull Map<String, List<String>> value) {
        this.playerRegionProtect = value;
        saveRegionProtectConfig();
    }

    @Override
    public Map<String, List<String>> getRegionProtectAllowMap() {
        return regionProtectAllow;
    }

    @Override
    public void setRegionProtectAllowMap(@NotNull Map<String, List<String>> value) {
        this.regionProtectAllow = value;
        saveRegionProtectConfig();
    }

    @Override
    public Map<String, List<String>> getRegionProtectOnlyBreakAllowMap() {
        return regionProtectOnlyBreakAllow;
    }

    @Override
    public void setRegionProtectOnlyBreakAllow(@NotNull Map<String, List<String>> value) {
        this.regionProtectOnlyBreakAllow = value;
        saveRegionProtectConfig();
    }

    // =========================================================
    // Region configuration loading
    // =========================================================
    public void loadRegionProtectConfig() {
        final Configuration configFile = wgrpPlugin.getBootstrap().getLoader().getConfig();

        loadMap(
                configFile,
                "wgRegionProtect.regionProtect",
                regionProtect
        );

        loadMap(
                configFile,
                "wgRegionProtect.playerRegionProtect",
                playerRegionProtect
        );

        loadMap(
                configFile,
                "wgRegionProtect.regionProtectAllow",
                regionProtectAllow
        );

        loadMap(
                configFile,
                "wgRegionProtect.regionProtectOnlyBreakAllow",
                regionProtectOnlyBreakAllow
        );

        for (World world : Bukkit.getWorlds()) {
            final String worldName = world.getName();

            regionProtect.putIfAbsent(worldName, new ArrayList<>());
            playerRegionProtect.putIfAbsent(worldName, new ArrayList<>());
            regionProtectAllow.putIfAbsent(worldName, new ArrayList<>());
            regionProtectOnlyBreakAllow.putIfAbsent(worldName, new ArrayList<>());
        }

        logRegionProtectConfig();
    }

    private void loadMap(
            @NotNull Configuration configFile,
            @NotNull String basePath,
            @NotNull Map<String, List<String>> map
    ) {
        final ConfigurationSection section = configFile.getConfigurationSection(basePath);
        if (section == null) {
            wgrpPlugin.getLogger().info(
                    basePath + " section not found, creating default map."
            );

            map.put("world", new ArrayList<>());
            return;
        }

        for (String key : section.getKeys(false)) {
            map.put(
                    key,
                    new ArrayList<>(section.getStringList(key))
            );
        }
    }

    // =========================================================
    // Region configuration saving
    // =========================================================

    public void saveRegionProtectConfig() {
        final var loader = wgrpPlugin.getBootstrap().getLoader();
        writeRegionProtectConfig(loader.getConfig());
        loader.saveConfig();
        logRegionProtectConfig();
    }

    private void writeRegionProtectConfig(@NotNull Configuration configFile) {
        configFile.set(
                "wgRegionProtect.regionProtect",
                regionProtect
        );

        configFile.set(
                "wgRegionProtect.playerRegionProtect",
                playerRegionProtect
        );

        configFile.set(
                "wgRegionProtect.regionProtectAllow",
                regionProtectAllow
        );

        configFile.set(
                "wgRegionProtect.regionProtectOnlyBreakAllow",
                regionProtectOnlyBreakAllow
        );
    }

    // =========================================================
    // Logging
    // =========================================================
    private void logRegionProtectConfig() {
        logRegionMap(
                "=== Loaded fully protected regions ===",
                regionProtect
        );

        logRegionMap(
                "=== Loaded player protected regions ===",
                playerRegionProtect
        );

        logRegionMap(
                "=== Loaded regions allowing interact ===",
                regionProtectAllow
        );

        logRegionMap(
                "=== Loaded regions allowing only break events ===",
                regionProtectOnlyBreakAllow
        );
    }

    private void logRegionMap(@NotNull String header, @NotNull Map<String, List<String>> regions) {
        wgrpPlugin.getLogger().info(header);

        if (regions.isEmpty()) {
            wgrpPlugin.getLogger().info("  No regions configured.");
            return;
        }

        regions.forEach((world, list) -> {
            final String output = list.isEmpty()
                    ? "None"
                    : String.join(", ", list);

            wgrpPlugin.getLogger().info(
                    String.format(
                            "  %-15s : [%s]",
                            world,
                            output
                    )
            );
        });
    }
}
