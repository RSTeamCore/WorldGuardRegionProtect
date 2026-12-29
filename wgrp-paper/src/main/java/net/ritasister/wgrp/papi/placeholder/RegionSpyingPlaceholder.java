package net.ritasister.wgrp.papi.placeholder;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.papi.handler.PlaceholderHandler;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public final class RegionSpyingPlaceholder extends PlaceholderHandler {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    public RegionSpyingPlaceholder(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "region_spying";
    }

    @Override
    public @NonNull String onRequest(@NotNull final Player player, @NotNull final String params) {
        return "";
    }

    @Override
    public @NotNull String onRequest(
            @NotNull OfflinePlayer player,
            @NotNull String identifier
    ) {
        return Boolean.toString(
                wgrpPlugin.getSpyLog().contains(player.getUniqueId())
        );
    }
}
