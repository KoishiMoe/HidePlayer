package dev.lolihub.hideplayer.core;

import dev.lolihub.hideplayer.HidePlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

public class PlayerCapability {
    private static final Identifier HIDE_SYSTEM_MESSAGE = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "hide/systemmessage");
    private static final Identifier HIDE_IN_GAME = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "hide/ingame");
    private static final Identifier HIDE_STATUS_AND_QUERY = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "hide/statusandquery");
    private static final Identifier HIDE_SCOREBOARD = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "hide/scoreboard");
    private static final Identifier HIDE_LOCATOR_BAR = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "hide/locatorbar");
    private static final Identifier PRIVILEGE_SEE_HIDDEN_PLAYER = Identifier.fromNamespaceAndPath(HidePlayer.MOD_ID, "privilege/seehiddenplayer");

    static class HideFrom {
        boolean systemMessage = false;

        boolean inGame = false;  // tab list, social, target selector, chat, and rendering.

        boolean statusAndQuery = false;
        boolean scoreBoard = false;
        boolean locatorBar = false;
    }

    static class Privilege {
        boolean canSeeHiddenPlayer = false;
    }

    HideFrom hideFrom = new HideFrom();
    Privilege privilege = new Privilege();
    ServerPlayer player;  // Store player instead of uuid, as the player object is needed to check permissions

    public PlayerCapability(ServerPlayer player) {
        this.player = player;
        this.flush();
    }

    public boolean canSeeHiddenPlayer() {
        return this.privilege.canSeeHiddenPlayer;
    }

    public boolean hideSystemMessage() {
        return this.hideFrom.systemMessage;
    }

    public boolean showInGame() {
        return !this.hideFrom.inGame;
    }

    public boolean showInGame(ServerPlayer player) {
        return this.showInGame()
                || player.getStringUUID().equals(this.player.getStringUUID())
                || HidePlayer.getVisibilityManager().getPlayerCapability(player).canSeeHiddenPlayer();
    }

    public boolean showStatusAndQuery() {
        return !this.hideFrom.statusAndQuery;
    }

    public boolean showInLocatorBar() {
        return !this.hideFrom.locatorBar;
    }

    public boolean showInLocatorBar(ServerPlayer player) {
        return this.showInLocatorBar()
                || player.getStringUUID().equals(this.player.getStringUUID())
                || HidePlayer.getVisibilityManager().getPlayerCapability(player).canSeeHiddenPlayer();
    }

    public void flush() {
        if (this.player != null) {
            this.hideFrom.systemMessage = this.player.checkPermission(HIDE_SYSTEM_MESSAGE, false);
            this.hideFrom.inGame = this.player.checkPermission(HIDE_IN_GAME, false);
            this.hideFrom.statusAndQuery = this.player.checkPermission(HIDE_STATUS_AND_QUERY, false);
            this.hideFrom.scoreBoard = this.player.checkPermission(HIDE_SCOREBOARD, false);
            this.hideFrom.locatorBar = this.player.checkPermission(HIDE_LOCATOR_BAR, false);
            this.privilege.canSeeHiddenPlayer = this.player.checkPermission(PRIVILEGE_SEE_HIDDEN_PLAYER, PermissionLevel.GAMEMASTERS);
        }
        if (this.hideFrom.scoreBoard) {
            HidePlayer.getVisibilityManager().getScoreBoardCache().add(this.player.getGameProfile().name());
        } else {
            HidePlayer.getVisibilityManager().getScoreBoardCache().remove(this.player.getGameProfile().name());
        }
    }
}
