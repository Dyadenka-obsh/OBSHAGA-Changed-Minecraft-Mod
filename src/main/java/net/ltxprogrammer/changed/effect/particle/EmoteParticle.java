package net.ltxprogrammer.changed.effect.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.ltxprogrammer.changed.entity.Emote;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EmoteParticle extends TextureSheetParticle {
   private final Entity track;

   protected EmoteParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprite, Emote emote, Entity track) {
      super(level, x, y, z, vx, vy, vz);
      this.setSize(0.3F, 0.3F);
      this.quadSize = 0.3F;
      this.lifetime = 80;
      this.xd = 0.0;
      this.yd = 0.0;
      this.zd = 0.0;
      this.gravity = 0.0F;
      this.hasPhysics = false;
      this.track = track;
      this.setSprite(sprite.get(emote.ordinal(), Emote.values().length - 1));
   }

   public void tick() {
      super.tick();
      this.setPos(this.track.getX(), this.track.getY() + (double)this.track.getDimensions(this.track.getPose()).height() + 0.65, this.track.getZ());
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      Vec3 camPos = camera.getPosition();
      float x = (float)(Mth.lerp((double)partialTicks, this.xo, this.x) - camPos.x());
      float y = (float)(Mth.lerp((double)partialTicks, this.yo, this.y) - camPos.y());
      float z = (float)(Mth.lerp((double)partialTicks, this.zo, this.z) - camPos.z());
      Quaternionf quat;
      if (this.roll == 0.0F) {
         quat = camera.rotation();
      } else {
         quat = new Quaternionf(camera.rotation());
         float f3 = Mth.lerp(partialTicks, this.oRoll, this.roll);
         quat.mul(Axis.ZP.rotation(f3));
      }

      Vector3f vector3f1 = new Vector3f(-1.0F, -1.0F, 0.0F);
      quat.transform(vector3f1);
      Vector3f[] avector3f = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };
      float f4 = this.getQuadSize(partialTicks);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = avector3f[i];
         quat.transform(vector3f);
         vector3f.mul(f4);
         vector3f.add(x, y, z);
      }

      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      buffer.addVertex(avector3f[0].x(), avector3f[0].y(), avector3f[0].z())
         .setUv(u1, v1)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(15728880);
      buffer.addVertex(avector3f[1].x(), avector3f[1].y(), avector3f[1].z())
         .setUv(u1, v0)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(15728880);
      buffer.addVertex(avector3f[2].x(), avector3f[2].y(), avector3f[2].z())
         .setUv(u0, v0)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(15728880);
      buffer.addVertex(avector3f[3].x(), avector3f[3].y(), avector3f[3].z())
         .setUv(u0, v1)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(15728880);
   }

   public static class Provider implements ParticleProvider<EmoteParticleOption> {
      protected final SpriteSet sprite;

      public Provider(SpriteSet p_106394_) {
         this.sprite = p_106394_;
      }

      @Nullable
      public Particle createParticle(EmoteParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EmoteParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprite, type.getEmote(), type.getEntity());
      }
   }
}
