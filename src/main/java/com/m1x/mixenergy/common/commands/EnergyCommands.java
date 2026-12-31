package com.m1x.mixenergy.common.commands;

import com.m1x.mixenergy.common.PlayerEnergyData;
import com.m1x.mixenergy.common.PlayerEnergyManager;
import com.m1x.mixenergy.common.PlayerEnergyProvider;
import com.m1x.mixenergy.registry.MixEnergyAttributes;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
//? if <26.4 {
import com.mojang.brigadier.arguments.FloatArgumentType;
//?} else {
/*import net.minecraft.commands.arguments.FloatArgument;
*///?}
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.4 {
/*import net.minecraft.commands.CommandPermissionLevels;
*///?}

import java.util.function.Predicate;

public final class EnergyCommands {
    private EnergyCommands() {
    }

    /**
     * Restricts the energy commands to operators. Numeric permission levels were replaced
     * by named permission sets in 1.21.11, where level 2 is the gamemaster set.
     */
    private static Predicate<CommandSourceStack> operatorOnly() {
        //? if <1.21.11 {
        return source -> source.hasPermission(2);
        //?} elif <26.4 {
        /*return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);
        *///?} else {
        /*return Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS);
        *///?}
    }

    private static ArgumentType<Float> energyArgument(float min, float max) {
        //? if <26.4 {
        return FloatArgumentType.floatArg(min, max);
        //?} else {
        /*return FloatArgument.floatArg(min, max);
        *///?}
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("setEnergy")
                .requires(operatorOnly())
                .then(Commands.argument("value", energyArgument(0, Float.MAX_VALUE))
                        .executes(context -> setEnergy(
                                context,
                                context.getSource().getPlayerOrException(),
                                context.getArgument("value", Float.class)
                        ))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> setEnergy(
                                        context,
                                        EntityArgument.getPlayer(context, "player"),
                                        context.getArgument("value", Float.class)
                                )))));

        dispatcher.register(Commands.literal("setMaxEnergy")
                .requires(operatorOnly())
                .then(Commands.argument("value", energyArgument(1, 1000))
                        .executes(context -> setMaxEnergy(
                                context,
                                context.getSource().getPlayerOrException(),
                                context.getArgument("value", Float.class)
                        ))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> setMaxEnergy(
                                        context,
                                        EntityArgument.getPlayer(context, "player"),
                                        context.getArgument("value", Float.class)
                                )))));
    }

    private static int setEnergy(
            CommandContext<CommandSourceStack> context,
            ServerPlayer player,
            float value
    ) {
        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return 0;
        }

        energyData.setEnergy(value);
        context.getSource().sendSuccess(
                () -> Component.translatable(
                        "commands.mixenergy.set_energy.success",
                        value,
                        player.getDisplayName()
                ),
                true
        );
        PlayerEnergyManager.syncEnergyToClient(player, energyData);
        return 1;
    }

    private static int setMaxEnergy(
            CommandContext<CommandSourceStack> context,
            ServerPlayer player,
            float value
    ) {
        PlayerEnergyData energyData = PlayerEnergyProvider.get(player);
        if (energyData == null) {
            return 0;
        }

        MixEnergyAttributes.setBaseMaxEnergy(player, value);
        energyData.setMaxEnergyMigrated(true);
        energyData.setMaxEnergy(MixEnergyAttributes.getMaxEnergy(player, value));
        context.getSource().sendSuccess(
                () -> Component.translatable(
                        "commands.mixenergy.set_max_energy.success",
                        value,
                        player.getDisplayName()
                ),
                true
        );
        PlayerEnergyManager.syncEnergyToClient(player, energyData);
        return 1;
    }
}
