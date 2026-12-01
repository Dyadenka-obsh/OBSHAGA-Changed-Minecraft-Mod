package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.MountTransfurPacket;
import net.ltxprogrammer.changed.util.ItemUtil;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public interface LatexTaur<T extends ChangedEntity> extends Saddleable {
   String SADDLE_LOCATION = Changed.modResourceStr("saddle");

   default boolean isSaddleable() {
      return false;
   }

   default void equipSaddle(ItemStack stack, @Nullable SoundSource source) {
      this.equipSaddle((T)this, source);
   }

   default void equipSaddle(T self, @Nullable SoundSource p_21748_) {
      self.getPersistentData().put(SADDLE_LOCATION, new ItemStack(Items.SADDLE).save(self.registryAccess()));
      if (p_21748_ != null) {
         self.level().playSound(null, self, SoundEvents.HORSE_SADDLE, p_21748_, 0.5F, 1.0F);
      }
   }

   default boolean isSaddled(T self) {
      return ItemUtil.isWearingItem(self, Items.SADDLE).isPresent() || self.getPersistentData().contains(SADDLE_LOCATION);
   }

   default void doPlayerRide(T self, Player player) {
      if (!self.level().isClientSide && player.getFirstPassenger() == null) {
         player.setYRot(self.getYRot());
         player.setXRot(self.getXRot());
         Player underlying = self.getUnderlyingPlayer();
         if (underlying == null) {
            player.startRiding(self);
         } else {
            player.startRiding(underlying);
            ChangedPackets.sendToAllPlayers(new MountTransfurPacket(player.getId(), underlying.getId()));
         }
      }
   }

   default double getTorsoYOffset(T self) {
      float ageAdjusted = (float)self.tickCount * 0.33333334F * 0.25F * 0.15F;
      float ageSin = Mth.sin(ageAdjusted * (float) Math.PI * 0.5F);
      float ageCos = Mth.cos(ageAdjusted * (float) Math.PI * 0.5F);
      float bpiSize = (self.getBasicPlayerInfo().getSize(self) - 1.0F) * 2.0F;
      return (double)(
         Mth.lerp(
               Mth.lerp(
                  1.0F - Mth.abs(Mth.positiveModulo(ageAdjusted, 2.0F) - 1.0F), ageSin * ageSin * ageSin * ageSin, 1.0F - ageCos * ageCos * ageCos * ageCos
               ),
               0.95F,
               0.87F
            )
            + bpiSize
      );
   }
}
