/*
 * This file is part of build-ffa - https://github.com/florianreuth/build-ffa
 * Copyright (C) 2026-2027 Florian Reuth <git@florianreuth.de>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package de.florianreuth.buildffa.command;

import de.florianreuth.buildffa.BuildFFA;
import de.florianreuth.buildffa.util.Branding;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class BuildFFAAdminCommand implements CommandExecutor, TabCompleter {

    private final BuildFFA plugin;

    public BuildFFAAdminCommand(BuildFFA plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("buildffa.admin")) {
            Branding.send(sender, Component.text("You do not have permission.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            Branding.send(sender, Component.text("Usage: /buildffa <reload|setspawn|info|buildmode>", NamedTextColor.YELLOW));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadRuntimeConfig();
                Branding.send(sender, Component.text("Configuration reloaded.", NamedTextColor.GREEN));
            }
            case "setspawn" -> {
                if (!(sender instanceof final Player player)) {
                    Branding.send(sender, Component.text("Only players can use this sub command.", NamedTextColor.RED));
                    return true;
                }
                plugin.getArenaService().addSpawn(player.getLocation());
                Branding.send(sender, Component.text("Added spawn point #" + plugin.getArenaService().getSpawnCount(), NamedTextColor.GREEN));
            }
            case "info" -> Branding.send(
                sender,
                Component.text("Spawns: ", NamedTextColor.GRAY)
                    .append(Component.text(plugin.getArenaService().getSpawnCount(), NamedTextColor.GOLD))
                    .append(Component.text(" | Kits: ", NamedTextColor.GRAY))
                    .append(Component.text(plugin.getKitService().getKits().size(), NamedTextColor.GOLD))
            );
            case "buildmode" -> {
                if (!(sender instanceof final Player player)) {
                    Branding.send(sender, Component.text("Only players can use this sub command.", NamedTextColor.RED));
                    return true;
                }

                boolean enabled;
                if (args.length >= 2) {
                    final String mode = args[1].toLowerCase();
                    switch (mode) {
                        case "on" -> enabled = true;
                        case "off" -> enabled = false;
                        case "toggle" -> {
                            enabled = plugin.getBuildService().toggleBuildMode(player.getUniqueId());
                            Branding.send(
                                player,
                                Component.text("Build mode ", NamedTextColor.GRAY)
                                    .append(Component.text(enabled ? "enabled" : "disabled", enabled ? NamedTextColor.GREEN : NamedTextColor.RED))
                                    .append(Component.text(".", NamedTextColor.GRAY))
                            );
                            return true;
                        }
                        case "status" -> {
                            enabled = plugin.getBuildService().isBuildMode(player.getUniqueId());
                            Branding.send(
                                player,
                                Component.text("Build mode is currently ", NamedTextColor.GRAY)
                                    .append(Component.text(enabled ? "ON" : "OFF", enabled ? NamedTextColor.GREEN : NamedTextColor.RED))
                                    .append(Component.text(".", NamedTextColor.GRAY))
                            );
                            return true;
                        }
                        default -> {
                            Branding.send(sender, Component.text("Usage: /buildffa buildmode [on|off|toggle|status]", NamedTextColor.YELLOW));
                            return true;
                        }
                    }
                    plugin.getBuildService().setBuildMode(player.getUniqueId(), enabled);
                } else {
                    enabled = plugin.getBuildService().toggleBuildMode(player.getUniqueId());
                }

                Branding.send(
                    player,
                    Component.text("Build mode ", NamedTextColor.GRAY)
                        .append(Component.text(enabled ? "enabled" : "disabled", enabled ? NamedTextColor.GREEN : NamedTextColor.RED))
                        .append(Component.text(".", NamedTextColor.GRAY))
                );
            }
            default ->
                Branding.send(sender, Component.text("Usage: /buildffa <reload|setspawn|info|buildmode>", NamedTextColor.YELLOW));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("buildffa.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            return List.of("reload", "setspawn", "info", "buildmode");
        }

        if (args.length == 2 && "buildmode".equalsIgnoreCase(args[0])) {
            return List.of("on", "off", "toggle", "status");
        }

        return Collections.emptyList();
    }

}

