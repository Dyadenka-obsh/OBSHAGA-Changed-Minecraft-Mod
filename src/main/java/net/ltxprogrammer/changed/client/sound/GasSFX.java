package net.ltxprogrammer.changed.client.sound;

import net.ltxprogrammer.changed.fluid.TransfurGas;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public abstract class GasSFX {
   private static GasSFX.GasSoundInstance sfx = null;

   public static void ensureGasSfx() {
      SoundManager soundManager = Minecraft.getInstance().getSoundManager();
      boolean isEyeInGas = false;
      if (Minecraft.getInstance().cameraEntity instanceof LivingEntity livingEntity && TransfurGas.validEntityInGas(livingEntity).isPresent()) {
         isEyeInGas = true;
      }

      if (isEyeInGas && (sfx == null || !soundManager.isActive(sfx))) {
         sfx = new GasSFX.GasSoundInstance((SoundEvent)ChangedSounds.GAS_HISS.get(), SoundSource.HOSTILE, 0.0F, 1.0F, 0.0, 0.0, 1.0);
         soundManager.play(sfx);
      }

      if (sfx != null) {
         sfx.isEyeInGas = isEyeInGas;
      }
   }

   public static class GasSoundInstance extends SimpleSoundInstance implements TickableSoundInstance {
      public boolean isEyeInGas = true;
      public boolean stopped = false;

      public GasSoundInstance(SoundEvent event, SoundSource source, float volume, float pitch, double x, double y, double z) {
         super(event.getLocation(), source, volume, pitch, SoundInstance.createUnseededRandom(), true, 0, Attenuation.NONE, x, y, z, false);
      }

      public boolean isStopped() {
         return this.stopped;
      }

      public boolean canStartSilent() {
         return true;
      }

      public void tick() {
         if (Minecraft.getInstance().cameraEntity instanceof LivingEntity livingEntity) {
            this.x = livingEntity.getX();
            this.y = livingEntity.getEyeY();
            this.z = livingEntity.getZ();
         }

         if (this.isEyeInGas) {
            this.volume += 0.00333333F;
            this.volume = Mth.clamp(this.volume, 0.0F, 1.0F);
         } else {
            this.volume -= 0.00666667F;
            this.volume = Mth.clamp(this.volume, 0.0F, 1.0F);
            if (this.volume <= 0.0F) {
               this.stopped = true;
            }
         }
      }
   }
}
