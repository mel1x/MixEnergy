package com.m1x.mixenergy;

import com.m1x.mixenergy.common.commands.EnergyCommands;
import com.m1x.mixenergy.common.config.MixEnergyConfig;
import com.m1x.mixenergy.network.NetworkHandler;
import com.m1x.mixenergy.registry.MixEnergyAttributes;
import com.m1x.mixenergy.registry.MixEnergyEffects;
import com.m1x.mixenergy.registry.MixEnergyEntities;
// ResourceLocation was renamed to Identifier in 1.21.11.
//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}
//? if combatroll {
import com.m1x.mixenergy.compat.combatroll.CombatRollCompat;
//?}
//? if epicfight {
import com.m1x.mixenergy.compat.epicfight.EpicFightCompat;
//?}
//? if forge {
//? if <1.21.6 {
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {
/*import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
*///?}
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?} else {
/*import com.m1x.mixenergy.common.PlayerEnergyProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
*///?}

@Mod(MixEnergy.MOD_ID)
public class MixEnergy {
    public static final String MOD_ID = "mixenergy";

    //? if forge {
    //? if <1.21 {
    public MixEnergy() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        MixEnergyConfig.register();
        MixEnergyAttributes.ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(MixEnergyAttributes::onEntityAttributeModification);
        MixEnergyEffects.MOB_EFFECTS.register(modEventBus);
        MixEnergyEntities.ENTITY_TYPES.register(modEventBus);
        NetworkHandler.register();

        MinecraftForge.EVENT_BUS.register(this);
        //? if combatroll {
        if (ModList.get().isLoaded(CombatRollCompat.MOD_ID)) {
            CombatRollCompat.register();
        }
        //?}
        //? if epicfight {
        if (ModList.get().isLoaded(EpicFightCompat.MOD_ID)) {
            EpicFightCompat.register();
        }
        //?}
    }
    //?} elif <1.21.6 {
    /*public MixEnergy(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        MixEnergyConfig.register(context);
        MixEnergyAttributes.ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(MixEnergyAttributes::onEntityAttributeModification);
        MixEnergyEffects.MOB_EFFECTS.register(modEventBus);
        MixEnergyEntities.ENTITY_TYPES.register(modEventBus);
        NetworkHandler.register();

        MinecraftForge.EVENT_BUS.register(this);
        //? if combatroll {
        if (ModList.get().isLoaded(CombatRollCompat.MOD_ID)) {
            CombatRollCompat.register();
        }
        //?}
        //? if epicfight {
        if (ModList.get().isLoaded(EpicFightCompat.MOD_ID)) {
            EpicFightCompat.register();
        }
        //?}
    }
    *///?} else {
    /*public MixEnergy(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        MixEnergyConfig.register(context);
        MixEnergyAttributes.ATTRIBUTES.register(modBusGroup);
        MixEnergyEffects.MOB_EFFECTS.register(modBusGroup);
        MixEnergyEntities.ENTITY_TYPES.register(modBusGroup);
        NetworkHandler.register();

        //? if <26 {
        EntityAttributeModificationEvent.getBus(modBusGroup)
                .addListener(MixEnergyAttributes::onEntityAttributeModification);
        //?} else {
        /^EntityAttributeModificationEvent.BUS
                .addListener(MixEnergyAttributes::onEntityAttributeModification);
        ^///?}
        RegisterCommandsEvent.BUS.addListener(
                event -> EnergyCommands.register(event.getDispatcher())
        );

        //? if combatroll {
        if (ModList.get().isLoaded(CombatRollCompat.MOD_ID)) {
            CombatRollCompat.register();
        }
        //?}
        //? if epicfight {
        if (ModList.get().isLoaded(EpicFightCompat.MOD_ID)) {
            EpicFightCompat.register();
        }
        //?}
    }
    *///?}
    //?} else {
    /*public MixEnergy(IEventBus modEventBus, ModContainer modContainer) {
        MixEnergyConfig.register(modContainer);
        MixEnergyAttributes.ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(MixEnergyAttributes::onEntityAttributeModification);
        MixEnergyEffects.MOB_EFFECTS.register(modEventBus);
        MixEnergyEntities.ENTITY_TYPES.register(modEventBus);
        PlayerEnergyProvider.ATTACHMENT_TYPES.register(modEventBus);
        modEventBus.addListener(NetworkHandler::register);

        NeoForge.EVENT_BUS.register(this);
        //? if combatroll {
        if (ModList.get().isLoaded(CombatRollCompat.MOD_ID)) {
            CombatRollCompat.register();
        }
        //?}
        //? if epicfight {
        if (ModList.get().isLoaded(EpicFightCompat.MOD_ID)) {
            EpicFightCompat.register();
        }
        //?}
    }
    *///?}

    /**
     * Builds a resource location in this mod's namespace. The public constructor was
     * replaced by a factory method in 1.21, and the type renamed to Identifier in 1.21.11.
     */
    //? if <1.21 {
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
    //?} elif <1.21.11 {
    /*public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
    *///?} else {
    /*public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
    *///?}

    //? if neoforge || <1.21.6 {
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        EnergyCommands.register(event.getDispatcher());
    }
    //?}
}
