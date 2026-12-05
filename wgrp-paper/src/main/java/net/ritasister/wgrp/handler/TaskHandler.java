package net.ritasister.wgrp.handler;

import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.util.schedulers.FoliaRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

public final class TaskHandler extends AbstractRegistrar<FoliaRunnable> {

    public TaskHandler(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        super(wgrpPlugin);
    }

    @Override
    protected void registerItem(@NotNull FoliaRunnable task) {
        wgrpPlugin.getTaskMap().put(task.getClass(), task);
    }

    @Override
    public void handle() {
        super.handle();
    }

    @Override
    protected @NotNull String getComponentTypeName() {
        return "folia-task";
    }

    @Override
    protected @NotNull String getRegistrationSuccessMessage(@NotNull String registeredNames) {
        return String.format(
                "All tasks registered successfully! List of available registered tasks: %s",
                registeredNames
        );
    }

    @Override
    protected @NotNull @Unmodifiable List<FoliaRunnable> getItems() {
        return List.of();
    }
}
