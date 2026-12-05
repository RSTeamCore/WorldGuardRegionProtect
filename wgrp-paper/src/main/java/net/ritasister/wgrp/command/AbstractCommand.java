package net.ritasister.wgrp.command;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.api.config.provider.MessageProvider;
import net.ritasister.wgrp.api.tab.DefaultTabProvider;
import net.ritasister.wgrp.api.tab.TabProvider;
import net.ritasister.wgrp.rslibs.annotation.SubCommand;
import net.ritasister.wgrp.rslibs.permissions.UtilPermissions;
import net.ritasister.wgrp.util.config.files.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class AbstractCommand implements CommandExecutor, TabCompleter {

    protected final WorldGuardRegionProtectPaperPlugin wgrpPlugin;
    protected final MessageProvider<WorldGuardRegionProtectPaperPlugin, Messages> messageProvider;

    protected AbstractCommand(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
        this.messageProvider = wgrpPlugin.getMessageProvider();
        this.register();
    }

    private void register() {
        final PluginCommand pluginCommand = wgrpPlugin.getBootstrap().getLoader().getCommand("wgrp");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(this);
            pluginCommand.setTabCompleter(this);
        }
    }

    public List<String> complete() {
        final ArrayList<String> listOfSubCommands = new ArrayList<>();
        for (Method m : this.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(SubCommand.class)) {
                final SubCommand sub = m.getAnnotation(SubCommand.class);
                listOfSubCommands.add(sub.name());
                listOfSubCommands.addAll(Arrays.asList(sub.aliases()));
            }
        }
        listOfSubCommands.add("help");
        return listOfSubCommands;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
        if (args.length == 0) {
            messageProvider.get().getMessage("messages.Usage.twsCoreHelp").send(sender);
        } else {
            for (Method m : this.getClass().getDeclaredMethods()) {
                if (m.isAnnotationPresent(SubCommand.class)) {
                    final SubCommand sub = m.getAnnotation(SubCommand.class);

                    boolean isMustBeProcessed = false;

                    if (args[0].equalsIgnoreCase(sub.name())) {
                        isMustBeProcessed = true;
                    } else {
                        for (String alias : sub.aliases()) {
                            if (args[0].equalsIgnoreCase(alias)) {
                                isMustBeProcessed = true;
                                break;
                            }
                        }
                    }

                    String[] subArgs = {};
                    if (args.length > 1) {
                        subArgs = Arrays.copyOfRange(args, 1, args.length);
                    }

                    if (isMustBeProcessed) {
                        if (!sub.permission().equals(UtilPermissions.NULL_PERM)) {
                            if (sender.hasPermission(sub.permission().getPermissionName())) {
                                run(sender, m, sub, subArgs);
                            } else {
                                messageProvider.get().getMessage("messages.Restricted.noPermission").send(sender);
                            }
                        } else {
                            run(sender, m, sub, subArgs);
                            break;
                        }
                    }
                }
            }
        }
        return true;
    }

    private void run(@NotNull CommandSender sender, @NotNull Method m, SubCommand sub, String[] subArgs) {
        try {
            if (m.getParameterCount() == 2) {
                m.invoke(this, sender, subArgs);
            } else if (m.getParameterCount() == 1) {
                m.invoke(this, sender);
            } else {
                throw new IllegalStateException("Incompatible number of parameters for method " + m.getName());
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Error occurred running command: " + sub.name(), e);
        }
    }

    private @NotNull List<String> filter(@NotNull CommandSender sender, @NotNull List<String> rootList, String @NotNull [] args) {
        final String last = args[args.length - 1].toLowerCase();
        final Method[] methods = this.getClass().getDeclaredMethods();
        if (args.length > 1) {

            final String subCmdStr = args[0];
            for (Method m : methods) {

                if (!m.isAnnotationPresent(SubCommand.class)) {
                    continue;
                }

                final SubCommand sub = m.getAnnotation(SubCommand.class);
                if (sub.permission() != UtilPermissions.NULL_PERM
                        && !sender.hasPermission(sub.permission().getPermissionName())) {
                    continue;
                }

                final boolean matches = sub.name().equalsIgnoreCase(subCmdStr)
                        || Arrays.stream(sub.aliases()).anyMatch(a -> a.equalsIgnoreCase(subCmdStr));
                if (!matches) {
                    continue;
                }

                if (sub.tabProvider() != DefaultTabProvider.class) {
                    try {
                        final Class<? extends TabProvider<?>> clazz = sub.tabProvider();
                        TabProvider<?> rawProvider;

                        try {
                            rawProvider = clazz
                                    .getDeclaredConstructor(WorldGuardRegionProtectPaperPlugin.class)
                                    .newInstance(wgrpPlugin);
                        } catch (NoSuchMethodException _) {
                            rawProvider = clazz
                                    .getDeclaredConstructor()
                                    .newInstance();
                        }

                        final TabProvider<CommandSender> provider = (TabProvider<CommandSender>) rawProvider;
                        return provider.provide(sender,
                                        Arrays.copyOfRange(args, 1, args.length))
                                .stream()
                                .filter(s -> s.toLowerCase().startsWith(last))
                                .toList();

                    } catch (Exception e) {
                        e.printStackTrace();
                        return Collections.emptyList();
                    }
                }
                return Arrays.stream(sub.tabArgs())
                        .filter(s -> s.toLowerCase().startsWith(last))
                        .toList();
            }
            return Collections.emptyList();
        }
        return rootList.stream()
                .filter(name -> {
                    for (Method m : methods) {
                        if (!m.isAnnotationPresent(SubCommand.class)) {
                            continue;
                        }

                        final SubCommand sub = m.getAnnotation(SubCommand.class);
                        final boolean matches = sub.name().equalsIgnoreCase(name)
                                || Arrays.stream(sub.aliases()).anyMatch(a -> a.equalsIgnoreCase(name));

                        if (!matches) {
                            continue;
                        }

                        if (sub.permission() == UtilPermissions.NULL_PERM) {
                            return true;
                        }

                        return sender.hasPermission(sub.permission().getPermissionName());
                    }
                    return false;
                })
                .filter(name -> name.toLowerCase().startsWith(last))
                .toList();
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String @NotNull [] args) {
        return filter(sender, complete(), args);
    }

}
