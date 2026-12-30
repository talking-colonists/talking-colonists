package me.sshcrack.mc_talking.util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
/*? if >=26 {*/
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.Permissions;

import java.net.URI;
*//*?}*/

/**
 * Player, chat and permission calls whose names differ between the supported Minecraft versions.
 *
 * <p>Parameters are {@link ServerPlayer}, the type callers hold: widening it to Player would make the
 * bytecode verifier load Minecraft classes in unit tests.</p>
 */
public final class PlayerCompat {
    private PlayerCompat() {
    }

    /** Shows {@code message} above the hotbar. */
    public static void showActionBar(ServerPlayer player, Component message) {
        /*? if >=26 {*/
        /*player.sendOverlayMessage(message);
        *//*?} else {*/
        player.displayClientMessage(message, true);
        /*?}*/
    }

    /** Whether the player may use game master commands (permission level 2). */
    public static boolean isGameMaster(ServerPlayer player) {
        /*? if >=26 {*/
        /*return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        *//*?} else {*/
        return player.hasPermissions(2);
        /*?}*/
    }

    /** Whether the command source may use game master commands (permission level 2). */
    public static boolean isGameMaster(CommandSourceStack source) {
        /*? if >=26 {*/
        /*return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        *//*?} else {*/
        return source.hasPermission(2);
        /*?}*/
    }

    /** Whether the player has the highest permission level (4). */
    public static boolean isServerOwner(ServerPlayer player) {
        /*? if >=26 {*/
        /*return player.permissions().hasPermission(Permissions.COMMANDS_OWNER);
        *//*?} else {*/
        return player.hasPermissions(4);
        /*?}*/
    }

    public static boolean isDay(Level level) {
        /*? if >=26 {*/
        /*return level.isBrightOutside();
        *//*?} else {*/
        return level.isDay();
        /*?}*/
    }

    /** The time of day in ticks, counted since the world was created. */
    public static long dayTime(Level level) {
        /*? if >=26 {*/
        /*return level.getOverworldClockTime();
        *//*?} else {*/
        return level.getDayTime();
        /*?}*/
    }

    public static String profileName(ServerPlayer player) {
        /*? if >=26 {*/
        /*return player.getGameProfile().name();
        *//*?} else {*/
        return player.getGameProfile().getName();
        /*?}*/
    }

    /** Whether the player hosts the integrated server. */
    public static boolean isSingleplayerOwner(MinecraftServer server, ServerPlayer player) {
        /*? if >=26 {*/
        /*return server.isSingleplayerOwner(player.nameAndId());
        *//*?} else {*/
        return server.isSingleplayerOwner(player.getGameProfile());
        /*?}*/
    }

    public static ClickEvent openUrl(String url) {
        /*? if >=26 {*/
        /*return new ClickEvent.OpenUrl(URI.create(url));
        *//*?} else {*/
        return new ClickEvent(ClickEvent.Action.OPEN_URL, url);
        /*?}*/
    }

    public static ClickEvent runCommand(String command) {
        /*? if >=26 {*/
        /*return new ClickEvent.RunCommand(command);
        *//*?} else {*/
        return new ClickEvent(ClickEvent.Action.RUN_COMMAND, command);
        /*?}*/
    }
}
