package net.ritasister.wgrp.loader.plugin;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.papi.PlaceholderAPIExpansion;
import net.ritasister.wgrp.papi.placeholder.ProtectedRegionNamePlaceholder;
import net.ritasister.wgrp.papi.placeholder.RegionSpyingPlaceholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LoadPlaceholderAPI {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    private PlaceholderAPIExpansion expansion;

    public LoadPlaceholderAPI(
            @NotNull final WorldGuardRegionProtectPaperPlugin wgrpPlugin
    ) {
        this.wgrpPlugin = wgrpPlugin;
    }

    public void loadPlugin() {
        if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return;
        }

        if (isPlaceholderAPIEnabled()) {
            return;
        }

        try {
            final PlaceholderAPIExpansion expansion =
                    new PlaceholderAPIExpansion(wgrpPlugin);

            registerHandlers(expansion);

            if (!expansion.register()) {
                wgrpPlugin.getLogger().severe(
                        "Failed to register PlaceholderAPI expansion."
                );
                return;
            }

            this.expansion = expansion;

            wgrpPlugin.getLogger().info(
                    "PlaceholderAPI expansion registered successfully."
            );
        } catch (Exception e) {
            wgrpPlugin.getLogger().severe(
                    "Failed to register PlaceholderAPI expansion: " + e.getMessage()
            );
        }
    }

    private void registerHandlers(
            @NotNull final PlaceholderAPIExpansion expansion
    ) {
        expansion.registerHandler(new RegionSpyingPlaceholder(wgrpPlugin));
        expansion.registerHandler(new ProtectedRegionNamePlaceholder(wgrpPlugin));
    }

    public void unloadPlugin() {
        if (expansion == null) {
            return;
        }

        if (expansion.unregister()) {
            this.expansion = null;
        }
    }

    public boolean isPlaceholderAPIEnabled() {
        return expansion != null && expansion.isRegistered();
    }

    public @Nullable PlaceholderAPIExpansion getExpansion() {
        return expansion;
    }
}
