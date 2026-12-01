package net.ltxprogrammer.changed.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import java.util.Locale;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.Emote;
import net.ltxprogrammer.changed.process.ProcessEmote;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Changed.MODID)
public class CommandEmote {
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_EMOTE = SuggestionProviders.register(Changed.modResource("emotes"), (context, builder) -> {
        var list = List.of(Emote.values());
        return SharedSuggestionProvider.suggest(list.stream().map(emote -> emote.toString().toLowerCase(Locale.ROOT)), builder);
    });

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("emote")
                .then(Commands.argument("emote", StringArgumentType.string()).suggests(SUGGEST_EMOTE)
                        .executes(context -> doEmote(context.getSource(), Emote.valueOf(StringArgumentType.getString(context, "emote").toUpperCase(Locale.ROOT))))
                ));
    }

    private static int doEmote(CommandSourceStack source, Emote emote) throws CommandSyntaxException {
        ProcessEmote.playerEmote(source.getPlayerOrException(), emote);
        return Command.SINGLE_SUCCESS;
    }
}
