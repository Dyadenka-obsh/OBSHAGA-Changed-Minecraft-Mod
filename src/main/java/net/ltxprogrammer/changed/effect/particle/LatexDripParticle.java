package net.ltxprogrammer.changed.effect.particle;

import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LatexDripParticle extends TextureSheetParticle {
   private boolean lastOnGround = false;

   protected LatexDripParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprite, Color3 color) {
      super(level, x, y, z, vx, vy, vz);
      this.setSize(0.07F, 0.07F);
      this.quadSize *= 0.28F;
      this.lifetime = 100;
      this.gravity = 0.65F;
      this.hasPhysics = true;
      this.xd = vx * 1.0;
      this.yd = vy * 1.0;
      this.zd = vz * 1.0;
      this.setColor(color.red(), color.green(), color.blue());
      this.pickSprite(sprite);
   }

   public void tick() {
      super.tick();
      if (!this.lastOnGround && this.onGround) {
         Player localPlayer = UniversalDist.getLocalPlayer();
         this.level
            .playLocalSound(
               this.x,
               this.y,
               this.z,
               (SoundEvent)ChangedSounds.LATEX_DRIP.get(),
               ProcessTransfur.isPlayerTransfurred(localPlayer) ? SoundSource.AMBIENT : SoundSource.HOSTILE,
               0.05F,
               1.0F,
               true
            );
         this.lastOnGround = this.onGround;
      }
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public static class Provider implements ParticleProvider<ColoredParticleOption> {
      protected final SpriteSet sprite;

      public Provider(SpriteSet p_106394_) {
         this.sprite = p_106394_;
      }

      @Nullable
      public Particle createParticle(ColoredParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new LatexDripParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprite, type.getColor());
      }
   }
}
