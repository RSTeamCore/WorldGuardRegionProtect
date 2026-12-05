package net.ritasister.wgrp.command.extend;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.command.AbstractCommand;
import net.ritasister.wgrp.command.tab.RegionTabProvider;
import net.ritasister.wgrp.manager.region.RegionAction;
import net.ritasister.wgrp.rslibs.annotation.SubCommand;
import net.ritasister.wgrp.rslibs.permissions.UtilPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WGRPProtectionCommands extends AbstractCommand  {

    public WGRPProtectionCommands(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        super(wgrpPlugin);
    }

    @SubCommand(
            name = "protect",
            tabProvider = RegionTabProvider.class,
            permission = UtilPermissions.COMMAND_PROTECT,
            description = "Add a region to the config to protect."
    )
    public void wgrpProtect(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        handleRegionProtection(sender, args, RegionAction.ADD);
    }

    @SubCommand(
            name = "unprotect",
            tabProvider = RegionTabProvider.class,
            permission = UtilPermissions.COMMAND_UNPROTECT,
            description = "Remove a region protection from the config."
    )
    public void wgrpUnProtect(
            @NotNull CommandSender sender,
            String @NotNull [] args
    ) {
        handleRegionProtection(sender, args, RegionAction.REMOVE);
    }

    private void handleRegionProtection(
            @NotNull CommandSender sender,
            String @NotNull [] args,
            @NotNull RegionAction action
    ) {
        if (args.length != 1) {
            wgrpPlugin.getMessageProvider().get()
                    .getMessage("messages.usage.wgrpUseHelp")
                    .send(sender);
            return;
        }

        if (!(sender instanceof Player player)) {
            wgrpPlugin.getMessageProvider().get()
                    .getMessage("messages.usage.wgrpUseHelp")
                    .send(sender);
            return;
        }

        final String region = args[0];
        final String world = player.getWorld().getName();

        final Map<String, List<String>> playerRgMap =
                wgrpPlugin.getConfigProvider().get().getPlayerRegionProtectMap();

        final Map<String, List<String>> rgMap =
                wgrpPlugin.getConfigProvider().get().getRegionProtectMap();

        final List<String> serverRegions =
                rgMap.computeIfAbsent(world, k -> new ArrayList<>());

        final boolean isServerProtected = serverRegions.contains(region);

        if (!wgrpPlugin.getRegionAdapter()
                .getProtectRegionName(player.getLocation())
                .equalsIgnoreCase(region)) {
            sendRegionMessage(sender, "messages.regionManagement.invalidRegion", region);
            return;
        }

        if (!wgrpPlugin.getRegionAdapter()
                .isOwnerRegion(player.getLocation(), player.getUniqueId())) {
            sendRegionMessage(sender, "messages.regionManagement.notOwnerRegion", region);
            return;
        }

        final List<String> playerRegions =
                playerRgMap.computeIfAbsent(world, k -> new ArrayList<>());

        if (action == RegionAction.ADD) {
            if (isServerProtected) {
                sendRegionMessage(sender, "messages.regionManagement.restrictProtect", region);
                return;
            }

            if (playerRegions.contains(region)) {
                sendRegionMessage(sender, "messages.regionManagement.alreadyProtected", region);
                return;
            }

            modifyRegionMap(playerRgMap, world, region, true);
            sendRegionMessage(sender, "messages.regionManagement.add", region);
        } else {
            if (isServerProtected) {
                sendRegionMessage(sender, "messages.regionManagement.restrictUnProtect", region);
                return;
            }

            if (!playerRegions.contains(region)) {
                sendRegionMessage(sender, "messages.regionManagement.notContains", region);
                return;
            }

            modifyRegionMap(playerRgMap, world, region, false);
            sendRegionMessage(sender, "messages.regionManagement.remove", region);
        }

        wgrpPlugin.getConfigProvider().get()
                .setPlayerRegionProtectMap(playerRgMap);
    }

    private void modifyRegionMap(
            @NotNull Map<String, List<String>> map,
            @NotNull String world,
            @NotNull String region,
            boolean action
    ) {
        final List<String> regions =
                map.computeIfAbsent(world, k -> new ArrayList<>());

        if (action) {
            if (!regions.contains(region)) {
                regions.add(region);
            }
        } else {
            regions.remove(region);
        }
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
