package net.ltxprogrammer.changed.command;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Changed.MODID)
public class CommandUUID {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("uuid")
                .requires(source -> source.hasPermission(1))
                .then(
                    Commands.argument("player", EntityArgument.player())
                        .executes(context -> fetchUuid(context.getSource(), EntityArgument.getPlayer(context, "player")))
                )
        );
    }

    private static int fetchUuid(CommandSourceStack source, ServerPlayer player) {
        source.sendSuccess(() -> Component.literal(player.getUUID().toString()), true);
        return 1;
    }
}
