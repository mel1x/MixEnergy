package com.m1x.mixenergy.compat.combatroll;

// Compiled only for targets whose gradle.properties declares deps_combatroll.
//? if combatroll {
import com.m1x.mixenergy.client.EnergyOverlayHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
// Combat Roll 1.3.0 (1.20.2) kept RollManager on MinecraftClientExtension under
// net.combatroll.client; 1.3.3 (1.20.1) moved it onto LocalPlayer via RollingEntity,
// and 2.0+ (NeoForge 1.21+) renamed the root package to net.combat_roll.
//? if <1.20.2 {
import net.combatroll.client.Keybindings;
import net.combatroll.internals.RollManager;
import net.combatroll.internals.RollingEntity;
//?} elif <1.21 {
/*import net.combatroll.client.Keybindings;
import net.combatroll.client.MinecraftClientExtension;
import net.combatroll.client.RollManager;
*///?} else {
/*import net.combat_roll.client.Keybindings;
import net.combat_roll.internals.RollManager;
import net.combat_roll.internals.RollingEntity;
*///?}

public final class CombatRollClientCompat {
    public static final String MOD_ID = "combatroll";

    private static RollManager lockedRollManager;

    private CombatRollClientCompat() {
    }

    public static void reset() {
        lockedRollManager = null;
    }

    public static void syncFatigueLock(Minecraft minecraft, LocalPlayer player, boolean fatigued) {
        RollManager rollManager = getRollManager(minecraft, player);
        if (!fatigued) {
            if (lockedRollManager != null) {
                if (rollManager == lockedRollManager) {
                    rollManager.isEnabled = true;
                }
                lockedRollManager = null;
            }
            return;
        }

        if (rollManager != null && rollManager.isEnabled) {
            rollManager.isEnabled = false;
            lockedRollManager = rollManager;
        }

        boolean rollPressed = Keybindings.roll.isDown();
        while (Keybindings.roll.consumeClick()) {
            rollPressed = true;
        }
        if (rollPressed) {
            Keybindings.roll.setDown(false);
            if (rollManager != null
                    && rollManager == lockedRollManager
                    && !rollManager.isRolling()
                    //? if <26.2 {
                    && minecraft.screen == null
                    //?} else {
                    /*&& minecraft.gui.screen() == null
                    *///?}
                    && !minecraft.isPaused()) {
                EnergyOverlayHandler.triggerActionRejectedFeedback();
            }
        }
    }

    private static RollManager getRollManager(Minecraft minecraft, LocalPlayer player) {
        //? if <1.20.2 {
        return player instanceof RollingEntity rollingEntity ? rollingEntity.getRollManager() : null;
        //?} elif <1.21 {
        /*return minecraft instanceof MinecraftClientExtension extension
                ? extension.getRollManager()
                : null;
        *///?} else {
        /*return player instanceof RollingEntity rollingEntity ? rollingEntity.getRollManager() : null;
        *///?}
    }
}
//?}
