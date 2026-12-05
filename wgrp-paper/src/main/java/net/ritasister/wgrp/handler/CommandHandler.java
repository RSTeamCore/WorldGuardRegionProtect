package net.ritasister.wgrp.handler;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.command.AbstractCommand;
import net.ritasister.wgrp.command.extend.WGRPGeneralCommands;
import net.ritasister.wgrp.command.extend.WGRPProtectionCommands;
import net.ritasister.wgrp.command.extend.WGRPRegionCommands;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

public final class CommandHandler extends AbstractRegistrar<AbstractCommand> {

    public CommandHandler(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        super(wgrpPlugin);
    }

    @Override
    protected void registerItem(@NotNull AbstractCommand command) {
    }

    @Override
    public void handle() {
        super.handle();
    }

    @Override
    protected @NotNull String getComponentTypeName() {
        return "command";
    }

    @Override
    protected @NotNull String getRegistrationSuccessMessage(
            @NotNull String registeredNames
    ) {
        return String.format(
                "All commands registered successfully! List of available registered commands: %s",
                registeredNames
        );
    }

    @Override
    protected @NotNull @Unmodifiable List<AbstractCommand> getItems() {
        return List.of(
                new WGRPGeneralCommands(wgrpPlugin),
                new WGRPProtectionCommands(wgrpPlugin),
                new WGRPRegionCommands(wgrpPlugin)
        );
    }
}
