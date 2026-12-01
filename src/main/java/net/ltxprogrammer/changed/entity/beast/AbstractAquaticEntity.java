package net.ltxprogrammer.changed.entity.beast;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Plane;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractAquaticEntity extends ChangedEntity implements AquaticEntity {
   protected final WaterBoundPathNavigation waterNavigation;
   protected final GroundPathNavigation groundNavigation;

   private static boolean isDeepEnoughToSpawn(LevelAccessor p_32367_, BlockPos p_32368_) {
      return p_32368_.getY() < p_32367_.getSeaLevel() - 5;
   }

   public static <T extends ChangedEntity> boolean checkEntitySpawnRules(
      EntityType<T> entityType, ServerLevelAccessor world, MobSpawnType reason, BlockPos pos, RandomSource random
   ) {
      if (!world.canSeeSkyFromBelowWater(pos)) {
         return false;
      } else if (!world.getFluidState(pos.below()).is(FluidTags.WATER)) {
         return false;
      } else {
         Holder<Biome> holder = world.getBiome(pos);
         boolean flag = world.getDifficulty() != Difficulty.PEACEFUL
            && isDarkEnoughToSpawn(world, pos, random)
            && (reason == MobSpawnType.SPAWNER || world.getFluidState(pos).is(FluidTags.WATER));
         return !holder.is(Biomes.RIVER) && !holder.is(Biomes.FROZEN_RIVER)
            ? random.nextInt(40) == 0 && isDeepEnoughToSpawn(world, pos) && flag
            : random.nextInt(15) == 0 && flag;
      }
   }

   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
      return true;
   }

   public boolean checkSpawnObstruction(LevelReader level) {
      return level.isUnobstructed(this);
   }

   public AbstractAquaticEntity(EntityType<? extends AbstractAquaticEntity> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
      this.moveControl = new AbstractAquaticEntity.AquaticMoveControl(this);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.waterNavigation = new WaterBoundPathNavigation(this, p_19871_);
      this.groundNavigation = new GroundPathNavigation(this, p_19871_);
      this.groundNavigation.setCanOpenDoors(true);
   }

   @Override
   public int getDepthStriderLevel() {
      return 2;
   }

   public int getTicksRequiredToFreeze() {
      return 100;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.REPLICATION;
   }

   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag p_20052_) {
      super.readAdditionalSaveData(p_20052_);
   }

   public Iterable<ItemStack> getArmorSlots() {
      return super.getArmorSlots();
   }

   public ItemStack getItemBySlot(EquipmentSlot p_21127_) {
      return super.getItemBySlot(p_21127_);
   }

   public void setItemSlot(@NotNull EquipmentSlot p_21036_, @NotNull ItemStack p_21037_) {
      super.setItemSlot(p_21036_, p_21037_);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag p_20139_) {
      super.addAdditionalSaveData(p_20139_);
   }

   @Nullable
   @Override
   protected Goal makeFloatGoal() {
      return null;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new AbstractAquaticEntity.GoToWaterGoal(this, 0.3));
      this.goalSelector.addGoal(1, new AbstractAquaticEntity.SinkFromSurfaceGoal(this, 0.3));
      this.goalSelector.addGoal(1, new AbstractAquaticEntity.RiseToSurfaceGoal(this, 0.3));
      this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 0.4, 10));
   }

   public void travel(@NotNull Vec3 p_32394_) {
      boolean animateSwim = this.isInWater() && this.canFitInWater(this.position());
      if (this.isEffectiveAi() && animateSwim) {
         this.moveRelative(0.01F, p_32394_);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
      } else {
         super.travel(p_32394_);
      }
   }

   protected float getWaterDepth(BlockPos pos) {
      float depth = 0.0F;

      for (int i = 0; i < 3; i++) {
         BlockState state = this.level().getBlockState(pos.relative(Direction.DOWN, i));
         if (state.getFluidState().is(FluidTags.WATER)) {
            depth++;
         } else if (!state.isAir()) {
            break;
         }
      }

      for (int ix = 1; ix < 3; ix++) {
         BlockState state = this.level().getBlockState(pos.relative(Direction.UP, ix));
         if (state.getFluidState().is(FluidTags.WATER)) {
            depth++;
         } else if (!state.isAir()) {
            break;
         }
      }

      return depth;
   }

   protected boolean canFitInWater(Vec3 pos) {
      float height = this.getDimensions(Pose.STANDING).height();
      BlockPos originalPos = new BlockPos(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
      return BlockPos.betweenClosedStream(this.getDimensions(Pose.STANDING).makeBoundingBox(pos).inflate(-0.05))
         .filter(checkPos -> checkPos.getY() == originalPos.getY())
         .allMatch(blockPos -> this.getWaterDepth(blockPos) >= height);
   }

   protected boolean isAirAtEyesWhenStanding(Vec3 pos) {
      BlockPos originalPos = new BlockPos(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
      return BlockPos.betweenClosedStream(this.getDimensions(Pose.STANDING).makeBoundingBox(pos).inflate(-0.05))
         .filter(checkPos -> checkPos.getY() > originalPos.getY())
         .allMatch(blockPos -> this.level().getBlockState(blockPos).getFluidState().isEmpty());
   }

   protected boolean adjacentToLand(BlockPos pos) {
      return Plane.HORIZONTAL
         .stream()
         .<BlockPos>map(pos::relative)
         .anyMatch(
            blockPos -> !this.level().getBlockState(blockPos.above()).isAir()
                  ? false
                  : this.level().getBlockState(blockPos).isCollisionShapeFullBlock(this.level(), blockPos)
         );
   }

   public void updateSwimming() {
      if (!this.level().isClientSide) {
         this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(this.isInWater() ? 1.05F : 0.7F);
         boolean animateSwim = this.isInWater() && this.canFitInWater(this.position());
         if (this.isEffectiveAi() && animateSwim) {
            this.navigation = this.waterNavigation;
            this.setSwimming(true);
         } else {
            this.navigation = this.groundNavigation;
            this.setSwimming(false);
         }

         if (animateSwim && (!this.wantsToSurface() || !this.isAirAtEyesWhenStanding(this.position()))) {
            this.setPose(Pose.SWIMMING);
         } else {
            this.setPose(Pose.STANDING);
         }
      }
   }

   public boolean wantsToSwim() {
      LivingEntity livingentity = this.getTarget();
      if (livingentity == null) {
         return true;
      } else {
         return livingentity.isInWater() ? true : livingentity.isPassenger() && livingentity.getVehicle().isInWater();
      }
   }

   public boolean wantsToSurface() {
      return false;
   }

   static class AquaticMoveControl extends MoveControl {
      private final AbstractAquaticEntity aquaticEntity;

      public AquaticMoveControl(AbstractAquaticEntity p_32433_) {
         super(p_32433_);
         this.aquaticEntity = p_32433_;
      }

      public void tick() {
         this.aquaticEntity.updateSwimming();
         LivingEntity livingentity = this.aquaticEntity.getTarget();
         if (this.aquaticEntity.isSwimming()) {
            if (livingentity != null && livingentity.getY() > this.aquaticEntity.getY()) {
               double dx = livingentity.getX() - this.aquaticEntity.getX();
               double dz = livingentity.getZ() - this.aquaticEntity.getZ();
               double dist = Math.sqrt(dx * dx + dz * dz);
               this.aquaticEntity.setDeltaMovement(this.aquaticEntity.getDeltaMovement().add(dx / dist * 0.02, 0.04, dz / dist * 0.02));
            }

            if (this.operation != Operation.MOVE_TO || this.aquaticEntity.getNavigation().isDone()) {
               this.aquaticEntity.setSpeed(0.0F);
               return;
            }

            double d0 = this.wantedX - this.aquaticEntity.getX();
            double d1 = this.wantedY - this.aquaticEntity.getY();
            double d2 = this.wantedZ - this.aquaticEntity.getZ();
            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            d1 /= d3;
            float f = (float)(Mth.atan2(d2, d0) * 180.0 / (float) Math.PI) - 90.0F;
            this.aquaticEntity.setYRot(this.rotlerp(this.aquaticEntity.getYRot(), f, 90.0F));
            this.aquaticEntity.yBodyRot = this.aquaticEntity.getYRot();
            float f1 = (float)(this.speedModifier * this.aquaticEntity.getAttributeValue(NeoForgeMod.SWIM_SPEED));
            float f2 = Mth.lerp(0.125F, this.aquaticEntity.getSpeed(), f1);
            this.aquaticEntity.setSpeed(f2 * 1.05F);
            this.aquaticEntity
               .setDeltaMovement(this.aquaticEntity.getDeltaMovement().add((double)f2 * d0 * 0.005, (double)f2 * d1 * 0.1, (double)f2 * d2 * 0.005));
         } else {
            super.tick();
         }
      }
   }

   static class GoToWaterGoal extends Goal {
      private final AbstractAquaticEntity mob;
      private double wantedX;
      private double wantedY;
      private double wantedZ;
      private final double speedModifier;
      private final Level level;

      public GoToWaterGoal(AbstractAquaticEntity entity, double speed) {
         this.mob = entity;
         this.speedModifier = speed;
         this.level = entity.level();
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (this.mob.isInWater()) {
            return false;
         } else if (!this.mob.wantsToSwim()) {
            return false;
         } else if (this.mob.getTarget() != null) {
            return false;
         } else {
            Vec3 vec3 = this.getWaterPos();
            if (vec3 == null) {
               return false;
            } else {
               this.wantedX = vec3.x;
               this.wantedY = vec3.y;
               this.wantedZ = vec3.z;
               return true;
            }
         }
      }

      public boolean canContinueToUse() {
         return !this.mob.wantsToSwim() && this.mob.getTarget() != null ? false : !this.mob.getNavigation().isDone();
      }

      public void start() {
         this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
      }

      @Nullable
      private Vec3 getWaterPos() {
         RandomSource random = this.mob.getRandom();
         BlockPos blockpos = this.mob.blockPosition();

         for (int i = 0; i < 10; i++) {
            BlockPos blockpos1 = blockpos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
            if (this.level.getBlockState(blockpos1).is(Blocks.WATER)) {
               return Vec3.atBottomCenterOf(blockpos1);
            }
         }

         return null;
      }
   }

   static class RiseToSurfaceGoal extends Goal {
      private final AbstractAquaticEntity mob;
      private double wantedX;
      private double wantedY;
      private double wantedZ;
      private final double speedModifier;
      private final Level level;

      public RiseToSurfaceGoal(AbstractAquaticEntity entity, double speed) {
         this.mob = entity;
         this.speedModifier = speed;
         this.level = entity.level();
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (this.mob.getTarget() != null) {
            return false;
         } else if (!this.mob.wantsToSurface()) {
            return false;
         } else if (!this.mob.isInWater()) {
            return false;
         } else if (this.level.getBlockState(EntityUtil.getEyeBlock(this.mob)).isAir()) {
            return false;
         } else {
            this.wantedX = this.mob.getX();
            this.wantedY = this.mob.getY() + 1.0;
            this.wantedZ = this.mob.getZ();
            return true;
         }
      }

      public boolean canContinueToUse() {
         return this.mob.getTarget() != null ? false : !this.mob.getNavigation().isDone();
      }

      public void start() {
         this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
      }

      @Nullable
      private Vec3 getWaterPos() {
         RandomSource random = this.mob.getRandom();
         BlockPos blockpos = this.mob.blockPosition();

         for (int i = 0; i < 10; i++) {
            BlockPos blockpos1 = blockpos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
            if (this.level.getBlockState(blockpos1).is(Blocks.WATER)) {
               return Vec3.atBottomCenterOf(blockpos1);
            }
         }

         return null;
      }
   }

   static class SinkFromSurfaceGoal extends Goal {
      private final AbstractAquaticEntity mob;
      private double wantedX;
      private double wantedY;
      private double wantedZ;
      private final double speedModifier;
      private final Level level;

      public SinkFromSurfaceGoal(AbstractAquaticEntity entity, double speed) {
         this.mob = entity;
         this.speedModifier = speed;
         this.level = entity.level();
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (this.mob.getTarget() != null) {
            return false;
         } else if (!this.mob.isInWater()) {
            return false;
         } else if (this.mob.wantsToSurface()) {
            return false;
         } else if (!this.level.getBlockState(this.mob.blockPosition()).isAir()) {
            return false;
         } else if (!this.mob.canFitInWater(this.mob.position())) {
            return false;
         } else {
            this.wantedX = this.mob.getX();
            this.wantedY = this.mob.getY() - 1.0;
            this.wantedZ = this.mob.getZ();
            return true;
         }
      }

      public boolean canContinueToUse() {
         return this.mob.getTarget() != null ? false : !this.mob.getNavigation().isDone();
      }

      public void start() {
         this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
      }

      @Nullable
      private Vec3 getWaterPos() {
         RandomSource random = this.mob.getRandom();
         BlockPos blockpos = this.mob.blockPosition();

         for (int i = 0; i < 10; i++) {
            BlockPos blockpos1 = blockpos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
            if (this.level.getBlockState(blockpos1).is(Blocks.WATER)) {
               return Vec3.atBottomCenterOf(blockpos1);
            }
         }

         return null;
      }
   }
}
