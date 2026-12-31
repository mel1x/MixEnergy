package com.m1x.mixenergy.client;

import com.m1x.mixenergy.MixEnergy;
import com.m1x.mixenergy.client.gui.MixEnergyConfigScreen;
import com.m1x.mixenergy.client.renderer.EnergyOrbRenderer;
import com.m1x.mixenergy.registry.MixEnergyEntities;
//? if bettercombat {
import com.m1x.mixenergy.compat.bettercombat.BetterCombatClientCompat;
//?}
//? if epicfight {
import com.m1x.mixenergy.compat.epicfight.EpicFightCompat;
//?}
//? if forge {
import net.minecraftforge.api.distmarker.Dist;
//? if <26.4 {
import net.minecraftforge.client.event.EntityRenderersEvent;
//?} else {
/*import com.m1x.mixenergy.common.entity.EnergyOrbEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.registries.RegisterEvent;
*///?}
// Registers the energy bar into Forge's LayeredDraw on 1.20.5-1.21.5 and 1.21.8+.
// Forge 1.21.6 removed AddGuiOverlayLayersEvent temporarily; 1.21.6 uses CustomizeGuiOverlayEvent.
//? if (>=1.20.5 && <1.21.6) || >=1.21.8 {
/*import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
*///?}
//? if <1.21.6 {
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {
/*import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
*///?}
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
*///?}
//? if neoforge {
//? if <26.4 {
/*import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?} else {
/*import com.m1x.mixenergy.common.entity.EnergyOrbEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}
//?}

//? if forge {
//? if <1.21.6 {
@Mod.EventBusSubscriber(
        modid = MixEnergy.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
//?} else {
/*@Mod.EventBusSubscriber(
        modid = MixEnergy.MOD_ID,
        value = Dist.CLIENT
)
*///?}
//?} else {
/*// NeoForge picks the bus from the event type, so bus= is deprecated here.
@EventBusSubscriber(
        modid = MixEnergy.MOD_ID,
        value = Dist.CLIENT
)
*///?}
public final class ClientModEvents {
    private ClientModEvents() {
    }

    //? if <26.4 {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MixEnergyEntities.ENERGY_ORB.get(), EnergyOrbRenderer::new);
    }
    //?} else {
    /*@SubscribeEvent
    public static void onRegisterRenderers(RegisterEvent event) {
        EntityRendererProvider<EnergyOrbEntity> renderer = EnergyOrbRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, MixEnergyEntities.ENERGY_ORB.getId(),
                () -> renderer);
    }
    *///?}

    //? if forge {
    //? if >=1.20.5 && <1.21.6 {
    /*@SubscribeEvent
    public static void onAddGuiOverlayLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(
                ForgeLayeredDraw.HOTBAR,
                MixEnergy.id("energy_bar"),
                EnergyOverlayHandler::renderLayer
        );
    }
    *///?} elif >=1.21.8 {
    /*@SubscribeEvent
    public static void onAddGuiOverlayLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(
                ForgeLayeredDraw.HOTBAR_AND_DECOS,
                MixEnergy.id("energy_bar"),
                EnergyOverlayHandler::renderLayer
        );
    }
    *///?}
    //?}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MixEnergyConfigScreen.registerConfigScreen();
            //? if bettercombat {
            if (ModList.get().isLoaded(BetterCombatClientCompat.MOD_ID)) {
                BetterCombatClientCompat.register();
            }
            //?}
            //? if epicfight {
            if (ModList.get().isLoaded(EpicFightCompat.MOD_ID)) {
                EpicFightCompat.setClientRejectFeedback(
                        EnergyOverlayHandler::triggerActionRejectedFeedback
                );
            }
            //?}
        });
    }
}
