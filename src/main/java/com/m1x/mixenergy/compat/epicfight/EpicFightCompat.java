package com.m1x.mixenergy.compat.epicfight;

// Compiled only for targets whose gradle.properties declares deps_epicfight.
//? if epicfight {
import com.m1x.mixenergy.common.PlayerEnergyManager;
import com.m1x.mixenergy.registry.MixEnergyEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
//? if forge {
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.entity.eventlistener.BasicAttackEvent;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;
import yesman.epicfight.world.entity.eventlistener.SkillCastEvent;
import yesman.epicfight.world.entity.eventlistener.SkillConsumeEvent;

import java.util.UUID;
//?} else {
/*import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.player.ComboAttackEvent;
import yesman.epicfight.api.event.types.player.SkillCastEvent;
import yesman.epicfight.api.event.types.player.SkillConsumeEvent;
*///?}

/**
 * Optional Epic Fight integration. Keeps zero client class references so dedicated
 * servers never load client overlays; client setup registers the feedback callback.
 */
public final class EpicFightCompat {
    public static final String MOD_ID = "epicfight";

    //? if forge {
    private static final UUID LISTENER_UUID =
            UUID.fromString("4c7a0b74-3a95-4c8d-9380-49f1c33a2c11");
    //?}

    private static boolean registered;
    private static Runnable clientRejectFeedback = () -> {};

    private EpicFightCompat() {
    }

    public static void setClientRejectFeedback(Runnable callback) {
        clientRejectFeedback = callback != null ? callback : () -> {};
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        //? if forge {
        MinecraftForge.EVENT_BUS.addListener(EpicFightCompat::onEntityJoinLevel);
        //?} else {
        /*EpicFightEventHooks.Player.CAST_SKILL.registerEvent(EpicFightCompat::onSkillCast);
        EpicFightEventHooks.Player.COMBO_ATTACK.registerEvent(EpicFightCompat::onComboAttack);
        EpicFightEventHooks.Player.CONSUME_SKILL.registerEvent(EpicFightCompat::onSkillConsume);
        *///?}
    }

    //? if forge {
    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        PlayerPatch<?> patch = EpicFightCapabilities.getPlayerPatch(player);
        if (patch == null) {
            return;
        }

        PlayerEventListener listener = patch.getEventListener();
        listener.removeListener(PlayerEventListener.EventType.SKILL_CAST_EVENT, LISTENER_UUID);
        listener.addEventListener(
                PlayerEventListener.EventType.SKILL_CAST_EVENT,
                LISTENER_UUID,
                EpicFightCompat::onSkillCast
        );

        if (patch instanceof ServerPlayerPatch) {
            listener.removeListener(PlayerEventListener.EventType.BASIC_ATTACK_EVENT, LISTENER_UUID);
            listener.addEventListener(
                    PlayerEventListener.EventType.BASIC_ATTACK_EVENT,
                    LISTENER_UUID,
                    EpicFightCompat::onBasicAttack
            );

            listener.removeListener(PlayerEventListener.EventType.SKILL_CONSUME_EVENT, LISTENER_UUID);
            listener.addEventListener(
                    PlayerEventListener.EventType.SKILL_CONSUME_EVENT,
                    LISTENER_UUID,
                    EpicFightCompat::onSkillConsume
            );
        }
    }

    private static void onSkillCast(SkillCastEvent event) {
        Player player = event.getPlayerPatch().getOriginal();
        if (player == null || player.isCreative() || player.isSpectator()
                || !MixEnergyEffects.isFatigued(player)) {
            return;
        }

        Skill skill = event.getSkillContainer() != null ? event.getSkillContainer().getSkill() : null;
        if (!isBlockedByFatigue(skill)) {
            return;
        }

        event.setSkillExecutable(false);
        event.setCanceled(true);
        if (player.level().isClientSide()) {
            clientRejectFeedback.run();
        } else if (player instanceof ServerPlayer serverPlayer) {
            PlayerEnergyManager.rejectEpicFightAction(serverPlayer);
        }
    }

    private static void onBasicAttack(BasicAttackEvent event) {
        ServerPlayer player = event.getPlayerPatch().getOriginal();
        if (player != null && !PlayerEnergyManager.beginEpicFightAttack(player)) {
            event.setCanceled(true);
        }
    }

    private static void onSkillConsume(SkillConsumeEvent event) {
        if (event.getResourceType() != Skill.Resource.STAMINA || event.getAmount() <= 0.0f) {
            return;
        }
        if (event.getPlayerPatch().getOriginal() instanceof ServerPlayer player) {
            PlayerEnergyManager.consumeEpicFightSkillEnergy(player, event.getAmount());
        }
    }
    //?} else {
    /*private static void onSkillCast(SkillCastEvent event) {
        Player player = event.getPlayerPatch().getOriginal();
        if (player == null || player.isCreative() || player.isSpectator()
                || !MixEnergyEffects.isFatigued(player)) {
            return;
        }

        Skill skill = event.getSkillContainer() != null ? event.getSkillContainer().getSkill() : null;
        if (!isBlockedByFatigue(skill)) {
            return;
        }

        event.setSkillExecutable(false);
        event.cancel();
        if (player.level().isClientSide()) {
            clientRejectFeedback.run();
        } else if (player instanceof ServerPlayer serverPlayer) {
            PlayerEnergyManager.rejectEpicFightAction(serverPlayer);
        }
    }

    private static void onComboAttack(ComboAttackEvent event) {
        ServerPlayer player = event.getPlayerPatch().getOriginal();
        if (player != null && !PlayerEnergyManager.beginEpicFightAttack(player)) {
            event.cancel();
        }
    }

    private static void onSkillConsume(SkillConsumeEvent event) {
        if (event.getResourceType() != Skill.Resource.STAMINA || event.getAmount() <= 0.0f) {
            return;
        }
        if (event.getEntityPatch().getOriginal() instanceof ServerPlayer player) {
            PlayerEnergyManager.consumeEpicFightSkillEnergy(player, event.getAmount());
        }
    }
    *///?}

    private static boolean isBlockedByFatigue(Skill skill) {
        return skill != null
                && (skill.getCategory() == SkillCategories.DODGE
                || skill.getCategory() == SkillCategories.MOVER
                || skill.getResourceType() == Skill.Resource.STAMINA);
    }
}
//?}
