package com.m1x.mixenergy.registry;

import static com.m1x.mixenergy.common.CompatibilityMath.clamp;

import com.m1x.mixenergy.MixEnergy;
//? if <26.2 {
import net.minecraft.world.entity.EntityType;
//?} else {
/*import net.minecraft.world.entity.EntityTypes;
*///?}
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
//? if forge {
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
//?} else {
/*import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
*///?}

/**
 * Custom syncable player attributes powering survival upgrades, potions, armor modifiers,
 * and {@code /attribute} commands across every supported version.
 */
public final class MixEnergyAttributes {
    public static final double DEFAULT_MAX_ENERGY = 45.0;
    public static final double MIN_MAX_ENERGY = 1.0;
    public static final double MAX_MAX_ENERGY = 1000.0;
    public static final double MIN_MULTIPLIER = 0.0;
    public static final double MAX_MULTIPLIER = 10.0;

    //? if forge {
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, MixEnergy.MOD_ID);

    public static final RegistryObject<Attribute> MAX_ENERGY = ATTRIBUTES.register(
            "max_energy",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.max_energy",
                    DEFAULT_MAX_ENERGY,
                    MIN_MAX_ENERGY,
                    MAX_MAX_ENERGY
            ).setSyncable(true)
    );

    public static final RegistryObject<Attribute> ENERGY_COST_MULTIPLIER = ATTRIBUTES.register(
            "energy_cost_multiplier",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.energy_cost_multiplier",
                    1.0,
                    MIN_MULTIPLIER,
                    MAX_MULTIPLIER
            ).setSyncable(true)
    );

    public static final RegistryObject<Attribute> ENERGY_REGEN_MULTIPLIER = ATTRIBUTES.register(
            "energy_regen_multiplier",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.energy_regen_multiplier",
                    1.0,
                    MIN_MULTIPLIER,
                    MAX_MULTIPLIER
            ).setSyncable(true)
    );
    //?} else {
    /*public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, MixEnergy.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> MAX_ENERGY = ATTRIBUTES.register(
            "max_energy",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.max_energy",
                    DEFAULT_MAX_ENERGY,
                    MIN_MAX_ENERGY,
                    MAX_MAX_ENERGY
            ).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> ENERGY_COST_MULTIPLIER = ATTRIBUTES.register(
            "energy_cost_multiplier",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.energy_cost_multiplier",
                    1.0,
                    MIN_MULTIPLIER,
                    MAX_MULTIPLIER
            ).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> ENERGY_REGEN_MULTIPLIER = ATTRIBUTES.register(
            "energy_regen_multiplier",
            () -> new RangedAttribute(
                    "attribute.name.mixenergy.energy_regen_multiplier",
                    1.0,
                    MIN_MULTIPLIER,
                    MAX_MULTIPLIER
            ).setSyncable(true)
    );
    *///?}

    private MixEnergyAttributes() {
    }

    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        //? if forge {
        //? if <1.20.5 {
        event.add(EntityType.PLAYER, MAX_ENERGY.get());
        event.add(EntityType.PLAYER, ENERGY_COST_MULTIPLIER.get());
        event.add(EntityType.PLAYER, ENERGY_REGEN_MULTIPLIER.get());
        //?} elif <26.2 {
        /*event.add(EntityType.PLAYER, MAX_ENERGY.getHolder().orElseThrow());
        event.add(EntityType.PLAYER, ENERGY_COST_MULTIPLIER.getHolder().orElseThrow());
        event.add(EntityType.PLAYER, ENERGY_REGEN_MULTIPLIER.getHolder().orElseThrow());
        *///?} else {
        /*event.add(EntityTypes.PLAYER, MAX_ENERGY.getHolder().orElseThrow());
        event.add(EntityTypes.PLAYER, ENERGY_COST_MULTIPLIER.getHolder().orElseThrow());
        event.add(EntityTypes.PLAYER, ENERGY_REGEN_MULTIPLIER.getHolder().orElseThrow());
        *///?}
        //?} else {
        /*//? if <26.2 {
        event.add(EntityType.PLAYER, MAX_ENERGY);
        event.add(EntityType.PLAYER, ENERGY_COST_MULTIPLIER);
        event.add(EntityType.PLAYER, ENERGY_REGEN_MULTIPLIER);
        //?} else {
        /^event.add(EntityTypes.PLAYER, MAX_ENERGY);
        event.add(EntityTypes.PLAYER, ENERGY_COST_MULTIPLIER);
        event.add(EntityTypes.PLAYER, ENERGY_REGEN_MULTIPLIER);
        ^///?}
        *///?}
    }

    public static float getMaxEnergy(Player player, float fallback) {
        AttributeInstance instance = getMaxEnergyInstance(player);
        if (instance == null) {
            return clamp(fallback, (float) MIN_MAX_ENERGY, (float) MAX_MAX_ENERGY);
        }
        return clamp((float) instance.getValue(), (float) MIN_MAX_ENERGY, (float) MAX_MAX_ENERGY);
    }

    public static float getCostMultiplier(Player player) {
        AttributeInstance instance = getCostMultiplierInstance(player);
        if (instance == null) {
            return 1.0f;
        }
        return clamp((float) instance.getValue(), (float) MIN_MULTIPLIER, (float) MAX_MULTIPLIER);
    }

    public static float getRegenMultiplier(Player player) {
        AttributeInstance instance = getRegenMultiplierInstance(player);
        if (instance == null) {
            return 1.0f;
        }
        return clamp((float) instance.getValue(), (float) MIN_MULTIPLIER, (float) MAX_MULTIPLIER);
    }

    public static void setBaseMaxEnergy(Player player, double value) {
        AttributeInstance instance = getMaxEnergyInstance(player);
        if (instance != null) {
            instance.setBaseValue(clamp(value, MIN_MAX_ENERGY, MAX_MAX_ENERGY));
        }
    }

    public static void copyBaseAttributes(Player source, Player target) {
        copyBaseValue(getMaxEnergyInstance(source), getMaxEnergyInstance(target));
        copyBaseValue(getCostMultiplierInstance(source), getCostMultiplierInstance(target));
        copyBaseValue(getRegenMultiplierInstance(source), getRegenMultiplierInstance(target));
    }

    private static void copyBaseValue(AttributeInstance source, AttributeInstance target) {
        if (source != null && target != null) {
            target.setBaseValue(source.getBaseValue());
        }
    }

    private static AttributeInstance getMaxEnergyInstance(Player player) {
        //? if forge {
        //? if <1.20.5 {
        return player.getAttribute(MAX_ENERGY.get());
        //?} else {
        /*return player.getAttribute(MAX_ENERGY.getHolder().orElseThrow());
        *///?}
        //?} else {
        /*return player.getAttribute(MAX_ENERGY);
        *///?}
    }

    private static AttributeInstance getCostMultiplierInstance(Player player) {
        //? if forge {
        //? if <1.20.5 {
        return player.getAttribute(ENERGY_COST_MULTIPLIER.get());
        //?} else {
        /*return player.getAttribute(ENERGY_COST_MULTIPLIER.getHolder().orElseThrow());
        *///?}
        //?} else {
        /*return player.getAttribute(ENERGY_COST_MULTIPLIER);
        *///?}
    }

    private static AttributeInstance getRegenMultiplierInstance(Player player) {
        //? if forge {
        //? if <1.20.5 {
        return player.getAttribute(ENERGY_REGEN_MULTIPLIER.get());
        //?} else {
        /*return player.getAttribute(ENERGY_REGEN_MULTIPLIER.getHolder().orElseThrow());
        *///?}
        //?} else {
        /*return player.getAttribute(ENERGY_REGEN_MULTIPLIER);
        *///?}
    }
}
