package net.ritasister.wgrp.command;

import net.ritasister.wgrp.rslibs.annotation.SubCommand;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;

public record RegisteredSubCommand(
        @NotNull Object handler,
        @NotNull Method method,
        @NotNull SubCommand annotation
) {
}
