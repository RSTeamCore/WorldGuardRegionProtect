package net.ritasister.wgrp.api.papi;

import org.jetbrains.annotations.NotNull;

/**
 * Manages platform-specific placeholder handlers.
 *
 * @param <P> the platform-specific player type
 */
public interface PlaceholderManager<P> {

    /**
     * Registers a placeholder handler.
     *
     * @param handler the placeholder handler to register
     */
    void registerHandler(@NotNull PlaceholderHandler<P> handler);

    /**
     * Unregisters a placeholder handler.
     *
     * @param identifier the placeholder identifier
     * @return true if the handler was removed
     */
    boolean unregisterHandler(@NotNull String identifier);

    /**
     * Checks whether a placeholder handler is registered.
     *
     * @param identifier the placeholder identifier
     * @return true if the handler is registered
     */
    boolean isRegistered(@NotNull String identifier);
}
