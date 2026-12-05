package net.ritasister.wgrp.api.tab;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface TabProvider<S> {

    @NotNull
    List<String> provide(S sender, String @NotNull [] args);

    default @NotNull List<String> provide(S sender, String @NotNull [] args, @NotNull String subCommand) {
        return provide(sender, args);
    }
}
