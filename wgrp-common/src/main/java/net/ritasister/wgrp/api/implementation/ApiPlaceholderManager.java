package net.ritasister.wgrp.api.implementation;

import net.ritasister.wgrp.api.papi.PlaceholderHandler;
import net.ritasister.wgrp.api.papi.PlaceholderManager;
import net.ritasister.wgrp.plugin.WorldGuardRegionProtectPlugin;
import org.jetbrains.annotations.NotNull;

public class ApiPlaceholderManager<P> implements PlaceholderManager<P> {

    private final WorldGuardRegionProtectPlugin plugin;

    public ApiPlaceholderManager(WorldGuardRegionProtectPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerHandler(
            @NotNull final PlaceholderHandler<P> handler
    ) {
        plugin.getApiProvider()
                .getPlaceholderManager()
                .registerHandler(handler);
    }

    @Override
    public boolean unregisterHandler(@NotNull final String identifier) {
        return plugin.getApiProvider()
                .getPlaceholderManager()
                .unregisterHandler(identifier);
    }

    @Override
    public boolean isRegistered(@NotNull final String identifier) {
        return plugin.getApiProvider()
                .getPlaceholderManager()
                .isRegistered(identifier);
    }

}
