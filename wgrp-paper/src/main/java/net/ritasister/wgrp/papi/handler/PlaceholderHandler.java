package net.ritasister.wgrp.papi.handler;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class PlaceholderHandler {

    public abstract @NotNull String getIdentifier();

    /**
     * Handles an online player placeholder request.
     *
     * @param player online player requesting the placeholder
     * @param params placeholder parameters
     * @return placeholder value, or null if unsupported
     */
    public @Nullable String onRequest(
            @NotNull Player player,
            @NotNull String params
    ) {
        return null;
    }

    /**
     * Handles an offline or online player placeholder request.
     *
     * @param player player requesting the placeholder
     * @param params placeholder parameters
     * @return placeholder value, or null if unsupported
     */
    public @Nullable String onRequest(
            @NotNull OfflinePlayer player,
            @NotNull String params
    ) {
        final Player onlinePlayer = player.getPlayer();

        return onlinePlayer != null
                ? onRequest(onlinePlayer, params)
                : null;
    }
}
