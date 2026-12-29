package net.ritasister.wgrp.api;

import net.ritasister.wgrp.api.manager.regions.RegionAction;
import net.ritasister.wgrp.api.manager.RegionAdapterManager;
import net.ritasister.wgrp.api.manager.ToolsAdapterManager;
import net.ritasister.wgrp.api.messaging.MessagingService;
import net.ritasister.wgrp.api.metadata.WorldGuardRegionProtectMetadata;
import net.ritasister.wgrp.api.model.entity.EntityCheckType;
import net.ritasister.wgrp.api.model.permissions.PermissionCheck;
import net.ritasister.wgrp.api.papi.PlaceholderManager;
import net.ritasister.wgrp.api.platform.Platform;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * <p>The main interface for interacting with the WorldGuard Region Protect (WGRP) API.
 * Provides access to various managers and utilities for region interaction,
 * metadata retrieval, platform information, and more.</p>
 *
 * <p>For platforms without a Service Manager, this interface can be accessed through
 * the static singleton accessor in {@link WorldGuardRegionProtectProvider}.</p>
 */
public interface WorldGuardRegionProtect {

    /**
     * Retrieves the metadata for the WorldGuard Region Protect plugin.
     * This includes versioning information and other metadata details.
     *
     * @return the {@link WorldGuardRegionProtectMetadata} instance containing plugin metadata.
     */
    @NonNull
    WorldGuardRegionProtectMetadata getMetaData();

    /**
     * Provides the {@link Platform} the plugin is running on.
     * This includes details about the server platform type and its version.
     *
     * @return the platform information.
     */
    @NotNull
    Platform getPlatform();

    /**
     * Retrieves the {@link RegionAdapterManager} for interacting with regions using the
     * WorldGuard API. This manager offers methods to perform region-based operations,
     * such as membership checks, ownership validation, and region name retrieval.
     *
     * @return the region adapter manager.
     */
    @ApiStatus.Experimental
    @NonNull
    <L, P, W> RegionAdapterManager<L, P, W> getRegionAdapter();

    /**
     * Provides access to the {@link ToolsAdapterManager}, which enables utility methods
     * for interacting with the WorldEdit API. Tools like the Super Pickaxe can
     * be managed using this interface.
     *
     * @return the tools adapter manager.
     */
    @ApiStatus.Experimental
    @NonNull
    <P> ToolsAdapterManager getToolsAdapterManager();

    /**
     * Retrieves the {@link EntityCheckType}, which defines the types of entity checks
     * supported by the plugin. This can be used for validating or interacting with
     * different entities in the game.
     *
     * @return the entity checker type.
     */
    @ApiStatus.AvailableSince("1.8.3.21")
    @NonNull
    <E, T> EntityCheckType<E, T> getEntityCheckerType();

    /**
     * Retrieves the {@link MessagingService} responsible for message handling.
     * This service allows sending chat messages to players or logging to the console.
     *
     * @param <P> the type representing the sender or recipient of the message.
     * @return the messaging service.
     */
    @ApiStatus.AvailableSince("1.8.3.21")
    @NonNull
    <P> MessagingService<P> getMessagingService();

    /**
     * Retrieves the {@link RegionAction} instance for interacting with predefined
     * region actions, such as breaking, placing, or interacting within a region.
     *
     * @return the region action manager.
     */
    @ApiStatus.AvailableSince("1.8.3.21")
    @NonNull
    RegionAction getRegionAction();

    /**
     * Retrieves the {@link PermissionCheck} for validating permissions of players or entities.
     * This allows for checking specific permissions required for certain actions within regions.
     *
     * @return the permission check manager.
     */
    PermissionCheck getPermissionCheck();

    /**
     * Retrieves the {@link PlaceholderManager} responsible for
     * registering and managing placeholder handlers.
     *
     * @param <P> the platform-specific player type
     * @return the placeholder manager
     */
    @ApiStatus.AvailableSince("1.12.3.25")
    @NonNull
    <P> PlaceholderManager<P> getPlaceholderManager();

}
