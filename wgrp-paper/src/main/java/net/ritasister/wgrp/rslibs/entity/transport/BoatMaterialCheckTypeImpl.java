package net.ritasister.wgrp.rslibs.entity.transport;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.api.model.entity.EntityCheckType;
import net.ritasister.wgrp.util.config.field.ConfigFields;
import org.bukkit.Material;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class BoatMaterialCheckTypeImpl implements EntityCheckType<Entity, EntityType> {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    public BoatMaterialCheckTypeImpl(final WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Override
    public boolean check(final Entity entity) {
        final Boat boat = (Boat) entity;
        final Material boatMaterial = boat.getBoatMaterial();
        return ConfigFields.VEHICLE_TYPE.asStringList(wgrpPlugin).contains(boatMaterial.name().toLowerCase());
    }

    @Contract(" -> new")
    @Override
    public EntityType @NotNull [] getEntityType() {
        return new EntityType[] {
            EntityType.ACACIA_BOAT,
            EntityType.ACACIA_CHEST_BOAT,

            EntityType.BAMBOO_RAFT,
            EntityType.BAMBOO_CHEST_RAFT,

            EntityType.BIRCH_BOAT,
            EntityType.BIRCH_CHEST_BOAT,

            EntityType.CHERRY_BOAT,
            EntityType.CHERRY_CHEST_BOAT,

            EntityType.DARK_OAK_BOAT,
            EntityType.DARK_OAK_CHEST_BOAT,

            EntityType.JUNGLE_BOAT,
            EntityType.JUNGLE_CHEST_BOAT,

            EntityType.MANGROVE_BOAT,
            EntityType.MANGROVE_CHEST_BOAT,

            EntityType.OAK_BOAT,
            EntityType.OAK_CHEST_BOAT,

            EntityType.PALE_OAK_BOAT,
            EntityType.PALE_OAK_CHEST_BOAT,

            EntityType.SPRUCE_BOAT,
            EntityType.SPRUCE_CHEST_BOAT
        };
    }
}
