package com.m1x.mixenergy.client;

import com.m1x.mixenergy.MixEnergy;
import com.m1x.mixenergy.common.PlayerEnergyManager;
//? if combatroll {
import com.m1x.mixenergy.compat.combatroll.CombatRollClientCompat;
//?}
import com.m1x.mixenergy.network.EnergyActionPacket;
import com.m1x.mixenergy.network.NetworkHandler;
import com.m1x.mixenergy.registry.MixEnergyEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
//? if forge {
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
//? if <1.21.6 {
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {
/*import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
*///?}
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
//?} else {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
*///?}

//? if forge {
@Mod.EventBusSubscriber(modid = MixEnergy.MOD_ID, value = Dist.CLIENT)
//?} else {
/*@EventBusSubscriber(modid = MixEnergy.MOD_ID, value = Dist.CLIENT)
*///?}
public final class ClientMovementHandler {
    /**
     * How often an unchanged movement state is repeated to the server. The reports are
     * edge triggered, so the refresh is what keeps a lost packet - or a server that has
     * dropped the state on its own - from leaving the two sides disagreeing for good.
     */
    private static final int MOVEMENT_HEARTBEAT_TICKS = 10;
    /**
     * How long a sprint stop the server asked for keeps the mod from reporting the sprint
     * again. Without the delay a stop that arrives while the client still thinks it has
     * energy would be answered with an immediate resume.
     */
    private static final int SPRINT_RESUME_DELAY_TICKS = 2;

    private static final MovementReport SPRINT_REPORT = new MovementReport(
            EnergyActionPacket.ActionType.SPRINT_START,
            EnergyActionPacket.ActionType.SPRINT_STOP
    );
    private static final MovementReport FAST_SWIMMING_REPORT = new MovementReport(
            EnergyActionPacket.ActionType.FAST_SWIMMING_START,
            EnergyActionPacket.ActionType.FAST_SWIMMING_STOP
    );

    private static boolean sprintStoppedByMod;
    private static int sprintResumeDelay;
    //? if combatroll {
    private static boolean combatRollChecked;
    private static boolean combatRollLoaded;

    private static boolean isCombatRollLoaded() {
        if (!combatRollChecked) {
            combatRollLoaded = ModList.get().isLoaded("combatroll");
            combatRollChecked = true;
        }
        return combatRollLoaded;
    }
    //?}

    private ClientMovementHandler() {
    }

    public static void forceStopFastMovement() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        sprintResumeDelay = SPRINT_RESUME_DELAY_TICKS;
        minecraft.options.keySprint.setDown(false);
        if (isExcludedFromMovementCost(player)) {
            return;
        }
        player.setSwimming(false);
        if (player.isSprinting()) {
            player.setSprinting(false);
            if (!sprintStoppedByMod) {
                sendSprintCommand(player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING);
                sprintStoppedByMod = true;
            }
        }
        // Never clear sprintStoppedByMod here: a STOP_SWIMMING packet can arrive after
        // our own post-tick already cleared player.isSprinting(), while LocalPlayer still
        // believes the server thinks the player is sprinting.
    }

    public static boolean isExcludedFromMovementCost(Player player) {
        return player.isPassenger()
                || player.isFallFlying()
                || player.isAutoSpinAttack()
                || player.getAbilities().flying;
    }

    //? if forge {
    //? if <1.21.1 {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            tickPre();
        } else if (event.phase == TickEvent.Phase.END) {
            tickPost();
        }
    }
    //?} else {
    /*@SubscribeEvent
    public static void onClientTickPre(TickEvent.ClientTickEvent.Pre event) {
        tickPre();
    }

    @SubscribeEvent
    public static void onClientTickPost(TickEvent.ClientTickEvent.Post event) {
        tickPost();
    }
    *///?}
    //?} else {
    /*@SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        tickPre();
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        tickPost();
    }
    *///?}

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null || event.getEntity() != player) {
            return;
        }

        GameType gameMode = minecraft.gameMode.getPlayerMode();
        if (gameMode != GameType.SURVIVAL && gameMode != GameType.ADVENTURE) {
            return;
        }

        float breakCost = EnergyOverlayHandler.getBlockBreakCost();
        if (breakCost <= 0.0f || EnergyOverlayHandler.getEnergyValue() >= breakCost) {
            return;
        }

        float hardness = event.getState().getDestroySpeed(
                player.level(),
                //? if forge && >=26.3 {
                /*event.getPosition()
                *///?} else {
                event.getPosition().orElse(player.blockPosition())
                //?}
        );
        if (hardness > 0.0f) {
            event.setNewSpeed(0.0f);
            EnergyOverlayHandler.triggerActionRejectedFeedback();
        }
    }

    /**
     * Runs BEFORE {@code LocalPlayer.tick()}, {@code aiStep()}, {@code travel()},
     * {@code updateSwimming()}, {@code updatePlayerPose()}, and {@code sendPosition()}.
     * Suppressing sprint/swim/jump here prevents one-tick underwater diving flashes and
     * vertical jump rubberbanding.
     */
    private static void tickPre() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null) {
            //? if combatroll {
            if (isCombatRollLoaded()) {
                CombatRollClientCompat.reset();
            }
            //?}
            return;
        }

        GameType gameMode = minecraft.gameMode.getPlayerMode();
        if (gameMode != GameType.SURVIVAL && gameMode != GameType.ADVENTURE) {
            //? if combatroll {
            if (isCombatRollLoaded()) {
                CombatRollClientCompat.syncFatigueLock(minecraft, player, false);
            }
            //?}
            return;
        }

        boolean exhausted = EnergyOverlayHandler.getEnergyValue()
                < PlayerEnergyManager.SPRINT_ENERGY_THRESHOLD;
        boolean fatigued = MixEnergyEffects.isFatigued(player);
        //? if combatroll {
        if (isCombatRollLoaded()) {
            CombatRollClientCompat.syncFatigueLock(minecraft, player, fatigued);
        }
        //?}
        if (exhausted || fatigued) {
            minecraft.options.keySprint.setDown(false);
            if (!isExcludedFromMovementCost(player)) {
                player.setSwimming(false);
                if (player.isSprinting()) {
                    player.setSprinting(false);
                    if (!sprintStoppedByMod) {
                        sendSprintCommand(
                                player,
                                ServerboundPlayerCommandPacket.Action.STOP_SPRINTING
                        );
                        sprintStoppedByMod = true;
                    }
                }
            }
        }

        float jumpCost = EnergyOverlayHandler.getJumpCost();
        if (jumpCost > 0.0f
                && EnergyOverlayHandler.getEnergyValue() < jumpCost
                && player.onGround()
                && !player.isInWater()
                && !player.isInLava()
                && !player.onClimbable()
                && !isExcludedFromMovementCost(player)
                && minecraft.options.keyJump.isDown()) {
            minecraft.options.keyJump.setDown(false);
            EnergyOverlayHandler.triggerActionRejectedFeedback();
        }
    }

    private static void tickPost() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null) {
            SPRINT_REPORT.reset();
            FAST_SWIMMING_REPORT.reset();
            sprintStoppedByMod = false;
            sprintResumeDelay = 0;
            return;
        }

        if (sprintResumeDelay > 0) {
            sprintResumeDelay--;
        }

        GameType gameMode = minecraft.gameMode.getPlayerMode();
        if (gameMode != GameType.SURVIVAL && gameMode != GameType.ADVENTURE) {
            resumeSprintIfStoppedByMod(player);
            SPRINT_REPORT.update(false);
            FAST_SWIMMING_REPORT.update(false);
            return;
        }

        boolean exhausted = EnergyOverlayHandler.getEnergyValue()
                < PlayerEnergyManager.SPRINT_ENERGY_THRESHOLD;
        boolean fatigued = MixEnergyEffects.isFatigued(player);
        if (exhausted || fatigued) {
            stopFastMovementFromPostTick(player);
        } else {
            resumeSprintIfStoppedByMod(player);
        }

        boolean fastMovementAllowed = !exhausted && !fatigued && !isExcludedFromMovementCost(player);
        boolean fastSwimming = fastMovementAllowed
                && EnergyOverlayHandler.getSwimmingCostPerTick() > 0.0f
                && player.isInWater()
                && (player.isSwimming() || (player.isUnderWater() && player.isSprinting()));
        boolean sprinting = fastMovementAllowed
                && !fastSwimming
                && EnergyOverlayHandler.getSprintCostPerTick() > 0.0f
                && !player.isInWater()
                && player.isSprinting();
        SPRINT_REPORT.update(sprinting);
        FAST_SWIMMING_REPORT.update(fastSwimming);
    }

    private static void stopFastMovementFromPostTick(LocalPlayer player) {
        if (isExcludedFromMovementCost(player)) {
            return;
        }
        player.setSwimming(false);
        if (!player.isSprinting()) {
            // Safe to clear only here after LocalPlayer.tick() ran without re-setting sprint.
            sprintStoppedByMod = false;
            return;
        }

        player.setSprinting(false);
        if (!sprintStoppedByMod) {
            sendSprintCommand(player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING);
            sprintStoppedByMod = true;
        }
    }

    private static void resumeSprintIfStoppedByMod(LocalPlayer player) {
        if (!sprintStoppedByMod || sprintResumeDelay > 0) {
            return;
        }

        sprintStoppedByMod = false;
        if (player.isSprinting()) {
            sendSprintCommand(player, ServerboundPlayerCommandPacket.Action.START_SPRINTING);
        }
    }

    private static void sendSprintCommand(
            LocalPlayer player,
            ServerboundPlayerCommandPacket.Action action
    ) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new ServerboundPlayerCommandPacket(player, action));
        }
    }

    /** One reported movement state: sent when it changes and refreshed while it holds. */
    private static final class MovementReport {
        private final EnergyActionPacket.ActionType startAction;
        private final EnergyActionPacket.ActionType stopAction;
        private boolean reported;
        private int heartbeat;

        private MovementReport(
                EnergyActionPacket.ActionType startAction,
                EnergyActionPacket.ActionType stopAction
        ) {
            this.startAction = startAction;
            this.stopAction = stopAction;
        }

        private void update(boolean active) {
            boolean heartbeatDue = active && ++heartbeat >= MOVEMENT_HEARTBEAT_TICKS;
            if (active != reported || heartbeatDue) {
                NetworkHandler.sendToServer(
                        new EnergyActionPacket(active ? startAction : stopAction)
                );
                reported = active;
                heartbeat = 0;
            } else if (!active) {
                heartbeat = 0;
            }
        }

        private void reset() {
            reported = false;
            heartbeat = 0;
        }
    }
}
