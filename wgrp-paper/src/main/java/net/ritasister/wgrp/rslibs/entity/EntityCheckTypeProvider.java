package net.ritasister.wgrp.rslibs.entity;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.api.model.entity.EntityCheckType;
import net.ritasister.wgrp.rslibs.entity.misc.ArmorStandCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.misc.ExplosiveCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.misc.HangingCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.misc.MiscCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.AllayMobCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.AmbientCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.AnimalCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.EnemyCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.GolemCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.HumanEntityCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.MonsterCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.mob.WaterMobCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.transport.BoatMaterialCheckTypeImpl;
import net.ritasister.wgrp.rslibs.entity.transport.MinecartMaterialCheckTypeImpl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class EntityCheckTypeProvider {

    private final Map<EntityType, EntityCheckType<Entity, EntityType>> entityCheckTypes;

    public EntityCheckTypeProvider(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        final List<EntityCheckType<Entity, EntityType>> checkTypes = List.of(
                // Mobs
                new AmbientCheckTypeImpl(wgrpPlugin),
                new AnimalCheckTypeImpl(wgrpPlugin),
                new MonsterCheckTypeImpl(wgrpPlugin),
                new EnemyCheckTypeImpl(wgrpPlugin),
                new WaterMobCheckTypeImpl(wgrpPlugin),
                new HumanEntityCheckTypeImpl(wgrpPlugin),
                new AllayMobCheckTypeImpl(wgrpPlugin),
                new GolemCheckTypeImpl(wgrpPlugin),

                // Transport
                new BoatMaterialCheckTypeImpl(wgrpPlugin),
                new MinecartMaterialCheckTypeImpl(wgrpPlugin),

                // Misc
                new HangingCheckTypeImpl(wgrpPlugin),
                new ArmorStandCheckTypeImpl(wgrpPlugin),
                new ExplosiveCheckTypeImpl(wgrpPlugin),
                new MiscCheckTypeImpl(wgrpPlugin)
        );

        final Map<EntityType, EntityCheckType<Entity, EntityType>> registry = new EnumMap<>(EntityType.class);
        for (EntityCheckType<Entity, EntityType> check : checkTypes) {
            for (EntityType entityType : check.getEntityType()) {
                registry.putIfAbsent(entityType, check);
            }
        }

        this.entityCheckTypes = Map.copyOf(registry);
    }

    public @NotNull EntityCheckType<Entity, EntityType> getCheck(@NotNull Entity entity) {
        final EntityType entityType = entity.getType();
        final EntityCheckType<Entity, EntityType> check = entityCheckTypes.get(entityType);
        if (check == null) {
            throw new IllegalArgumentException("Failed to find EntityCheckType for entity type " + entityType);
        }

        return check;
    }
}
