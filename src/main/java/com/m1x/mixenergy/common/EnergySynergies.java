package com.m1x.mixenergy.common;

import static com.m1x.mixenergy.common.CompatibilityMath.clamp;

import com.m1x.mixenergy.common.config.MixEnergyConfig;
import com.m1x.mixenergy.registry.MixEnergyAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.20.5 {
/*import net.minecraft.core.component.DataComponents;
*///?}
//? if >=1.21 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
*///?}

/**
 * Computes effective energy costs, regeneration modifiers, consumable restoration, and
 * campfire checks using vanilla attributes, enchantments, and mob effects.
 */
public final class EnergySynergies {
    public enum ActionCategory {
        SPRINTING,
        SWIMMING,
        BLOCK_BREAK,
        BLOCK_PLACE,
        ATTACK,
        JUMP,
        SHIELD_BLOCK,
        BOW_SHOT,
        COMBAT_ROLL,
        EPIC_FIGHT_SKILL
    }

    private EnergySynergies() {
    }

    public static float getEffectiveCost(
            Player player,
            ActionCategory category,
            float baseCost
    ) {
        if (baseCost <= 0.0f) {
            return 0.0f;
        }

        float cost = baseCost * MixEnergyAttributes.getCostMultiplier(player);
        if (MixEnergyConfig.VANILLA_SYNERGIES.get()) {
            cost = applyVanillaCostSynergies(player, category, cost);
        }
        return cost <= 0.0001f ? 0.0f : cost;
    }

    private static float applyVanillaCostSynergies(
            Player player,
            ActionCategory category,
            float cost
    ) {
        switch (category) {
            case SWIMMING -> {
                if (player.hasEffect(MobEffects.CONDUIT_POWER)) {
                    return 0.0f;
                }
                if (player.hasEffect(MobEffects.DOLPHINS_GRACE)) {
                    cost *= 0.5f;
                }
                int depthStrider = getDepthStriderLevel(player);
                if (depthStrider > 0) {
                    cost *= Math.max(0.25f, 1.0f - 0.15f * depthStrider);
                }
            }
            case SPRINTING -> {
                MobEffectInstance speed = getSpeedEffect(player);
                if (speed != null) {
                    cost *= Math.max(0.4f, 1.0f - 0.15f * (speed.getAmplifier() + 1));
                }
            }
            case BLOCK_BREAK -> {
                MobEffectInstance haste = getHasteEffect(player);
                if (haste != null) {
                    cost *= Math.max(0.3f, 1.0f - 0.20f * (haste.getAmplifier() + 1));
                }
                int efficiency = getEfficiencyLevel(player);
                if (efficiency > 0) {
                    cost *= Math.max(0.5f, 1.0f - 0.06f * efficiency);
                }
            }
            case JUMP -> {
                int featherFalling = getFeatherFallingLevel(player);
                if (featherFalling > 0) {
                    cost *= Math.max(0.5f, 1.0f - 0.10f * featherFalling);
                }
            }
            default -> {
            }
        }
        return cost;
    }

    public static float getRegenEffectMultiplier(Player player) {
        float multiplier = MixEnergyAttributes.getRegenMultiplier(player);
        if (MixEnergyConfig.VANILLA_SYNERGIES.get()) {
            MobEffectInstance regeneration = player.getEffect(MobEffects.REGENERATION);
            if (regeneration != null) {
                multiplier *= 1.0f + 0.25f * (regeneration.getAmplifier() + 1);
            }
            if (player.hasEffect(MobEffects.SATURATION)) {
                multiplier *= 1.20f;
            }
        }
        return Math.max(0.0f, multiplier);
    }

    public static float getConsumableRestoreAmount(Player player, ItemStack stack) {
        float base = MixEnergyConfig.CONSUMABLE_ENERGY_RESTORE.get().floatValue();
        if (base <= 0.0f) {
            return 0.0f;
        }
        if (!MixEnergyConfig.SCALE_FOOD_RESTORE.get()) {
            return base;
        }

        //? if <1.20.5 {
        FoodProperties food = stack.getFoodProperties(player);
        if (food == null) {
            return base;
        }
        int nutrition = food.getNutrition();
        float saturation = nutrition * food.getSaturationModifier() * 2.0f;
        //?} else {
        /*FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) {
            return base;
        }
        int nutrition = food.nutrition();
        float saturation = food.saturation();
        *///?}

        float foodScore = nutrition + saturation * 0.5f;
        float scale = clamp(foodScore / 8.0f, 0.35f, 2.5f);
        float restored = base * scale;
        if (isHoneyBottle(stack)) {
            return Math.max(base, restored);
        }
        return restored;
    }

    public static boolean isHoneyBottle(ItemStack stack) {
        return stack.is(Items.HONEY_BOTTLE);
    }

    public static boolean isNearLitCampfire(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-5, -3, -5),
                center.offset(5, 3, 5)
        )) {
            BlockState state = player.level().getBlockState(pos);
            if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
                return true;
            }
        }
        return false;
    }

    private static MobEffectInstance getSpeedEffect(Player player) {
        //? if <1.21.5 {
        return player.getEffect(MobEffects.MOVEMENT_SPEED);
        //?} else {
        /*return player.getEffect(MobEffects.SPEED);
        *///?}
    }

    private static MobEffectInstance getHasteEffect(Player player) {
        //? if <1.21.5 {
        return player.getEffect(MobEffects.DIG_SPEED);
        //?} else {
        /*return player.getEffect(MobEffects.HASTE);
        *///?}
    }

    private static int getDepthStriderLevel(Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (boots.isEmpty()) {
            return 0;
        }
        //? if <1.21 {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.DEPTH_STRIDER, boots);
        //?} else {
        /*return getEnchantmentLevel(player, boots, Enchantments.DEPTH_STRIDER);
        *///?}
    }

    private static int getEfficiencyLevel(Player player) {
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) {
            return 0;
        }
        //? if <1.20.5 {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, tool);
        //?} elif <1.21 {
        /*return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.EFFICIENCY, tool);
        *///?} else {
        /*return getEnchantmentLevel(player, tool, Enchantments.EFFICIENCY);
        *///?}
    }

    private static int getFeatherFallingLevel(Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (boots.isEmpty()) {
            return 0;
        }
        //? if <1.20.5 {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FALL_PROTECTION, boots);
        //?} elif <1.21 {
        /*return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FEATHER_FALLING, boots);
        *///?} else {
        /*return getEnchantmentLevel(player, boots, Enchantments.FEATHER_FALLING);
        *///?}
    }

    //? if >=1.21 {
    /*private static int getEnchantmentLevel(
            Player player,
            ItemStack stack,
            ResourceKey<Enchantment> key
    ) {
        return player.level().registryAccess()
                .lookup(Registries.ENCHANTMENT)
                .flatMap(registry -> registry.get(key))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }
    *///?}
}
