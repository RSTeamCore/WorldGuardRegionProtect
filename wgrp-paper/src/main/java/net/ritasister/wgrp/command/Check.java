package net.ritasister.wgrp.command;

import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public record Check(
        @NotNull String region,
        @NotNull World finalWorld
) {
}
