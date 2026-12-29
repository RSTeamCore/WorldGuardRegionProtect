package net.ritasister.wgrp.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.ritasister.wgrp.WorldGuardRegionProtectPaperPlugin;
import net.ritasister.wgrp.papi.handler.PlaceholderHandler;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlaceholderAPIExpansion extends PlaceholderExpansion {

    private final WorldGuardRegionProtectPaperPlugin wgrpPlugin;
    private final Map<String, PlaceholderHandler> handlers = new ConcurrentHashMap<>();

    public PlaceholderAPIExpansion(@NotNull WorldGuardRegionProtectPaperPlugin wgrpPlugin) {
        this.wgrpPlugin = wgrpPlugin;
    }

    public void registerHandler(
            @NotNull PlaceholderHandler handler
    ) {
        handlers.put(
                handler.getIdentifier().toLowerCase(Locale.ROOT),
                handler
        );
    }

    @Override
    public @NotNull String getIdentifier() {
        return "wgrp";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", wgrpPlugin.getBootstrap()
                .getLoader()
                .getDescription()
                .getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return wgrpPlugin.getBootstrap()
                .getLoader()
                .getDescription()
                .getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public @Nullable String onRequest(
            @Nullable OfflinePlayer player,
            @NotNull String identifier
    ) {
        if (player == null || identifier.isBlank()) {
            return "";
        }

        final PlaceholderHandler handler = handlers.get(
                identifier.toLowerCase(Locale.ROOT)
        );

        return handler != null
                ? handler.onRequest(player, identifier)
                : null;
    }
}
