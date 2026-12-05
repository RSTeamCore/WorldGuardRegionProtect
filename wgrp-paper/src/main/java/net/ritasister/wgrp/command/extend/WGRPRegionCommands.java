package net.ritasister.wgrp.command.extend;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.command.AbstractCommand;
import net.ritasister.wgrp.command.Check;
import net.ritasister.wgrp.command.tab.RegionTabProvider;
import net.ritasister.wgrp.rslibs.annotation.SubCommand;
import net.ritasister.wgrp.rslibs.permissions.UtilPermissions;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WGRPRegionCommands extends AbstractCommand {

    public WGRPRegionCommands(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        super(wgrpPlugin);
    }

    @SubCommand(
            name = "addregion",
            aliases = {"addrg"},
            permission = UtilPermissions.COMMAND_ADD_REGION,
            description = "Add a region to the config to protect.",
            tabProvider = RegionTabProvider.class
    )
    public void wgrpAddRegion(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        if (args.length < 1 || args.length > 2) {
            sendUsage(sender);
            return;
        }

        final Check check = getCheck(sender, args);

        if (check == null) {
            return;
        }

        final Map<String, List<String>> rgMap =
                wgrpPlugin.getConfigProvider().get().getRegionProtectMap();

        final String worldName = check.finalWorld().getName();
        final List<String> regions =
                rgMap.computeIfAbsent(worldName, k -> new ArrayList<>());

        if (regions.contains(check.region())) {
            sendRegionMessage(
                    sender,
                    "messages.regionManagement.alreadyProtected",
                    check.region()
            );
            return;
        }

        regions.add(check.region());

        wgrpPlugin.getConfigProvider().get()
                .setRegionProtectMap(rgMap);

        sendRegionMessage(
                sender,
                "messages.regionManagement.add",
                check.region()
        );
    }

    @SubCommand(
            name = "removeregion",
            aliases = {"removerg"},
            permission = UtilPermissions.COMMAND_REMOVE_REGION,
            description = "Remove a region protection from the config.",
            tabProvider = RegionTabProvider.class
    )
    public void wgrpRemoveRegion(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        if (args.length < 1 || args.length > 2) {
            sendUsage(sender);
            return;
        }

        final Check check = getCheck(sender, args);

        if (check == null) {
            return;
        }

        final Map<String, List<String>> rgMap =
                wgrpPlugin.getConfigProvider().get().getRegionProtectMap();

        final List<String> regions = rgMap.get(check.finalWorld().getName());

        if (regions == null || !regions.remove(check.region())) {
            sendRegionMessage(
                    sender,
                    "messages.regionManagement.notContains",
                    check.region()
            );
            return;
        }

        wgrpPlugin.getConfigProvider().get()
                .setRegionProtectMap(rgMap);

        sendRegionMessage(
                sender,
                "messages.regionManagement.remove",
                check.region()
        );
    }

    private @Nullable Check getCheck(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        final World world;
        final String regionName;

        if (args.length == 2) {
            final String worldName = args[0];

            world = Bukkit.getWorlds().stream()
                    .filter(w -> w.getName().equalsIgnoreCase(worldName))
                    .findFirst()
                    .orElse(null);

            if (world == null) {
                wgrpPlugin.getMessageProvider().get()
                        .getMessage("messages.regionManagement.invalidWorld")
                        .replace("<world>", worldName)
                        .send(sender);

                return null;
            }

            regionName = args[1];

        } else if (sender instanceof Player player) {
            world = player.getWorld();
            regionName = args[0];

        } else {
            wgrpPlugin.getMessageProvider().get()
                    .getMessage("messages.usage.addRegionFromConsole")
                    .send(sender);

            return null;
        }

        final String region = wgrpPlugin.getRegionAdapter()
                .getProtectRegionName(regionName, world);

        if (region == null || region.equalsIgnoreCase("unknown-region")) {
            sendRegionMessage(
                    sender,
                    "messages.regionManagement.invalidRegion",
                    regionName
            );

            return null;
        }

        return new Check(region, world);
    }

    private void sendUsage(@NotNull CommandSender sender) {
        wgrpPlugin.getMessageProvider().get()
                .getMessage("messages.usage.wgrpUseHelp")
                .send(sender);
    }

    private void sendRegionMessage(
            @NotNull CommandSender sender,
            @NotNull String path,
            @NotNull String region
    ) {
        wgrpPlugin.getMessageProvider().get()
                .getMessage(path)
                .replace("<region>", region)
                .send(sender);
    }
}
