package net.ritasister.wgrp.handler;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.listener.player.AdminProtect;
import net.ritasister.wgrp.listener.miscellaneous.BlockProtect;
import net.ritasister.wgrp.listener.entity.EntityProtect;
import net.ritasister.wgrp.listener.entity.HangingProtect;
import net.ritasister.wgrp.listener.miscellaneous.MiscProtect;
import net.ritasister.wgrp.listener.player.PlayerProtect;
import net.ritasister.wgrp.listener.miscellaneous.ToolsProtect;
import net.ritasister.wgrp.listener.entity.VehicleProtect;
import org.bukkit.event.Listener;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

public final class ListenerHandler extends AbstractRegistrar<Listener> {

    public ListenerHandler(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        super(wgrpPlugin);
    }

    @Override
    protected void registerItem(@NotNull Listener listener) {
        wgrpPlugin.getListenerHandlerMap().put(listener.getClass(), listener);

        wgrpPlugin.getBootstrap()
                .getLoader()
                .getServer()
                .getPluginManager()
                .registerEvents(listener, wgrpPlugin.getBootstrap().getLoader());
    }

    @Override
    protected @NotNull String getComponentTypeName() {
        return "listener";
    }

    @Override
    protected @NotNull String getRegistrationSuccessMessage(
            @NotNull String registeredNames
    ) {
        return String.format(
                "All listeners registered successfully! List of listeners: %s",
                registeredNames
        );
    }

    @Override
    protected @NotNull @Unmodifiable List<Listener> getItems() {
        return List.of(
                new AdminProtect(wgrpPlugin),
                new BlockProtect(wgrpPlugin),
                new EntityProtect(wgrpPlugin),
                new HangingProtect(wgrpPlugin),
                new MiscProtect(wgrpPlugin),
                new PlayerProtect(wgrpPlugin),
                new ToolsProtect(wgrpPlugin),
                new VehicleProtect(wgrpPlugin)
        );
    }
}
