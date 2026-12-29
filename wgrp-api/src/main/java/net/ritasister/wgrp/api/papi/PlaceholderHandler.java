package net.ritasister.wgrp.api.papi;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a platform-independent placeholder handler.
 *
 * @param <P> the platform-specific player type
 */
public interface PlaceholderHandler<P> {

    /**
     * Retrieves the unique placeholder identifier.
     *
     * @return the placeholder identifier
     */
    @NotNull String getIdentifier();

    /**
     * Handles a placeholder request.
     *
     * @param player the player requesting the placeholder
     * @param params the placeholder parameters
     * @return the placeholder value, or null if unsupported
     */
    @Nullable String onRequest(
            @NotNull P player,
            @NotNull String params
    );
}
