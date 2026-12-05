package net.ritasister.wgrp.handler;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRegistrar<T> {

    protected final WorldGuardRegionProtectPaperPlugin wgrpPlugin;

    protected AbstractRegistrar(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    @Unmodifiable
    protected abstract @NotNull List<T> getItems();

    protected abstract void registerItem(@NotNull T item);

    protected @NotNull String getItemName(@NotNull T item) {
        return item.getClass().getSimpleName();
    }

    protected abstract @NotNull String getRegistrationSuccessMessage(
            @NotNull String registeredNames
    );

    protected abstract @NotNull String getComponentTypeName();

    public void handle() {
        final List<T> items = getItems();

        if (items.isEmpty()) {
            wgrpPlugin.getLogger().info(
                    "No " + getComponentTypeName() + " found to register."
            );
            return;
        }

        final List<String> registeredNames = new ArrayList<>();
        final List<String> failedNames = new ArrayList<>();

        items.forEach(item -> {
            final String itemName = getItemName(item);
            try {
                registerItem(item);
                registeredNames.add(itemName);
                wgrpPlugin.getLogger().info(
                        "Registered " + getComponentTypeName() + ": " + itemName
                );
            } catch (final Exception exception) {
                failedNames.add(itemName);
                wgrpPlugin.getLogger().severe(
                        "Failed to register " + getComponentTypeName() + ": " + itemName,
                        exception
                );
            }
        });

        final String registeredNamesString = String.join(", ", registeredNames);
        if (!registeredNames.isEmpty()) {
            wgrpPlugin.getLogger().info(
                    getRegistrationSuccessMessage(registeredNamesString)
            );
        }

        if (!failedNames.isEmpty()) {
            wgrpPlugin.getLogger().warn(
                    "Failed to register " + failedNames.size() + " "
                            + getComponentTypeName() + ": "
                            + String.join(", ", failedNames)
            );
        }

        wgrpPlugin.getLogger().info(
                "Finished registering " + getComponentTypeName()
                        + " (successful: " + registeredNames.size()
                        + ", failed: " + failedNames.size() + ")."
        );
    }
}
