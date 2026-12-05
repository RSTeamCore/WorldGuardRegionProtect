package net.ritasister.wgrp.api.tab;

import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class DefaultTabProvider implements TabProvider<Object> {

    @Override
    public @NotNull List<String> provide(Object sender, String @NotNull [] args) {
        return Collections.emptyList();
    }
}
