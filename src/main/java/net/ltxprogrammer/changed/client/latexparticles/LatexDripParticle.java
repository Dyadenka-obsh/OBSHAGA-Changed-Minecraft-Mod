package net.ltxprogrammer.changed.client.latexparticles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.ModelPartStem;
import net.ltxprogrammer.changed.client.renderer.model.TorsoedModel;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class LatexDripParticle extends LatexParticle {
   private final SpriteSet spriteSet;
   protected TextureAtlasSprite sprite;
   protected double gravity;
   protected double friction;
   protected Vector3f surfaceNormalRelativeCamera = new Vector3f(0.0F, 0.0F, 1.0F);
   protected Vector3f surfaceTangentRelativeCamera = new Vector3f(0.0F, -1.0F, 0.0F);
   protected double x;
   protected double xo;
   protected double y;
   protected double yo;
   protected double z;
   protected double zo;
   protected double xd = 0.0;
   protected double yd = 0.0;
   protected double zd = 0.0;
   protected Vec3 velocity = Vec3.ZERO;
   protected int ticksAttached = 0;
   private final int maxTicksAttached;
   private final LivingEntity attachedEntity;
   private final ModelPartStem attachedPart;
   private final EntityModel<?> attachedModel;
   private final SurfacePoint surface;
   protected final Color3 color;
   protected final float alpha;
   private boolean attached = true;
   private boolean wasPreppedWhenDetached = false;
   private boolean preppedForRender = false;
   private boolean preppedForTick = false;
   private SetupContext setupContext = SetupContext.THIRD_PERSON;

   public boolean shouldRender() {
      return this.attached ? this.preppedForRender : this.wasPreppedWhenDetached;
   }

   public LatexDripParticle(
      SpriteSet spriteSet,
      LivingEntity attachedEntity,
      EntityModel<?> attachedModel,
      ModelPartStem attachedPart,
      SurfacePoint surface,
      Color3 color,
      float alpha,
      int lifespan
   ) {
      super(attachedEntity.level(), lifespan);
      this.maxTicksAttached = attachedEntity.level().random.nextInt(80, 2400);
      this.spriteSet = spriteSet;
      this.attachedEntity = attachedEntity;
      this.attachedModel = attachedModel;
      this.attachedPart = attachedPart;
      this.surface = surface;
      this.color = color;
      this.alpha = alpha;
      this.gravity = 0.65F;
      this.friction = 0.98F;
      this.sprite = spriteSet.get(0, 3);
   }

   public float getSpriteSize(float partialTicks) {
      return (float)this.ticksAttached / (float)this.maxTicksAttached * 0.075F + 0.05F;
   }

   public void detach() {
      if (this.attached) {
         this.attached = false;
         this.wasPreppedWhenDetached = this.preppedForTick;
      }
   }

   @Override
   public void tick() {
      if (!this.attached) {
         super.tick();
      }

      if (this.attached) {
         this.ticksAttached++;
         this.xd = this.x - this.xo;
         this.yd = this.y - this.yo;
         this.zd = this.z - this.zo;
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         if (this.maxTicksAttached - this.ticksAttached < 60) {
            this.sprite = this.spriteSet.get(1, 3);
         } else {
            this.sprite = this.spriteSet.get(0, 3);
         }
      } else if (this.isOnGround) {
         this.sprite = this.spriteSet.get(3, 3);
      } else if (this.isOnWall) {
         this.sprite = this.spriteSet.get(1, 3);
      } else {
         this.sprite = this.spriteSet.get(2, 3);
      }

      if (this.attached && this.ticksAttached > this.maxTicksAttached) {
         this.detach();
      }

      if (!this.attached) {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         this.yd = this.yd - 0.04 * this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd = this.xd * this.friction;
         this.yd = this.yd * this.friction;
         this.zd = this.zd * this.friction;
         if (this.isOnWall) {
            this.xd *= 0.7F;
            this.yd *= 0.5;
            this.zd *= 0.7F;
         }

         if (this.isOnGround) {
            this.xd *= 0.7F;
            this.zd *= 0.7F;
         }
      }

      this.preppedForTick = false;
   }

   public void move(double xd, double yd, double zd) {
      if (!this.stoppedByCollision) {
         double presimXd = xd;
         double presimYd = yd;
         double presimZd = zd;
         if ((xd != 0.0 || yd != 0.0 || zd != 0.0) && xd * xd + yd * yd + zd * zd < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
            Vec3 vec3 = Entity.collideBoundingBox(null, new Vec3(xd, yd, zd), this.getBoundingBox(), this.level, List.of());
            xd = vec3.x;
            yd = vec3.y;
            zd = vec3.z;
         }

         if (xd != 0.0 || yd != 0.0 || zd != 0.0) {
            this.x += xd;
            this.y += yd;
            this.z += zd;
         }

         if (Math.abs(presimYd) >= 1.0E-5F && Math.abs(yd) < 1.0E-5F) {
            this.stoppedByCollision = true;
         }

         boolean lastOnGround = this.isOnGround;
         boolean lastOnWall = this.isOnWall;
         this.isOnGround = presimYd != yd && presimYd < 0.0;
         if (presimXd != xd) {
            this.xd = 0.0;
         }

         if (presimZd != zd) {
            this.zd = 0.0;
         }

         if (!this.isOnWall) {
            this.isOnWall = presimXd != xd && Math.abs(presimXd) > 1.0E-5F && xd == 0.0 || presimZd != zd && Math.abs(presimZd) > 1.0E-5F && zd == 0.0;
         }

         if (!lastOnWall && this.isOnWall || !lastOnGround && this.isOnGround) {
            this.onCollide();
         }
      }
   }

   @Override
   public void onCollide() {
      if (this.shouldRender()) {
         Player localPlayer = UniversalDist.getLocalPlayer();
         this.level
            .playLocalSound(
               this.x,
               this.y,
               this.z,
               (SoundEvent)ChangedSounds.LATEX_DRIP.get(),
               ProcessTransfur.isPlayerTransfurred(localPlayer) ? SoundSource.AMBIENT : SoundSource.HOSTILE,
               0.025F,
               1.0F,
               true
            );
      }
   }

   @Override
   public boolean wantsPartInfo(ModelPart part) {
      return this.attached && this.attachedPart.getLeaf() == part;
   }

   @Override
   public void handlePartPosition(ModelPart part, Pose modelPose) {
      if (this.attached) {
         if (!this.preppedForRender) {
            Vector4f translationVector = new Vector4f(this.surface.position().x(), this.surface.position().y(), this.surface.position().z(), 1.0F);
            Vector4f worldSpace = CameraUtil.toWorldSpace(translationVector, modelPose);
            this.x = (double)worldSpace.x();
            this.y = (double)worldSpace.y();
            this.z = (double)worldSpace.z();
            this.surfaceNormalRelativeCamera.set(this.surface.normal());
            this.surfaceNormalRelativeCamera.mul(modelPose.normal());
            this.preppedForTick = true;
         }
      }
   }

   @Override
   public void setupForRender(PoseStack poseStack, float partialTick, SetupContext setupContext) {
      super.setupForRender(poseStack, partialTick, setupContext);
      if (this.attached) {
         if (this.attachedPart.stem.stream().allMatch(part -> part.visible)) {
            this.setupContext = setupContext;
            this.preppedForRender = true;
         }
      }
   }

   @Override
   public boolean isForEntity(Entity entity) {
      return this.attached && this.attachedEntity == entity;
   }

   protected int getLightColor(float partialTicks) {
      BlockPos blockpos = new BlockPos(Mth.floor(this.x), Mth.floor(this.y), Mth.floor(this.z));
      return this.level.hasChunkAt(blockpos) ? LevelRenderer.getLightColor(this.level, blockpos) : 0;
   }

   @Override
   public AABB getBoundingBox() {
      float spriteSize = this.getSpriteSize(0.0F);
      return AABB.ofSize(new Vec3(this.x, this.y, this.z), (double)spriteSize, (double)spriteSize, (double)spriteSize);
   }

   @Override
   public void renderFromLayer(MultiBufferSource buffer, float partialTicks) {
   }

   @Override
   public void renderFromEvent(VertexConsumer buffer, Camera camera, float partialTicks, SetupContext context) {
      boolean isCamEntity = camera.getEntity() == this.attachedEntity || camera.getEntity() == EntityUtil.maybeGetUnderlying(this.attachedEntity);
      if (isCamEntity && this.attached) {
         if (ChangedCompatibility.isFirstPersonRendering()) {
            ModelPart root = this.attachedPart.getRoot();
            if (this.attachedModel instanceof HeadedModel headed && headed.getHead() == root) {
               return;
            }

            if (this.attachedEntity.isVisuallySwimming() && this.attachedModel instanceof TorsoedModel torsoed && torsoed.getTorso() == root) {
               return;
            }
         } else if (Minecraft.getInstance().options.getCameraType().isFirstPerson()
            && (this.setupContext != SetupContext.FIRST_PERSON || context != SetupContext.FIRST_PERSON)) {
            return;
         }
      } else if (!isCamEntity && context == SetupContext.FIRST_PERSON) {
         return;
      }

      this.render(buffer, camera, partialTicks);
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      if (this.shouldRender()) {
         this.preppedForRender = false;
         Vec3 vec3 = camera.getPosition();
         float lerpX;
         float lerpY;
         float lerpZ;
         if (this.attached) {
            lerpX = (float)(this.x - vec3.x());
            lerpY = (float)(this.y - vec3.y());
            lerpZ = (float)(this.z - vec3.z());
         } else {
            lerpX = (float)(Mth.lerp((double)partialTicks, this.xo, this.x) - vec3.x());
            lerpY = (float)(Mth.lerp((double)partialTicks, this.yo, this.y) - vec3.y());
            lerpZ = (float)(Mth.lerp((double)partialTicks, this.zo, this.z) - vec3.z());
         }

         Vector3f vector3f1 = new Vector3f(-1.0F, -1.0F, 0.0F);
         camera.rotation().transform(vector3f1);
         float quadSize = this.getSpriteSize(partialTicks);
         float u0 = this.sprite.getU0();
         float u1 = this.sprite.getU1();
         float v0 = this.sprite.getV0();
         float v1 = this.sprite.getV1();
         Vector3f[] genVec = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
         };

         for (int i = 0; i < 4; i++) {
            Vector3f vector3f = genVec[i];
            camera.rotation().transform(vector3f);
            vector3f.mul(quadSize);
            vector3f.add(lerpX, lerpY, lerpZ);
         }

         int lightColor = this.getLightColor(partialTicks);
         int overlay = this.attached ? LivingEntityRenderer.getOverlayCoords(this.attachedEntity, 0.0F) : OverlayTexture.NO_OVERLAY;
         if ((Boolean)Changed.config.client.renderDripParticlesWithNormal.get()) {
            float normX = this.attached ? this.surfaceNormalRelativeCamera.x() : 0.0F;
            float normY = this.attached ? this.surfaceNormalRelativeCamera.y() : 0.0F;
            float normZ = this.attached ? this.surfaceNormalRelativeCamera.z() : 1.0F;
            buffer.addVertex(genVec[0].x(), genVec[0].y(), genVec[0].z())
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setUv(u1, v1)
               .setOverlay(overlay)
               .setLight(lightColor)
               .setNormal(normX, normY, normZ);
            buffer.addVertex(genVec[1].x(), genVec[1].y(), genVec[1].z())
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setUv(u1, v0)
               .setOverlay(overlay)
               .setLight(lightColor)
               .setNormal(normX, normY, normZ);
            buffer.addVertex(genVec[2].x(), genVec[2].y(), genVec[2].z())
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setUv(u0, v0)
               .setOverlay(overlay)
               .setLight(lightColor)
               .setNormal(normX, normY, normZ);
            buffer.addVertex(genVec[3].x(), genVec[3].y(), genVec[3].z())
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setUv(u0, v1)
               .setOverlay(overlay)
               .setLight(lightColor)
               .setNormal(normX, normY, normZ);
         } else {
            buffer.addVertex(genVec[0].x(), genVec[0].y(), genVec[0].z())
               .setUv(u1, v1)
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setLight(lightColor);
            buffer.addVertex(genVec[1].x(), genVec[1].y(), genVec[1].z())
               .setUv(u1, v0)
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setLight(lightColor);
            buffer.addVertex(genVec[2].x(), genVec[2].y(), genVec[2].z())
               .setUv(u0, v0)
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setLight(lightColor);
            buffer.addVertex(genVec[3].x(), genVec[3].y(), genVec[3].z())
               .setUv(u0, v1)
               .setColor(this.color.red(), this.color.green(), this.color.blue(), this.alpha)
               .setLight(lightColor);
         }
      }
   }

   @Override
   public boolean shouldExpire() {
      return super.shouldExpire()
         || this.attached
            && (this.attachedEntity == null || this.attachedEntity.isDeadOrDying() || this.attachedEntity.isRemoved() || this.attachedEntity.isInvisible());
   }

   @NotNull
   @Override
   public ParticleRenderType getRenderType() {
      if ((Boolean)Changed.config.client.renderDripParticlesWithNormal.get()) {
         return this.alpha >= 1.0F ? LatexParticleRenderType.LATEX_PARTICLE_SHEET_3D_OPAQUE : LatexParticleRenderType.LATEX_PARTICLE_SHEET_3D_TRANSLUCENT;
      } else {
         return LatexParticleRenderType.LATEX_PARTICLE_SHEET_OPAQUE;
      }
   }

   public static LatexParticleProvider<LatexDripParticle> of(
      final LivingEntity attachedEntity,
      final EntityModel<?> attachedModel,
      final ModelPartStem attachedPart,
      final SurfacePoint surface,
      final Color3 color,
      final float alpha,
      final int lifespan
   ) {
      return new LatexParticleProvider<LatexDripParticle>() {
         @Override
         public LatexParticleType<LatexDripParticle> getParticleType() {
            return (LatexParticleType<LatexDripParticle>)LatexParticleType.LATEX_DRIP_PARTICLE.get();
         }

         public LatexDripParticle create(SpriteSet spriteSet) {
            return new LatexDripParticle(spriteSet, attachedEntity, attachedModel, attachedPart, surface, color, alpha, lifespan);
         }
      };
   }
}
