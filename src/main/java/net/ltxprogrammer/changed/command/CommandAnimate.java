package net.ltxprogrammer.changed.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Changed.MODID)
public class CommandAnimate {
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_ANIMATIONS = SuggestionProviders.register(Changed.modResource("animations"), (context, builder) ->
            SharedSuggestionProvider.suggestResource(ChangedRegistry.ANIMATION_EVENTS.get().keySet().stream(), builder));

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("animate").requires(p -> p.hasPermission(2))
                .then(Commands.argument("entity", EntityArgument.entity())
                        .then(Commands.argument("animate", ResourceLocationArgument.id()).suggests(SUGGEST_ANIMATIONS)
                                .executes(context -> doAnimate(context.getSource(), EntityArgument.getEntity(context, "entity"), ChangedRegistry.ANIMATION_EVENTS.get().get(ResourceLocationArgument.getId(context, "animate"))))
                        ))
        );
    }

    private static int doAnimate(CommandSourceStack source, Entity entity, AnimationEvent<?> event) throws CommandSyntaxException {
        if (entity instanceof LivingEntity livingEntity && event != null)
            ChangedAnimationEvents.broadcastEntityAnimation(livingEntity, event, null);
        return Command.SINGLE_SUCCESS;
    }
}
