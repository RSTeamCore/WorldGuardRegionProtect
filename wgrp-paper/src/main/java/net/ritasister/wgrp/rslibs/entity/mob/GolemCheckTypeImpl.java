package net.ritasister.wgrp.rslibs.entity.mob;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.api.model.entity.EntityCheckType;
import net.ritasister.wgrp.util.config.field.ConfigFields;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Golem;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class GolemCheckTypeImpl implements EntityCheckType<Entity, EntityType> {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    public GolemCheckTypeImpl(final WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Override
    public boolean check(final @NotNull Entity entity) {
        final Golem golem = (Golem) entity;
        final EntityType golemType = golem.getType();
        return ConfigFields.ANIMAL_TYPE.asStringList(wgrpPlugin).contains(golemType.name().toLowerCase());
    }

    @Contract(value = " -> new", pure = true)
    @Override
    public EntityType @NotNull [] getEntityType() {
        return new EntityType[] {
            EntityType.SNOW_GOLEM,
            EntityType.COPPER_GOLEM,
            EntityType.IRON_GOLEM
        };
    }

}
