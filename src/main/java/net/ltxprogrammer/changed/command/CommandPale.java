package net.ltxprogrammer.changed.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.process.Pale;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Changed.MODID)
public class CommandPale {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("setpaleexposure").requires(p -> p.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("exposure", IntegerArgumentType.integer(0, 72000))
                                .executes(context -> {
                                    Pale.setPaleExposure(EntityArgument.getPlayer(context, "player"), IntegerArgumentType.getInteger(context, "exposure"));
                                    return Command.SINGLE_SUCCESS;
                                })
                        )));
        event.getDispatcher().register(Commands.literal("curepale").requires(p -> p.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> {
                            Player player = EntityArgument.getPlayer(context, "player");
                            Pale.setPaleExposure(player, 0);
                            Pale.tryCure(player);
                            return Command.SINGLE_SUCCESS;
                        })
                ));
    }
}
