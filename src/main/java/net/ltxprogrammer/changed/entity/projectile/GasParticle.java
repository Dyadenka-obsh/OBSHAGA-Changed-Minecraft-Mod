package net.ltxprogrammer.changed.entity.projectile;

import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.NonLatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.item.GasMaskItem;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

public class GasParticle extends ThrowableProjectile {
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(GasParticle.class, EntityDataSerializers.INT);
   public static final int DISSIPATE_TIME = 15;
   public TransfurVariant<?> variant = null;

   public GasParticle(EntityType<? extends GasParticle> type, Level level) {
      super(type, level);
   }

   public GasParticle setVariant(TransfurVariant<?> variant) {
      this.variant = variant;
      return this;
   }

   public GasParticle setColor(Color3 color) {
      this.entityData.set(COLOR, color.toInt());
      return this;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      TagUtil.putResourceLocation(tag, "LatexVariant", this.variant.getFormId());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("LatexVariant")) {
         this.variant = ChangedRegistry.TRANSFUR_VARIANT.getValue(TagUtil.getResourceLocation(tag, "LatexVariant"));
      }
   }

   protected boolean canHitEntity(@NotNull Entity entity) {
      return entity instanceof LivingEntity livingEntity ? TransfurVariant.getEntityVariant(livingEntity) == null : false;
   }

   public void tick() {
      super.tick();
      if (this.tickCount > 15) {
         this.discard();
      }
   }

   @Override
   protected double getDefaultGravity() {
      return 0.015;
   }

   protected NonLatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
      return NonLatexAssimilationDecision.fromBlockOrItem(
         this.variant, TransfurCause.FACE_HAZARD, (float)((int)Mth.lerp((float)this.tickCount / 15.0F, 3.5F, 0.5F)), 1.0F
      );
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      if (this.variant != null && result.getEntity() instanceof LivingEntity livingEntity) {
         if (livingEntity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GasMaskItem) {
            return;
         }

         ProcessTransfur.progressTransfur(livingEntity, this.makeAssimilationDecision(livingEntity));
         this.discard();
      }
   }

   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(COLOR, Color3.WHITE.toInt());
   }

   public Color3 getColor() {
      return Color3.fromInt((Integer)this.getEntityData().get(COLOR));
   }
}
