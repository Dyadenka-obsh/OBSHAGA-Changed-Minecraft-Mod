package net.ltxprogrammer.changed.entity.beast;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;

public interface NagaEntity {
   NagaEntity.SlitherJoint getSlitherJoint(int var1);

   int getSlitherJointCount();

   public static class SlitherJoint<T extends Entity & NagaEntity> extends PartEntity<T> {
      public final float length;
      public Vec3 position = Vec3.ZERO;
      public Vec3 positionO = Vec3.ZERO;
      public final Vector3f surfaceNormal = new Vector3f(0.0F, 1.0F, 0.0F);
      public final Vector3f surfaceNormalO = new Vector3f(0.0F, 1.0F, 0.0F);
      private final EntityDimensions size;

      public SlitherJoint(T parentMob, float length, float height) {
         super(parentMob);
         this.length = length;
         this.size = EntityDimensions.scalable(length, height);
         this.refreshDimensions();
      }

      public float getJointX(float partialTicks) {
         return (float)Mth.lerp((double)partialTicks, this.positionO.x, this.position.x);
      }

      public float getJointY(float partialTicks) {
         return (float)Mth.lerp((double)partialTicks, this.positionO.y, this.position.y);
      }

      public float getJointZ(float partialTicks) {
         return (float)Mth.lerp((double)partialTicks, this.positionO.z, this.position.z);
      }

      public float getNormalX(float partialTicks) {
         return Mth.lerp(partialTicks, this.surfaceNormalO.x, this.surfaceNormal.x);
      }

      public float getNormalY(float partialTicks) {
         return Mth.lerp(partialTicks, this.surfaceNormalO.y, this.surfaceNormal.y);
      }

      public float getNormalZ(float partialTicks) {
         return Mth.lerp(partialTicks, this.surfaceNormalO.z, this.surfaceNormal.z);
      }

      public void updateBoundingBox(Vec3 nextJointPosition, Vec3 nextJointPositionO) {
         double x = this.getParent().getX();
         double y = this.getParent().getY();
         double z = this.getParent().getZ();
         this.setPos(
            x + Mth.lerp(0.5, this.position.x, nextJointPosition.x),
            y + Mth.lerp(0.5, this.position.y, nextJointPosition.y),
            z + Mth.lerp(0.5, this.position.z, nextJointPosition.z)
         );
         this.xOld = x + Mth.lerp(0.5, this.positionO.x, nextJointPositionO.x);
         this.yOld = y + Mth.lerp(0.5, this.positionO.y, nextJointPositionO.y);
         this.zOld = z + Mth.lerp(0.5, this.positionO.z, nextJointPositionO.z);
         this.xo = this.xOld;
         this.yo = this.yOld;
         this.zo = this.zOld;
      }

      protected void defineSynchedData(Builder builder) {
      }

      protected void readAdditionalSaveData(CompoundTag tag) {
      }

      protected void addAdditionalSaveData(CompoundTag tag) {
      }

      protected EntityDimensions getDefaultDimensions(Pose pose) {
         return this.size;
      }
   }
}
