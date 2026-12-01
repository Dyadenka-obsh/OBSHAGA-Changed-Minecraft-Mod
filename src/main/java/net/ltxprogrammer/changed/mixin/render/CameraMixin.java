package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.block.SeatableBlock;
import net.ltxprogrammer.changed.client.CameraExtender;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Camera.class})
public abstract class CameraMixin implements CameraExtender {
   @Shadow
   private Entity entity;
   @Shadow
   @Final
   private Vector3f forwards;
   @Shadow
   @Final
   private Vector3f left;
   @Shadow
   @Final
   private Vector3f up;
   @Shadow
   private float roll;
   @Unique
   private Double lastYRot = null;

   @Shadow
   protected abstract void setPosition(Vec3 var1);

   @Shadow
   public abstract Vec3 getPosition();

   @Shadow
   public abstract void setup(BlockGetter var1, Entity var2, boolean var3, boolean var4, float var5);

   @Shadow
   protected abstract void move(float var1, float var2, float var3);

   @Unique
   private <T extends ChangedEntity> void adjustAnimForEntity(T changedEntity, float partialTicks) {
      if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(changedEntity) instanceof AdvancedHumanoidRenderer<?, ?> latexHumanoid) {
         boolean shouldSit = changedEntity.isPassenger() && changedEntity.getVehicle() != null && changedEntity.getVehicle().shouldRiderSit();
         float f = Mth.rotLerp(partialTicks, changedEntity.yBodyRotO, changedEntity.yBodyRot);
         float f1 = Mth.rotLerp(partialTicks, changedEntity.yHeadRotO, changedEntity.yHeadRot);
         float netHeadYaw = f1 - f;
         if (shouldSit && changedEntity.getVehicle() instanceof LivingEntity livingentity) {
            f = Mth.rotLerp(partialTicks, livingentity.yBodyRotO, livingentity.yBodyRot);
            netHeadYaw = f1 - f;
            float f3 = Mth.wrapDegrees(netHeadYaw);
            if (f3 < -85.0F) {
               f3 = -85.0F;
            }

            if (f3 >= 85.0F) {
               f3 = 85.0F;
            }

            f = f1 - f3;
            if (f3 * f3 > 2500.0F) {
               f += f3 * 0.2F;
            }

            netHeadYaw = f1 - f;
         }

         float headPitch = Mth.lerp(partialTicks, changedEntity.xRotO, changedEntity.getXRot());
         if (LivingEntityRenderer.isEntityUpsideDown(changedEntity)) {
            headPitch *= -1.0F;
            netHeadYaw *= -1.0F;
         }

         float limbSwingAmount = 0.0F;
         float limbSwing = 0.0F;
         if (!shouldSit && changedEntity.isAlive()) {
            limbSwingAmount = changedEntity.walkAnimation.speed(partialTicks);
            limbSwing = changedEntity.walkAnimation.position(partialTicks);
            if (changedEntity.isBaby()) {
               limbSwing *= 3.0F;
            }

            if (limbSwingAmount > 1.0F) {
               limbSwingAmount = 1.0F;
            }
         }

         HumanoidAnimator animator = ((AdvancedHumanoidModel<T>)latexHumanoid.getModel(changedEntity)).getAnimator(changedEntity);
         animator.setupVariables(changedEntity, partialTicks);
         animator.setupCameraAnim(this, changedEntity, limbSwing, limbSwingAmount, (float)changedEntity.tickCount + partialTicks, netHeadYaw, headPitch);
      }
   }

   @Inject(
      method = {"setup"},
      at = {@At("RETURN")}
   )
   public void animateCamera(BlockGetter level, Entity entity, boolean p_90578_, boolean p_90579_, float partialTicks, CallbackInfo ci) {
      if (!entity.isSpectator()) {
         if (entity instanceof ChangedEntity ChangedEntity) {
            this.adjustAnimForEntity(ChangedEntity, partialTicks);
         } else if (entity instanceof Player player) {
            ProcessTransfur.ifPlayerTransfurred(player, (java.util.function.Consumer<net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance<?>>) variant -> this.adjustAnimForEntity(variant.getChangedEntity(), partialTicks));
         }

         if (entity.getVehicle() instanceof SeatEntity seatEntity) {
            seatEntity.getAttachedBlockState().ifPresent(state -> {
               if (state.getBlock() instanceof SeatableBlock seatable) {
                  Vec3 var6x = seatable.getSleepOffset(level, state, seatEntity.getAttachedBlockPos());
                  this.move((float)var6x.x, (float)var6x.y, (float)var6x.z);
               }
            });
         }
      }
   }

   @Inject(
      method = {"setup"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void setupWithTug(BlockGetter level, Entity entity, boolean firstPerson, boolean mirrored, float partialTicks, CallbackInfo ci) {
      if (entity instanceof LivingEntity livingEntity) {
         LivingEntity controlling = GrabEntityAbility.getControllingEntity(livingEntity);
         if (controlling != livingEntity) {
            this.setup(level, controlling, firstPerson, mirrored, partialTicks);
            ci.cancel();
         } else if (entity instanceof Player player) {
            CameraUtil.TugData tug = CameraUtil.getTugData(player);
            if (tug != null) {
               Vec3 direction = player.getLookAngle().lerp(tug.getDirection(player, partialTicks), tug.strength);
               player.lookAt(Anchor.EYES, player.getEyePosition().add(direction));
               player.yRotO = player.getYRot();
               player.xRotO = player.getXRot();
            }
         }
      }
   }

   @Unique
   private float getEntityZOffset(LivingEntity entity) {
      Optional<Float> playerVariantOffset = ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(entity))
         .map(variantx -> Mth.lerp(variantx.getMorphProgression(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)), 0.0F, variantx.getParent().cameraZOffset));
      if (playerVariantOffset.isPresent()) {
         return playerVariantOffset.get();
      } else {
         Optional<Float> grabberVariantOffset = GrabEntityAbility.getGrabberSafe(entity)
            .map(IAbstractChangedEntity::getSelfVariant)
            .map(variantx -> variantx.cameraZOffset);
         if (grabberVariantOffset.isPresent()) {
            return grabberVariantOffset.get() + 0.5F;
         } else {
            if (entity instanceof ChangedEntity changedEntity) {
               TransfurVariant<?> variant = changedEntity.getSelfVariant();
               if (variant != null) {
                  return variant.cameraZOffset;
               }
            }

            return 0.0F;
         }
      }
   }

   @WrapOperation(
      method = {"setup"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"
      )}
   )
   public void setupAndAdjustForVariant(
      Camera self,
      double x,
      double y,
      double z,
      Operation<Void> original,
      @Local(argsOnly = true) Entity cameraEntity,
      @Local(argsOnly = true) float partialTick
   ) {
      if (cameraEntity instanceof Player player && player.isSpectator()) {
         original.call(new Object[]{self, x, y, z});
         return;
      }

      if (cameraEntity instanceof LivingEntity livingEntity) {
         float zOffset = this.getEntityZOffset(livingEntity);
         if (Mth.equal(zOffset, 0.0F)) {
            original.call(new Object[]{self, x, y, z});
         } else {
            double yRot = Math.toRadians((double)Mth.rotLerp(partialTick, livingEntity.yBodyRotO, livingEntity.yBodyRot));
            if (this.lastYRot == null) {
               this.lastYRot = yRot;
            }

            yRot = Mth.lerp(0.05F, this.lastYRot, yRot);
            this.lastYRot = yRot;
            original.call(new Object[]{self, x + -Math.sin(yRot) * (double)zOffset, y, z + Math.cos(yRot) * (double)zOffset});
         }
      } else {
         original.call(new Object[]{self, x, y, z});
      }
   }

   @Override
   public void setCameraPosition(Vec3 position) {
      this.setPosition(position);
   }

   @Override
   public Vec3 getCameraPosition() {
      return this.getPosition();
   }

   @Override
   public Vec3 getFacingDirection() {
      return new Vec3((double)this.forwards.x(), (double)this.forwards.y(), (double)this.forwards.z());
   }

   @Override
   public Vec3 getUpDirection() {
      return new Vec3((double)this.up.x(), (double)this.up.y(), (double)this.up.z());
   }

   @Override
   public Vec3 getLeftDirection() {
      return new Vec3((double)this.left.x(), (double)this.left.y(), (double)this.left.z());
   }

   @Override
   public float getRoll() {
      return this.roll;
   }
}
