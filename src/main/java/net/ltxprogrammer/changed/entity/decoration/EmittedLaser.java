package net.ltxprogrammer.changed.entity.decoration;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.block.LaserEmitterBlock;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.item.LaserReactiveItem;
import net.ltxprogrammer.changed.util.ItemUtil;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class EmittedLaser extends Entity {
   public static final EntityDataAccessor<BlockPos> DATA_EMITTER_POS_ID = SynchedEntityData.defineId(EmittedLaser.class, EntityDataSerializers.BLOCK_POS);
   public static final EntityDataAccessor<Direction> DATA_DIRECTION_ID = SynchedEntityData.defineId(EmittedLaser.class, EntityDataSerializers.DIRECTION);
   public static final EntityDataAccessor<Float> DATA_LENGTH_ID = SynchedEntityData.defineId(EmittedLaser.class, EntityDataSerializers.FLOAT);
   public static final int MAX_DISTANCE = 24;
   public static final int SUBSTEP_PRECISION = 16;

   public EmittedLaser(EntityType<? extends EmittedLaser> type, Level level) {
      super(type, level);
      this.noPhysics = true;
   }

   @NotNull
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   protected static float traceVoxelShape(VoxelShape shape, Direction travelDirection, float radius) {
      int stepX = travelDirection.getStepX();
      int stepY = travelDirection.getStepY();
      int stepZ = travelDirection.getStepZ();
      AABB checkAABB = new AABB(
            0.5 + 0.5 * (double)stepX,
            0.5 + 0.5 * (double)stepY,
            0.5 + 0.5 * (double)stepZ,
            0.5 + -0.5 * (double)stepX,
            0.5 + -0.5 * (double)stepY,
            0.5 + -0.5 * (double)stepZ
         )
         .inflate((double)((float)(stepY + stepZ) * radius), (double)((float)(stepX + stepZ) * radius), (double)((float)(stepX + stepY) * radius));
      int traceSubstep = 16;

      for (float stepSize = 0.0625F;
         traceSubstep > 0 && Shapes.joinIsNotEmpty(shape, Shapes.create(checkAABB), BooleanOp.AND);
         checkAABB = checkAABB.contract((double)((float)stepX * 0.0625F), (double)((float)stepY * 0.0625F), (double)((float)stepZ * 0.0625F))
      ) {
         traceSubstep--;
      }

      return traceSubstep == 16 ? 1.0F : (float)traceSubstep * 0.0625F;
   }

   protected float traceLevel(Level level, BlockPos emitterPos, Direction travelDirection, float radius) {
      int traceDistance = 0;
      float accum = 0.0F;

      for (MutableBlockPos mutableBlockPos = emitterPos.mutable(); traceDistance < 24; accum++) {
         traceDistance++;
         mutableBlockPos.move(travelDirection);
         BlockState blockState = level.getBlockState(mutableBlockPos);
         if (!blockState.isAir() && !blockState.is(ChangedTags.Blocks.LASER_TRANSLUCENT)) {
            VoxelShape collision = blockState.getCollisionShape(level, mutableBlockPos, CollisionContext.of(this));
            float subStep = traceVoxelShape(collision, travelDirection, radius);
            if (subStep < 1.0F) {
               accum += subStep;
               break;
            }
         }

         FluidState fluidState = blockState.getFluidState();
         if (!fluidState.isEmpty() && !fluidState.is(ChangedTags.Fluids.LASER_TRANSLUCENT)) {
            VoxelShape collision = fluidState.getShape(level, mutableBlockPos);
            float subStep = traceVoxelShape(collision, travelDirection, radius);
            if (subStep < 1.0F) {
               accum += subStep;
               break;
            }
         }
      }

      return accum;
   }

   public static Optional<EmittedLaser> create(Level level, BlockPos emitterPos, Direction travelDirection) {
      if (level.isClientSide) {
         return Optional.empty();
      } else {
         List<EmittedLaser> beams = level.getEntities(
            EntityTypeTest.forClass(EmittedLaser.class),
            new AABB(emitterPos.relative(travelDirection)),
            beam -> beam.getEmitterPos().equals(emitterPos) && beam.getDirection() == travelDirection
         );
         if (!beams.isEmpty()) {
            return Optional.empty();
         } else {
            EmittedLaser laser = new EmittedLaser((EntityType<? extends EmittedLaser>)ChangedEntities.EMITTED_LASER.get(), level);
            float length = laser.traceLevel(level, emitterPos, travelDirection, laser.getBeamRadius());
            if (length <= 0.0F) {
               return Optional.empty();
            } else {
               laser.entityData.set(DATA_EMITTER_POS_ID, emitterPos);
               laser.entityData.set(DATA_DIRECTION_ID, travelDirection);
               laser.entityData.set(DATA_LENGTH_ID, length);
               laser.setPos(laser.getBeamStart());
               return Optional.of(laser);
            }
         }
      }
   }

   public void checkShapeAndApplyEffects() {
      if (!this.level().isClientSide) {
         BlockState emitterState = this.level().getBlockState(this.getEmitterPos());
         if (emitterState.is((Block)ChangedBlocks.LASER_EMITTER.get()) && (Boolean)emitterState.getValue(LaserEmitterBlock.POWERED)) {
            float length = this.traceLevel(this.level(), this.getEmitterPos(), this.getDirection(), this.getBeamRadius());
            this.entityData.set(DATA_LENGTH_ID, length);
            this.reapplyPosition();
            if (!(length <= 0.0F)) {
               ObjectArrayList<LivingEntity> entities = new ObjectArrayList(0);
               this.level().getEntities(EntityTypeTest.forClass(LivingEntity.class), this.getBoundingBox(), Objects::nonNull, entities);
               BlockPos emitterPos = (BlockPos)this.entityData.get(DATA_EMITTER_POS_ID);
               entities.sort(
                  Comparator.comparingDouble(
                     leftEntity -> leftEntity.distanceToSqr((double)emitterPos.getX(), (double)emitterPos.getY(), (double)emitterPos.getZ())
                  )
               );
               if (!entities.isEmpty()) {
                  LivingEntity effectedEntity = (LivingEntity)entities.get(0);
                  ItemUtil.getWearingItems(effectedEntity, (Predicate<ItemStack>)(itemStack -> itemStack.getItem() instanceof LaserReactiveItem))
                     .forEach(
                        slottedItem -> ((LaserReactiveItem)slottedItem.itemStack().getItem())
                              .tickLaserExposure(effectedEntity, slottedItem.itemStack(), 11.0F)
                     );
               }
            }
         } else {
            this.discard();
         }
      }
   }

   public void tick() {
      super.tick();
      this.setPos(this.getBeamStart());
      if (this.tickCount % 5 == 0) {
         this.checkShapeAndApplyEffects();
      }
   }

   public Vec3 getDeltaMovement() {
      return Vec3.ZERO;
   }

   protected float getEyeHeight(Pose pose, EntityDimensions entityDimensions) {
      return 0.0F;
   }

   public boolean skipAttackInteraction(Entity entity) {
      return true;
   }

   @NotNull
   protected AABB makeBoundingBox() {
      float length = this.getLength();
      float radius = this.getBeamRadius();
      BlockPos emittedPos = this.getEmitterPos();
      Direction direction = this.getDirection();
      Vec3 emitterStart = new Vec3(
         (double)emittedPos.getX() + 0.5 + 0.5 * (double)direction.getStepX(),
         (double)emittedPos.getY() + 0.5 + 0.5 * (double)direction.getStepY(),
         (double)emittedPos.getZ() + 0.5 + 0.5 * (double)direction.getStepZ()
      );
      Vec3 emitterEnd = emitterStart.add(
         (double)((float)direction.getStepX() * length), (double)((float)direction.getStepY() * length), (double)((float)direction.getStepZ() * length)
      );
      return new AABB(emitterStart, emitterEnd)
         .inflate(
            (double)((float)(direction.getStepY() + direction.getStepZ()) * radius),
            (double)((float)(direction.getStepX() + direction.getStepZ()) * radius),
            (double)((float)(direction.getStepX() + direction.getStepY()) * radius)
         );
   }

   protected void reapplyPosition() {
      this.setPos(this.getBeamStart());
   }

   public Vec3 getBeamStart() {
      BlockPos emittedPos = this.getEmitterPos();
      Direction direction = this.getDirection();
      return new Vec3(
         (double)emittedPos.getX() + 0.5 + 0.5 * (double)direction.getStepX(),
         (double)emittedPos.getY() + 0.5 + 0.5 * (double)direction.getStepY(),
         (double)emittedPos.getZ() + 0.5 + 0.5 * (double)direction.getStepZ()
      );
   }

   public Vec3 getBeamEnd() {
      float length = this.getLength();
      Direction direction = this.getDirection();
      return this.getBeamStart()
         .add(
            (double)((float)direction.getStepX() * length), (double)((float)direction.getStepY() * length), (double)((float)direction.getStepZ() * length)
         );
   }

   public float getBeamRadius() {
      return 0.125F;
   }

   public BlockPos getEmitterPos() {
      return (BlockPos)this.entityData.get(DATA_EMITTER_POS_ID);
   }

   @NotNull
   public Direction getDirection() {
      return (Direction)this.entityData.get(DATA_DIRECTION_ID);
   }

   public float getLength() {
      return (Float)this.entityData.get(DATA_LENGTH_ID);
   }

   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(DATA_EMITTER_POS_ID, BlockPos.ZERO);
      builder.define(DATA_DIRECTION_ID, Direction.NORTH);
      builder.define(DATA_LENGTH_ID, 0.0F);
   }

   public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
      if (accessor.equals(DATA_DIRECTION_ID) || accessor.equals(DATA_LENGTH_ID) || accessor.equals(DATA_EMITTER_POS_ID)) {
         this.reapplyPosition();
      }
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
      if (tag.contains("emitterPos")) {
         this.entityData.set(DATA_EMITTER_POS_ID, TagUtil.getBlockPos(tag, "emitterPos"));
      }

      this.entityData.set(DATA_DIRECTION_ID, Objects.requireNonNullElse(Direction.byName(tag.getString("beamDirection")), Direction.NORTH));
      this.entityData.set(DATA_LENGTH_ID, tag.getFloat("beamLength"));
   }

   protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
      TagUtil.putBlockPos(tag, "emitterPos", (BlockPos)this.entityData.get(DATA_EMITTER_POS_ID));
      tag.putString("beamDirection", ((Direction)this.entityData.get(DATA_DIRECTION_ID)).getSerializedName());
      tag.putFloat("beamLength", (Float)this.entityData.get(DATA_LENGTH_ID));
   }
}
