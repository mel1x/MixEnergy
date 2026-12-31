package com.m1x.mixenergy.common;

import com.m1x.mixenergy.MixEnergy;
import com.m1x.mixenergy.common.config.MixEnergyConfig;
import com.m1x.mixenergy.common.entity.EnergyOrbEntity;
import com.m1x.mixenergy.network.EnergyActionPacket;
import com.m1x.mixenergy.network.EnergyUpdatePacket;
import com.m1x.mixenergy.network.NetworkHandler;
import com.m1x.mixenergy.registry.MixEnergyAttributes;
import com.m1x.mixenergy.registry.MixEnergyEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
//? if forge {
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
//? if <1.21.6 {
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {
/*import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
*///?}
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
//?} else {
/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
// BlockEvent.BreakEvent became a top-level BreakBlockEvent in NeoForge 26.1.2.
//? if >=26.1.2 {
/^import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
^///?}
*///?}

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//? if forge {
@Mod.EventBusSubscriber(modid = MixEnergy.MOD_ID)
//?} else {
/*@EventBusSubscriber(modid = MixEnergy.MOD_ID)
*///?}
public final class PlayerEnergyManager {
    public static final float SPRINT_ENERGY_THRESHOLD = 0.5f;

    private static final int FATIGUE_DURATION_TICKS = 100;
    private static final long FATIGUE_MIN_TICKS = 20L;
    private static final int SHIELD_BREAK_COOLDOWN_TICKS = 40;
    /**
     * How often a still-changing value is pushed to the client. The client predicts the
     * continuous drain itself, so this only bounds how far that prediction may drift.
     * Nothing is sent while value, trend, and effective costs are all unchanged.
     */
    private static final int CLIENT_SYNC_INTERVAL_TICKS = 2;
    private static final long REGEN_INTERVAL_TICKS = 3L;
    private static final long MAX_REGEN_BOOST_TIME_TICKS = 60L;
    private static final long BETTER_COMBAT_ATTACK_TIMEOUT_TICKS = 15L;
    private static final long EPIC_FIGHT_ATTACK_TIMEOUT_TICKS = 20L;
    /**
     * How long a reported sprint or fast-swim is acted on without being refreshed.
     * The client repeats the report every ten ticks, so this bounds stale states if
     * packets are lost or dropped during transitions.
     */
    private static final long CLIENT_SPRINT_TIMEOUT_TICKS = 20L;
    private static final long CLIENT_FAST_SWIMMING_TIMEOUT_TICKS = 20L;
    private static final long WATER_GRACE_TICKS = 4L;
    private static final long CAMPFIRE_CACHE_TICKS = 10L;
    private static final long BREAK_REJECT_THROTTLE_TICKS = 10L;
    private static final double STILL_DISTANCE_SQR = 0.0004;
    private static final float TREND_EPSILON = 0.0005f;
    private static final float COST_EPSILON = 0.0005f;

    private static final Map<UUID, SyncState> SYNC_STATES = new ConcurrentHashMap<>();
    private static final Map<UUID, BetterCombatAttackState> BETTER_COMBAT_ATTACKS =
            new ConcurrentHashMap<>();
    private static final Map<UUID, Long> EPIC_FIGHT_ATTACKS = new ConcurrentHashMap<>();
    /** Game time each reported fast-swim stops counting at, by player. */
    private static final Map<UUID, Long> CLIENT_FAST_SWIMMING = new ConcurrentHashMap<>();
    /** Game time each reported sprint stops counting at, by player. */
    private static final Map<UUID, Long> CLIENT_SPRINTING = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_IN_WATER_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> FATIGUE_APPLIED_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, PlayerPos> LAST_PLAYER_POS = new ConcurrentHashMap<>();
    private static final Map<UUID, CampfireState> CAMPFIRE_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_BREAK_REJECT_TICK = new ConcurrentHashMap<>();

    private PlayerEnergyManager() {
    }

    //? if forge {
    //? if <1.21.1 {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!usesEnergy(player)) {
            clearMovementAndCombatState(player.getUUID());
            return;
        }
        tickPlayer(player);
    }
    //?} elif <1.21.10 {
    /*@SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!usesEnergy(player)) {
            clearMovementAndCombatState(player.getUUID());
            return;
        }
        tickPlayer(player);
    }
    *///?} else {
    /*@SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side() != LogicalSide.SERVER
                || !(event.player() instanceof ServerPlayer player)) {
            return;
        }
        if (!usesEnergy(player)) {
            clearMovementAndCombatState(player.getUUID());
            return;
        }
        tickPlayer(player);
    }
    *///?}
    //?} else {
    /*@SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!usesEnergy(player)) {
            clearMovementAndCombatState(player.getUUID());
            return;
        }
        tickPlayer(player);
    }
    *///?}

    private static void tickPlayer(ServerPlayer player) {
        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return;
        }

        long gameTime = player.level().getGameTime();
        reconcilePlayerEnergy(player, energyData, gameTime);
        updatePlayerPosition(player);

        if (player.isInWater()) {
            LAST_IN_WATER_TICK.put(player.getUUID(), gameTime);
        }

        boolean forceSync = enforceExhaustion(player, energyData, gameTime);
        boolean movementBlocked = energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD
                || MixEnergyEffects.isFatigued(player);

        if (!movementBlocked) {
            float movementCost = getMovementCost(player, gameTime);
            if (movementCost > 0.0f) {
                float previousEnergy = energyData.getEnergy();
                energyData.setEnergy(previousEnergy - movementCost);
                energyData.setLastActionTick(gameTime);
                boolean justExhausted = previousEnergy >= SPRINT_ENERGY_THRESHOLD
                        && energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD;
                forceSync |= justExhausted;

                if (justExhausted) {
                    applyFatigue(player);
                    forceStopFastMovement(player);
                }
            }
        }

        regenerateEnergyIfReady(player, gameTime, energyData);
        syncEnergyToClient(player, energyData, forceSync);
    }

    private static void reconcilePlayerEnergy(
            ServerPlayer player,
            PlayerEnergyData energyData,
            long gameTime
    ) {
        if (!energyData.isMaxEnergyMigrated()) {
            MixEnergyAttributes.setBaseMaxEnergy(player, energyData.getMaxEnergy());
            energyData.setMaxEnergyMigrated(true);
        }

        float effectiveMax = MixEnergyAttributes.getMaxEnergy(player, energyData.getMaxEnergy());
        if (Math.abs(effectiveMax - energyData.getMaxEnergy()) > 0.001f) {
            energyData.setMaxEnergy(effectiveMax);
        }

        if (energyData.getLastActionTick() > gameTime) {
            energyData.setLastActionTick(gameTime);
        }
        if (energyData.getLastRegenTick() > gameTime) {
            energyData.setLastRegenTick(gameTime);
        }
    }

    private static void updatePlayerPosition(ServerPlayer player) {
        double x = player.getX();
        double z = player.getZ();
        PlayerPos previous = LAST_PLAYER_POS.get(player.getUUID());
        boolean standingStill = false;
        if (previous != null) {
            double dx = x - previous.x;
            double dz = z - previous.z;
            standingStill = (dx * dx + dz * dz) < STILL_DISTANCE_SQR;
        }
        LAST_PLAYER_POS.put(player.getUUID(), new PlayerPos(x, z, standingStill));
    }

    private static boolean isStandingStill(ServerPlayer player) {
        PlayerPos pos = LAST_PLAYER_POS.get(player.getUUID());
        return pos != null && pos.standingStill;
    }

    private static boolean isExcludedFromMovementCost(Player player) {
        return player.isPassenger()
                || player.isFallFlying()
                || player.isAutoSpinAttack()
                || player.getAbilities().flying;
    }

    private static float getMovementCost(ServerPlayer player, long gameTime) {
        if (isFastSwimming(player, gameTime)) {
            if (!MixEnergyConfig.ENERGY_COST_FOR_SWIMMING.get()) {
                return 0.0f;
            }
            return EnergySynergies.getEffectiveCost(
                    player,
                    EnergySynergies.ActionCategory.SWIMMING,
                    MixEnergyConfig.FAST_SWIMMING_ENERGY_COST.get().floatValue()
            );
        }
        if (isSprinting(player, gameTime)) {
            if (!MixEnergyConfig.ENERGY_COST_FOR_SPRINTING.get()) {
                return 0.0f;
            }
            return EnergySynergies.getEffectiveCost(
                    player,
                    EnergySynergies.ActionCategory.SPRINTING,
                    MixEnergyConfig.SPRINT_ENERGY_COST.get().floatValue()
            );
        }
        return 0.0f;
    }

    /**
     * Whether the player is sprinting on land for energy purposes. Mutually exclusive
     * with swimming and excludes passengers, elytra flight, riptide, and creative flight.
     */
    private static boolean isSprinting(ServerPlayer player, long gameTime) {
        if (isExcludedFromMovementCost(player) || player.isInWater()) {
            return false;
        }
        if (player.isSprinting()) {
            return true;
        }

        Long reportedUntil = CLIENT_SPRINTING.get(player.getUUID());
        if (reportedUntil == null) {
            return false;
        }
        if (gameTime > reportedUntil) {
            CLIENT_SPRINTING.remove(player.getUUID(), reportedUntil);
            return false;
        }
        return true;
    }

    private static boolean isFastSwimming(ServerPlayer player, long gameTime) {
        UUID uuid = player.getUUID();
        if (isExcludedFromMovementCost(player)) {
            CLIENT_FAST_SWIMMING.remove(uuid);
            return false;
        }

        boolean inWater = player.isInWater();
        boolean recentlyInWater = isRecentlyInWater(uuid, inWater, gameTime);
        if (!recentlyInWater) {
            CLIENT_FAST_SWIMMING.remove(uuid);
            return false;
        }

        Long reportedUntil = CLIENT_FAST_SWIMMING.get(uuid);
        if (reportedUntil != null) {
            if (gameTime <= reportedUntil) {
                return true;
            }
            CLIENT_FAST_SWIMMING.remove(uuid, reportedUntil);
        }

        return inWater && (player.isSwimming() || (player.isUnderWater() && player.isSprinting()));
    }

    private static boolean isRecentlyInWater(UUID uuid, boolean currentlyInWater, long gameTime) {
        if (currentlyInWater) {
            return true;
        }
        Long lastInWater = LAST_IN_WATER_TICK.get(uuid);
        return lastInWater != null && gameTime - lastInWater <= WATER_GRACE_TICKS;
    }

    private static boolean enforceExhaustion(
            ServerPlayer player,
            PlayerEnergyData energyData,
            long gameTime
    ) {
        UUID uuid = player.getUUID();
        boolean exhausted = energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD;
        boolean fatigued = MixEnergyEffects.isFatigued(player);

        if (fatigued && !exhausted) {
            float threshold = MixEnergyConfig.FATIGUE_RECOVERY_THRESHOLD.get().floatValue();
            Long appliedAt = FATIGUE_APPLIED_TICK.get(uuid);
            if (threshold > 0.0f
                    && energyData.getEnergy() >= energyData.getMaxEnergy() * threshold
                    && (appliedAt == null || gameTime - appliedAt >= FATIGUE_MIN_TICKS)) {
                MixEnergyEffects.clearFatigue(player);
                FATIGUE_APPLIED_TICK.remove(uuid);
                return true;
            }
        }

        if (!exhausted && !fatigued) {
            return false;
        }

        boolean fatigueApplied = false;
        if (exhausted && !fatigued) {
            applyFatigue(player);
            fatigueApplied = true;
        }

        boolean clientReportedFastSwimming =
                CLIENT_FAST_SWIMMING.remove(uuid) != null;
        boolean clientReportedSprinting =
                CLIENT_SPRINTING.remove(uuid) != null;
        if (!isExcludedFromMovementCost(player)
                && (player.isSprinting()
                || player.isSwimming()
                || clientReportedFastSwimming
                || clientReportedSprinting)) {
            forceStopFastMovement(player);
            return true;
        }
        return fatigueApplied;
    }

    private static void regenerateEnergyIfReady(
            ServerPlayer player,
            long gameTime,
            PlayerEnergyData energyData
    ) {
        float amount = getRegenerationPulseAmount(player, gameTime, energyData);
        if (amount <= 0.0f
                || gameTime - energyData.getLastRegenTick() < REGEN_INTERVAL_TICKS) {
            return;
        }

        energyData.setEnergy(energyData.getEnergy() + amount);
        energyData.setLastRegenTick(gameTime);
    }

    private static float getRegenerationPulseAmount(
            ServerPlayer player,
            long gameTime,
            PlayerEnergyData energyData
    ) {
        if (energyData.getEnergy() >= energyData.getMaxEnergy()) {
            return 0.0f;
        }

        float speedMultiplier =
                MixEnergyConfig.ENERGY_REGEN_SPEED_MULTIPLIER.get().floatValue();
        if (speedMultiplier <= 0.0f) {
            return 0.0f;
        }

        boolean contextual = MixEnergyConfig.CONTEXTUAL_REGENERATION.get();
        boolean nearCampfire = contextual && isNearLitCampfireCached(player, gameTime);
        int cooldownTicks = MixEnergyConfig.ENERGY_REGEN_COOLDOWN_TICKS.get();
        if (nearCampfire) {
            cooldownTicks /= 2;
        }

        long idleTicks = Math.max(0L, gameTime - energyData.getLastActionTick());
        if (idleTicks <= cooldownTicks) {
            return 0.0f;
        }

        long boostedIdleTicks = idleTicks - cooldownTicks;
        float boostFraction = Math.min(
                1.0f,
                (float) boostedIdleTicks / MAX_REGEN_BOOST_TIME_TICKS
        );
        float baseRate = MixEnergyConfig.BASE_ENERGY_REGEN_RATE.get().floatValue();
        float maxRate = Math.max(
                baseRate,
                MixEnergyConfig.MAX_ENERGY_REGEN_RATE.get().floatValue()
        );
        float amount = (baseRate + (maxRate - baseRate) * boostFraction)
                * speedMultiplier
                * EnergySynergies.getRegenEffectMultiplier(player);

        if (contextual) {
            if (player.isPassenger() || isStandingStill(player)) {
                amount *= 1.4f;
            }
            if (nearCampfire) {
                amount *= 1.5f;
            }
            int foodLevel = player.getFoodData().getFoodLevel();
            if (foodLevel >= 18) {
                amount *= 1.15f;
            } else if (foodLevel <= 6) {
                amount *= 0.65f;
            }
        }

        return Math.max(0.0f, amount);
    }

    private static boolean isNearLitCampfireCached(ServerPlayer player, long gameTime) {
        UUID uuid = player.getUUID();
        CampfireState cached = CAMPFIRE_CACHE.get(uuid);
        if (cached != null && gameTime - cached.gameTime < CAMPFIRE_CACHE_TICKS) {
            return cached.nearCampfire;
        }
        boolean nearCampfire = EnergySynergies.isNearLitCampfire(player);
        CAMPFIRE_CACHE.put(uuid, new CampfireState(gameTime, nearCampfire));
        return nearCampfire;
    }

    private static void applyFatigue(ServerPlayer player) {
        if (MixEnergyEffects.isFatigued(player)) {
            return;
        }

        player.addEffect(MixEnergyEffects.fatigue(FATIGUE_DURATION_TICKS));
        FATIGUE_APPLIED_TICK.put(player.getUUID(), player.level().getGameTime());
    }

    private static void forceStopFastMovement(ServerPlayer player) {
        CLIENT_FAST_SWIMMING.remove(player.getUUID());
        CLIENT_SPRINTING.remove(player.getUUID());
        player.setSprinting(false);
        player.setSwimming(false);
        NetworkHandler.sendToPlayer(
                player,
                new EnergyActionPacket(EnergyActionPacket.ActionType.STOP_SWIMMING)
        );
    }

    private static void notifyActionRejected(ServerPlayer player) {
        NetworkHandler.sendToPlayer(
                player,
                new EnergyActionPacket(EnergyActionPacket.ActionType.ACTION_REJECTED)
        );
    }

    public static void setClientFastSwimming(ServerPlayer player, boolean fastSwimming) {
        UUID uuid = player.getUUID();
        long gameTime = player.level().getGameTime();
        if (player.isInWater()) {
            LAST_IN_WATER_TICK.put(uuid, gameTime);
        }

        if (!fastSwimming
                || !usesEnergy(player)
                || isExcludedFromMovementCost(player)
                || !isRecentlyInWater(uuid, player.isInWater(), gameTime)
                || MixEnergyEffects.isFatigued(player)
                || !hasEnoughEnergyForFastMovement(player)) {
            CLIENT_FAST_SWIMMING.remove(uuid);
            return;
        }
        CLIENT_FAST_SWIMMING.put(uuid, gameTime + CLIENT_FAST_SWIMMING_TIMEOUT_TICKS);
    }

    public static void setClientSprinting(ServerPlayer player, boolean sprinting) {
        UUID uuid = player.getUUID();
        if (!sprinting
                || !usesEnergy(player)
                || isExcludedFromMovementCost(player)
                || player.isInWater()
                || MixEnergyEffects.isFatigued(player)
                || !hasEnoughEnergyForFastMovement(player)) {
            CLIENT_SPRINTING.remove(uuid);
            return;
        }
        CLIENT_SPRINTING.put(uuid, player.level().getGameTime() + CLIENT_SPRINT_TIMEOUT_TICKS);
    }

    private static boolean hasEnoughEnergyForFastMovement(ServerPlayer player) {
        PlayerEnergyData data = PlayerEnergyProvider.get(player);
        return data != null && data.getEnergy() >= SPRINT_ENERGY_THRESHOLD;
    }

    public static void consumeEnergy(ServerPlayer player, float amount) {
        consumeEnergy(player, amount, false);
    }

    private static void consumeEnergy(
            ServerPlayer player,
            float amount,
            boolean instantVisual
    ) {
        if (amount <= 0.0f || !usesEnergy(player)) {
            return;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return;
        }

        energyData.setEnergy(energyData.getEnergy() - amount);
        energyData.setLastActionTick(player.level().getGameTime());

        if (energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD) {
            applyFatigue(player);
            forceStopFastMovement(player);
        }

        syncEnergyToClient(player, energyData, true, instantVisual);
    }

    public static boolean consumeCombatRollEnergy(ServerPlayer player) {
        if (!usesEnergy(player)) {
            return true;
        }

        if (MixEnergyEffects.isFatigued(player)) {
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(0.0, Math.min(0.0, movement.y), 0.0);
            //? if <26.3 {
            player.hurtMarked = true;
            //?} else {
            /*player.syncVelocity = true;
            *///?}
            forceStopFastMovement(player);
            notifyActionRejected(player);
            return false;
        }

        if (!MixEnergyConfig.ENERGY_COST_FOR_COMBAT_ROLL.get()) {
            return true;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return true;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.COMBAT_ROLL,
                MixEnergyConfig.COMBAT_ROLL_ENERGY_COST.get().floatValue()
        );
        if (cost <= 0.0f) {
            return true;
        }

        boolean insufficient = energyData.getEnergy() < cost;
        consumeEnergy(player, cost, true);
        if (insufficient) {
            applyFatigue(player);
            forceStopFastMovement(player);
            notifyActionRejected(player);
        }
        return true;
    }

    public static void beginBetterCombatAttack(ServerPlayer player) {
        //? if forge && >=26 {
        /*if (!ModList.isLoaded("bettercombat")) {
        *///?} else {
        if (!ModList.get().isLoaded("bettercombat")) {
        //?}
            return;
        }

        long gameTime = player.level().getGameTime();
        BetterCombatAttackState previous = BETTER_COMBAT_ATTACKS.get(player.getUUID());
        if (previous != null && previous.gameTime() == gameTime) {
            return;
        }

        boolean allowed = true;
        if (MixEnergyConfig.ENERGY_COST_FOR_BETTER_COMBAT.get()) {
            float cost = EnergySynergies.getEffectiveCost(
                    player,
                    EnergySynergies.ActionCategory.ATTACK,
                    MixEnergyConfig.BETTER_COMBAT_ATTACK_ENERGY_COST.get().floatValue()
            );
            allowed = tryConsumeEnergy(player, cost, true);
            if (!allowed) {
                notifyActionRejected(player);
            }
        }
        BETTER_COMBAT_ATTACKS.put(
                player.getUUID(),
                new BetterCombatAttackState(gameTime, allowed)
        );
    }

    public static boolean beginEpicFightAttack(ServerPlayer player) {
        if (!usesEnergy(player) || !MixEnergyConfig.ENERGY_COST_FOR_EPIC_FIGHT.get()) {
            return true;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.ATTACK,
                MixEnergyConfig.EPIC_FIGHT_ATTACK_ENERGY_COST.get().floatValue()
        );
        boolean allowed = tryConsumeEnergy(player, cost, true);
        if (!allowed) {
            notifyActionRejected(player);
            return false;
        }

        EPIC_FIGHT_ATTACKS.put(player.getUUID(), player.level().getGameTime());
        return true;
    }

    public static void consumeEpicFightSkillEnergy(ServerPlayer player, float epicFightStamina) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_EPIC_FIGHT.get()
                || !usesEnergy(player)
                || epicFightStamina <= 0.0f) {
            return;
        }

        float baseCost = epicFightStamina
                * MixEnergyConfig.EPIC_FIGHT_SKILL_ENERGY_MULTIPLIER.get().floatValue();
        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.EPIC_FIGHT_SKILL,
                baseCost
        );
        if (cost <= 0.0f) {
            return;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return;
        }

        boolean insufficient = energyData.getEnergy() < cost;
        consumeEnergy(player, cost, true);
        if (insufficient) {
            applyFatigue(player);
            forceStopFastMovement(player);
            notifyActionRejected(player);
        }
    }

    public static void rejectEpicFightAction(ServerPlayer player) {
        notifyActionRejected(player);
    }

    public static void regenerateEnergy(ServerPlayer player, float amount) {
        if (amount <= 0.0f) {
            return;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return;
        }

        float previousEnergy = energyData.getEnergy();
        energyData.setEnergy(energyData.getEnergy() + amount);
        if (energyData.getEnergy() != previousEnergy) {
            syncEnergyToClient(player, energyData);
        }
    }

    private static boolean tryConsumeEnergy(
            ServerPlayer player,
            float amount,
            boolean instantVisual
    ) {
        if (amount <= 0.0f || !usesEnergy(player)) {
            return true;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return true;
        }

        if (energyData.getEnergy() < amount) {
            energyData.setLastActionTick(player.level().getGameTime());
            if (energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD) {
                applyFatigue(player);
                forceStopFastMovement(player);
            }
            syncEnergyToClient(player, energyData, true, instantVisual);
            return false;
        }

        consumeEnergy(player, amount, instantVisual);
        return true;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_BREAKING_BLOCKS.get()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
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
        if (hardness <= 0.0f) {
            return;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.BLOCK_BREAK,
                MixEnergyConfig.BLOCK_BREAK_ENERGY_COST.get().floatValue()
        );
        if (cost <= 0.0f) {
            return;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData != null && energyData.getEnergy() < cost) {
            event.setNewSpeed(0.0f);
            long gameTime = player.level().getGameTime();
            Long lastReject = LAST_BREAK_REJECT_TICK.get(player.getUUID());
            if (lastReject == null || gameTime - lastReject >= BREAK_REJECT_THROTTLE_TICKS) {
                LAST_BREAK_REJECT_TICK.put(player.getUUID(), gameTime);
                notifyActionRejected(player);
            }
        }
    }

    //? if forge && >=1.21.6 {
    /*@SubscribeEvent
    public static boolean onBlockBreak(BlockEvent.BreakEvent event) {
        return shouldCancelBlockBreak(event);
    }
    *///?} elif !forge && >=26.1.2 {
    /*@SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        if (shouldCancelBlockBreak(event)) {
            event.setCanceled(true);
        }
    }
    *///?} else {
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (shouldCancelBlockBreak(event)) {
            event.setCanceled(true);
        }
    }
    //?}

    //? if !forge && >=26.1.2 {
    /*private static boolean shouldCancelBlockBreak(BreakBlockEvent event) {
    *///?} else {
    private static boolean shouldCancelBlockBreak(BlockEvent.BreakEvent event) {
    //?}
        if (!MixEnergyConfig.ENERGY_COST_FOR_BREAKING_BLOCKS.get()) {
            return false;
        }

        Player player = event.getPlayer();
        if (!(player instanceof ServerPlayer serverPlayer) || !usesEnergy(serverPlayer)) {
            return false;
        }

        float hardness = event.getState().getDestroySpeed(event.getLevel(), event.getPos());
        if (hardness <= 0.0f) {
            return false;
        }

        float cost = EnergySynergies.getEffectiveCost(
                serverPlayer,
                EnergySynergies.ActionCategory.BLOCK_BREAK,
                MixEnergyConfig.BLOCK_BREAK_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(serverPlayer, cost, false)) {
            notifyActionRejected(serverPlayer);
            return true;
        }
        return false;
    }

    //? if forge && >=1.21.6 {
    /*@SubscribeEvent
    public static boolean onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        return shouldCancelBlockPlace(event);
    }
    *///?} else {
    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (shouldCancelBlockPlace(event)) {
            event.setCanceled(true);
        }
    }
    //?}

    private static boolean shouldCancelBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_PLACING_BLOCKS.get()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
            return false;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.BLOCK_PLACE,
                MixEnergyConfig.BLOCK_PLACE_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, false)) {
            player.containerMenu.broadcastChanges();
            notifyActionRejected(player);
            return true;
        }
        return false;
    }

    // LivingAttackEvent was split up in 1.21; LivingIncomingDamageEvent is the cancellable
    // pre-damage phase that matches the old behaviour.
    //? if forge {
    //? if <1.21.6 {
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (shouldCancelLivingAttack(event)) {
            event.setCanceled(true);
        }
    }
    //?} else {
    /*@SubscribeEvent
    public static boolean onLivingAttack(LivingAttackEvent event) {
        return shouldCancelLivingAttack(event);
    }
    *///?}

    private static boolean shouldCancelLivingAttack(LivingAttackEvent event) {
    //?} else {
    /*@SubscribeEvent
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (shouldCancelLivingAttack(event)) {
            event.setCanceled(true);
        }
    }

    private static boolean shouldCancelLivingAttack(LivingIncomingDamageEvent event) {
    *///?}
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || event.getSource().getDirectEntity() != player
                || !usesEnergy(player)) {
            return false;
        }

        //? if forge && >=26 {
        /*if (ModList.isLoaded("bettercombat")) {
        *///?} else {
        if (ModList.get().isLoaded("bettercombat")) {
        //?}
            BetterCombatAttackState attackState = BETTER_COMBAT_ATTACKS.get(player.getUUID());
            if (attackState != null) {
                long age = player.level().getGameTime() - attackState.gameTime();
                if (age >= 0L && age <= BETTER_COMBAT_ATTACK_TIMEOUT_TICKS) {
                    if (!attackState.allowed()) {
                        notifyActionRejected(player);
                        return true;
                    }
                    return false;
                }
                BETTER_COMBAT_ATTACKS.remove(player.getUUID(), attackState);
            }
        }

        //? if forge && >=26 {
        /*if (ModList.isLoaded("epicfight")) {
        *///?} else {
        if (ModList.get().isLoaded("epicfight")) {
        //?}
            Long epicFightAttackTick = EPIC_FIGHT_ATTACKS.get(player.getUUID());
            if (epicFightAttackTick != null) {
                long age = player.level().getGameTime() - epicFightAttackTick;
                if (age >= 0L && age <= EPIC_FIGHT_ATTACK_TIMEOUT_TICKS) {
                    return false;
                }
                EPIC_FIGHT_ATTACKS.remove(player.getUUID(), epicFightAttackTick);
            }
        }

        if (!MixEnergyConfig.ENERGY_COST_FOR_ATTACKS.get()) {
            return false;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.ATTACK,
                MixEnergyConfig.ATTACK_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, false)) {
            notifyActionRejected(player);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_JUMPING.get()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
            return;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.JUMP,
                MixEnergyConfig.JUMP_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, false)) {
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(movement.x, Math.min(0.0, movement.y), movement.z);
            //? if <26.3 {
            player.hurtMarked = true;
            //?} else {
            /*player.syncVelocity = true;
            *///?}
            notifyActionRejected(player);
        }
    }

    //? if forge {
    //? if <1.21.6 {
    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (shouldCancelShieldBlock(event)) {
            event.setCanceled(true);
        }
    }
    //?} else {
    /*@SubscribeEvent
    public static boolean onShieldBlock(ShieldBlockEvent event) {
        return shouldCancelShieldBlock(event);
    }
    *///?}

    private static boolean shouldCancelShieldBlock(ShieldBlockEvent event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_SHIELD_BLOCKING.get()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
            return false;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.SHIELD_BLOCK,
                MixEnergyConfig.SHIELD_BLOCK_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, true)) {
            breakShieldGuard(player);
            notifyActionRejected(player);
            return true;
        }
        return false;
    }
    //?} else {
    /*@SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_SHIELD_BLOCKING.get()
                || !event.getBlocked()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
            return;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.SHIELD_BLOCK,
                MixEnergyConfig.SHIELD_BLOCK_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, true)) {
            event.setBlocked(false);
            breakShieldGuard(player);
            notifyActionRejected(player);
        }
    }
    *///?}

    private static void breakShieldGuard(ServerPlayer player) {
        ItemStack shield = player.getUseItem();
        player.stopUsingItem();
        //? if <1.21.2 {
        player.getCooldowns().addCooldown(
                shield.isEmpty() ? Items.SHIELD : shield.getItem(),
                SHIELD_BREAK_COOLDOWN_TICKS
        );
        //?} else {
        /*player.getCooldowns().addCooldown(
                shield.isEmpty() ? new ItemStack(Items.SHIELD) : shield,
                SHIELD_BREAK_COOLDOWN_TICKS
        );
        *///?}
        player.level().broadcastEntityEvent(player, (byte) 30);
    }

    //? if forge && >=1.21.6 {
    /*@SubscribeEvent
    public static boolean onArrowLoose(ArrowLooseEvent event) {
        return shouldCancelArrowLoose(event);
    }
    *///?} else {
    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (shouldCancelArrowLoose(event)) {
            event.setCanceled(true);
        }
    }
    //?}

    private static boolean shouldCancelArrowLoose(ArrowLooseEvent event) {
        if (!MixEnergyConfig.ENERGY_COST_FOR_BOW_SHOOTING.get()
                || event.getCharge() < 3
                || !(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)) {
            return false;
        }

        float cost = EnergySynergies.getEffectiveCost(
                player,
                EnergySynergies.ActionCategory.BOW_SHOT,
                MixEnergyConfig.BOW_SHOT_ENERGY_COST.get().floatValue()
        );
        if (!tryConsumeEnergy(player, cost, true)) {
            notifyActionRejected(player);
            return true;
        }
        return false;
    }

    /**
     * Restores energy once a consumable has been finished. Food scales by nutrition and
     * saturation when enabled; honey bottles also cure Fatigue.
     */
    @SubscribeEvent
    public static void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)
                || !isEatenOrDrunk(event.getItem())) {
            return;
        }

        float restored = EnergySynergies.getConsumableRestoreAmount(player, event.getItem());
        boolean honeyBottle = EnergySynergies.isHoneyBottle(event.getItem());
        if (restored <= 0.0f && !honeyBottle) {
            return;
        }

        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return;
        }

        boolean changed = false;
        if (restored > 0.0f) {
            float previous = energyData.getEnergy();
            energyData.setEnergy(previous + restored);
            changed = energyData.getEnergy() != previous;
        }

        if (MixEnergyEffects.isFatigued(player)) {
            float threshold = MixEnergyConfig.FATIGUE_RECOVERY_THRESHOLD.get().floatValue();
            boolean recovered = threshold > 0.0f
                    && energyData.getEnergy() >= energyData.getMaxEnergy() * threshold;
            if ((honeyBottle && MixEnergyConfig.SCALE_FOOD_RESTORE.get()) || recovered) {
                MixEnergyEffects.clearFatigue(player);
                FATIGUE_APPLIED_TICK.remove(player.getUUID());
                changed = true;
            }
        }

        if (changed) {
            syncEnergyToClient(player, energyData, true, true);
        }
    }

    /**
     * Whether finishing this item counts as eating or drinking, which is what decides
     * whether it restores energy. Matched against the animation the item is used with
     * rather than its food data, so anything a mod adds that the player visibly eats or
     * drinks counts too. The enum holding it was renamed from {@code UseAnim} to
     * {@code ItemUseAnimation} in 1.21.2 while its constants stayed the same, so the
     * comparison is by name and this stays a single call site across every version.
     */
    private static boolean isEatenOrDrunk(ItemStack stack) {
        String animation = stack.getUseAnimation().name();
        return "EAT".equals(animation) || "DRINK".equals(animation);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()
                || event.getEntity() instanceof Player
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !usesEnergy(player)
                || !playerNeedsEnergy(player)) {
            return;
        }

        int orbCount = 2;
        if (event.getEntity().getBbHeight() > 1.0f || event.getEntity().getBbWidth() > 1.0f) {
            orbCount = 3;
        }
        if (event.getEntity().getBbHeight() > 2.0f || event.getEntity().getBbWidth() > 2.0f) {
            orbCount = 5;
        }

        EnergyOrbEntity orb = new EnergyOrbEntity(
                event.getEntity().level(),
                event.getEntity().getX(),
                event.getEntity().getY() + 0.5,
                event.getEntity().getZ(),
                orbCount * EnergyOrbEntity.BASE_ENERGY_AMOUNT
        );
        orb.setDeltaMovement(
                event.getEntity().getRandom().nextDouble() * 0.2 - 0.1,
                event.getEntity().getRandom().nextDouble() * 0.2 + 0.2,
                event.getEntity().getRandom().nextDouble() * 0.2 - 0.1
        );
        event.getEntity().level().addFreshEntity(orb);
    }

    private static boolean playerNeedsEnergy(ServerPlayer player) {
        PlayerEnergyData data = PlayerEnergyProvider.get(player);
        return data != null && data.getEnergy() < data.getMaxEnergy();
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        //? if forge {
        original.reviveCaps();
        //?}
        try {
            MixEnergyAttributes.copyBaseAttributes(original, event.getEntity());

            PlayerEnergyData oldData = PlayerEnergyProvider.get(original);
            PlayerEnergyData newData = PlayerEnergyProvider.get(event.getEntity());

            if (oldData == null || newData == null) {
                return;
            }

            newData.copyFrom(oldData);
            long gameTime = event.getEntity().level().getGameTime();
            if (event.isWasDeath()) {
                float max = MixEnergyAttributes.getMaxEnergy(event.getEntity(), newData.getMaxEnergy());
                newData.setMaxEnergy(max);
                newData.setEnergy(max);
                newData.setLastActionTick(gameTime);
                newData.setLastRegenTick(gameTime);
            }
            clearTransientState(event.getEntity().getUUID());
        } finally {
            //? if forge {
            original.invalidateCaps();
            //?}
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        clearTransientState(event.getEntity().getUUID());
        syncPlayer(event.getEntity());
    }

    private static void syncPlayer(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerEnergyData data = PlayerEnergyProvider.get(serverPlayer);
            if (data != null) {
                reconcilePlayerEnergy(serverPlayer, data, serverPlayer.level().getGameTime());
                syncEnergyToClient(serverPlayer, data);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        clearTransientState(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        clearAllTransientState();
    }

    private static void clearMovementAndCombatState(UUID uuid) {
        CLIENT_FAST_SWIMMING.remove(uuid);
        CLIENT_SPRINTING.remove(uuid);
        BETTER_COMBAT_ATTACKS.remove(uuid);
        EPIC_FIGHT_ATTACKS.remove(uuid);
        LAST_IN_WATER_TICK.remove(uuid);
        FATIGUE_APPLIED_TICK.remove(uuid);
        LAST_BREAK_REJECT_TICK.remove(uuid);
    }

    private static void clearTransientState(UUID uuid) {
        SYNC_STATES.remove(uuid);
        clearMovementAndCombatState(uuid);
        LAST_PLAYER_POS.remove(uuid);
        CAMPFIRE_CACHE.remove(uuid);
    }

    private static void clearAllTransientState() {
        SYNC_STATES.clear();
        BETTER_COMBAT_ATTACKS.clear();
        EPIC_FIGHT_ATTACKS.clear();
        CLIENT_FAST_SWIMMING.clear();
        CLIENT_SPRINTING.clear();
        LAST_IN_WATER_TICK.clear();
        FATIGUE_APPLIED_TICK.clear();
        LAST_PLAYER_POS.clear();
        CAMPFIRE_CACHE.clear();
        LAST_BREAK_REJECT_TICK.clear();
    }

    public static void syncEnergyToClient(ServerPlayer player, PlayerEnergyData energyData) {
        syncEnergyToClient(player, energyData, true);
    }

    private static void syncEnergyToClient(
            ServerPlayer player,
            PlayerEnergyData energyData,
            boolean force
    ) {
        syncEnergyToClient(player, energyData, force, false);
    }

    private static void syncEnergyToClient(
            ServerPlayer player,
            PlayerEnergyData energyData,
            boolean force,
            boolean instantVisual
    ) {
        long gameTime = player.level().getGameTime();
        float trend = getVisualEnergyTrend(player, energyData, gameTime);
        float sprintCost = MixEnergyConfig.ENERGY_COST_FOR_SPRINTING.get()
                ? EnergySynergies.getEffectiveCost(
                        player,
                        EnergySynergies.ActionCategory.SPRINTING,
                        MixEnergyConfig.SPRINT_ENERGY_COST.get().floatValue()
                )
                : 0.0f;
        float swimCost = MixEnergyConfig.ENERGY_COST_FOR_SWIMMING.get()
                ? EnergySynergies.getEffectiveCost(
                        player,
                        EnergySynergies.ActionCategory.SWIMMING,
                        MixEnergyConfig.FAST_SWIMMING_ENERGY_COST.get().floatValue()
                )
                : 0.0f;
        float jumpCost = MixEnergyConfig.ENERGY_COST_FOR_JUMPING.get()
                ? EnergySynergies.getEffectiveCost(
                        player,
                        EnergySynergies.ActionCategory.JUMP,
                        MixEnergyConfig.JUMP_ENERGY_COST.get().floatValue()
                )
                : 0.0f;
        float breakCost = MixEnergyConfig.ENERGY_COST_FOR_BREAKING_BLOCKS.get()
                ? EnergySynergies.getEffectiveCost(
                        player,
                        EnergySynergies.ActionCategory.BLOCK_BREAK,
                        MixEnergyConfig.BLOCK_BREAK_ENERGY_COST.get().floatValue()
                )
                : 0.0f;

        SyncState previous = SYNC_STATES.get(player.getUUID());
        boolean maxChanged = previous == null || previous.maxEnergy != energyData.getMaxEnergy();
        boolean energyChanged = previous == null || previous.energy != energyData.getEnergy();
        boolean trendChanged = previous == null
                || Math.abs(previous.trend - trend) > TREND_EPSILON;
        boolean costsChanged = previous == null
                || Math.abs(previous.sprintCost - sprintCost) > COST_EPSILON
                || Math.abs(previous.swimCost - swimCost) > COST_EPSILON
                || Math.abs(previous.jumpCost - jumpCost) > COST_EPSILON
                || Math.abs(previous.breakCost - breakCost) > COST_EPSILON;
        boolean intervalElapsed = previous == null
                || gameTime - previous.gameTime >= CLIENT_SYNC_INTERVAL_TICKS;

        if (!force
                && !maxChanged
                && !trendChanged
                && !costsChanged
                && (!energyChanged || !intervalElapsed)) {
            return;
        }

        NetworkHandler.sendToPlayer(
                player,
                new EnergyUpdatePacket(
                        energyData.getEnergy(),
                        energyData.getMaxEnergy(),
                        trend,
                        sprintCost,
                        swimCost,
                        jumpCost,
                        breakCost,
                        instantVisual
                )
        );
        SYNC_STATES.put(
                player.getUUID(),
                new SyncState(
                        gameTime,
                        energyData.getEnergy(),
                        energyData.getMaxEnergy(),
                        trend,
                        sprintCost,
                        swimCost,
                        jumpCost,
                        breakCost
                )
        );
    }

    private static boolean usesEnergy(Player player) {
        return !player.isCreative() && !player.isSpectator();
    }

    private static float getVisualEnergyTrend(
            ServerPlayer player,
            PlayerEnergyData energyData,
            long gameTime
    ) {
        boolean movementBlocked = energyData.getEnergy() < SPRINT_ENERGY_THRESHOLD
                || MixEnergyEffects.isFatigued(player);
        if (!movementBlocked) {
            float movementCost = getMovementCost(player, gameTime);
            if (movementCost > 0.0f) {
                return -movementCost;
            }
        }
        return getRegenerationPulseAmount(player, gameTime, energyData)
                / REGEN_INTERVAL_TICKS;
    }

    private record SyncState(
            long gameTime,
            float energy,
            float maxEnergy,
            float trend,
            float sprintCost,
            float swimCost,
            float jumpCost,
            float breakCost
    ) {
    }

    private record BetterCombatAttackState(long gameTime, boolean allowed) {
    }

    private record PlayerPos(double x, double z, boolean standingStill) {
    }

    private record CampfireState(long gameTime, boolean nearCampfire) {
    }
}
