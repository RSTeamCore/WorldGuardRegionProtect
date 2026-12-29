package net.ritasister.wgrp.papi.placeholder;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.papi.handler.PlaceholderHandler;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProtectedRegionNamePlaceholder extends PlaceholderHandler {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    public ProtectedRegionNamePlaceholder(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "protected_region_name";
    }

    @Override
    public @Nullable String onRequest(
            @NotNull OfflinePlayer player,
            @NotNull String identifier
    ) {
        final Location location = player.getLocation();

        if (location == null || location.getWorld() == null) {
            return "Unknown world";
        }

        return wgrpPlugin.getRegionAdapter()
                .getProtectRegionName(location);
    }
}
