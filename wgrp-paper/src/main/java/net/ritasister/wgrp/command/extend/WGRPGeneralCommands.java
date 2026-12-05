package net.ritasister.wgrp.command.extend;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.command.AbstractCommand;
import net.ritasister.wgrp.rslibs.annotation.SubCommand;
import net.ritasister.wgrp.rslibs.permissions.UtilPermissions;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public final class WGRPGeneralCommands extends AbstractCommand {

    public WGRPGeneralCommands(
            @NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin
    ) {
        super(wgrpPlugin);
    }

    @SubCommand(
            name = "reload",
            permission = UtilPermissions.COMMAND_WGRP_RELOAD_CONFIGS,
            description = "Reload config and lang file."
    )
    public void wgrpReload(@NotNull CommandSender sender) {
        wgrpPlugin.getMessageProvider().get()
                .getMessage("messages.Configs.configReloaded")
                .replace("<time>", wgrpPlugin.getConfigLoader().reload(wgrpPlugin))
                .send(sender);
    }

    @SubCommand(
            name = "about",
            aliases = {"credits", "authors"},
            description = "Seeing info about authors."
    )
    public void wgrpAbout(@NotNull CommandSender sender) {
        wgrpPlugin.messageToCommandSender(sender, """
                <aqua>========<dark_gray>[<red>WorldGuardRegionProtect<dark_gray>]<aqua>========
                <yellow>Hi! If you need help from this plugin,
                <yellow>you can contact with me on:
                <gold> [https://www.spigotmc.org/resources/81321/](https://www.spigotmc.org/resources/81321/)
                <yellow>But if you find any error or you want send
                <yellow>me any idea for this plugin so you can create
                <yellow>issues on github:
                <gold> [https://github.com/RSTeamCore/WorldGuardRegionProtect](https://github.com/RSTeamCore/WorldGuardRegionProtect)
                <dark_purple>Your welcome!
                """);
    }

    @SubCommand(
            name = "version",
            permission = UtilPermissions.ADMIN_RIGHT,
            description = "See what version of plugin is running."
    )
    public void wgrpVersion(@NotNull CommandSender sender) {
        final String pluginVersion = wgrpPlugin.getBootstrap()
                .getLoader()
                .getDescription()
                .getVersion();

        wgrpPlugin.messageToCommandSender(
                sender,
                String.format(
                        "<dark_gray>[<dark_red>WGRP<dark_gray>] <green>Current running version is <gold>%s",
                        pluginVersion
                )
        );
    }
}
