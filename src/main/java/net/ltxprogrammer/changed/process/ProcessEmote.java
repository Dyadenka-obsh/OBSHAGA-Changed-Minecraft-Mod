package net.ltxprogrammer.changed.process;

import net.ltxprogrammer.changed.entity.Emote;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.EmotePacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ProcessEmote {
   private static void rawEmote(LivingEntity entity, Emote emote) {
      entity.level()
         .addParticle(
            ChangedParticles.emote(entity, emote),
            entity.getX(),
            entity.getY() + (double)entity.getDimensions(entity.getPose()).height() + 0.65,
            entity.getZ(),
            0.0,
            0.0,
            0.0
         );
   }

   public static void playerEmote(Player player, Emote emote) {
      if (!player.level().isClientSide) {
         ChangedPackets.sendToAllPlayers(new EmotePacket(player.getId(), emote));
      } else {
         ProcessTransfur.ifPlayerTransfurred(player, variant -> rawEmote(variant.getChangedEntity(), emote), () -> rawEmote(player, emote));
      }
   }
}
