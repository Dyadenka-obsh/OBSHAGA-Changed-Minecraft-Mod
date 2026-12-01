package net.ltxprogrammer.changed.entity.robot;

import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class Roomba extends AbstractRobot {
   protected boolean isRotating = false;

   public Roomba(EntityType<? extends Roomba> p_21368_, Level p_21369_) {
      super(p_21368_, p_21369_);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new AbstractRobot.SeekCharger(this, 0.75));
      this.goalSelector.addGoal(2, new Roomba.WanderGoal(this));
      this.goalSelector.addGoal(3, new Roomba.RotateToNextAxisGoal(this, 6.0F));
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.15);
   }

   @Override
   public ItemStack getDropItem() {
      return new ItemStack((ItemLike)ChangedItems.ROOMBA.get());
   }

   protected void playStepSound(BlockPos p_20135_, BlockState p_20136_) {
   }

   @Override
   public boolean isAffectedByWater() {
      return true;
   }

   public void push(Entity entity) {
      if (this.onGround() && !(entity instanceof Roomba)) {
         entity.setDeltaMovement(entity.getDeltaMovement().add(this.getDeltaMovement()));
      } else {
         super.push(entity);
      }
   }

   public boolean canBeCollidedWith() {
      return !this.onGround() ? super.canBeCollidedWith() : this.isAlive();
   }

   @Override
   public SoundEvent getRunningSound() {
      return (SoundEvent)ChangedSounds.ROOMBA_AMBIENT.get();
   }

   @Override
   public int getRunningSoundDuration() {
      return 100;
   }

   @Override
   public float getMaxDamage() {
      return 40.0F;
   }

   @Override
   public ChargerType getChargerType() {
      return ChargerType.ROOMBA;
   }

   public double distanceFromBlock(BlockPos pos) {
      Vec3 blockPos = new Vec3((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
      return blockPos.distanceTo(this.position());
   }

   public boolean shouldConsiderBlock(BlockPos pos) {
      double dist = this.distanceFromBlock(pos) - 0.5;
      double bbWidthAdj = (double)this.getBbWidth();
      return dist < bbWidthAdj;
   }

   public BlockPos getFrontPos() {
      Vec3 angle = this.getForward();
      BlockPos pos = this.blockPosition().relative(Direction.getNearest(angle.x, angle.y, angle.z));
      return this.shouldConsiderBlock(pos) ? pos : this.blockPosition();
   }

   public BlockPos getRightPos() {
      Vec3 angle = this.getForward();
      BlockPos pos = this.blockPosition().relative(Direction.getNearest(angle.x, angle.y, angle.z).getClockWise());
      return this.shouldConsiderBlock(pos) ? pos : this.blockPosition();
   }

   public BlockPos getLeftPos() {
      Vec3 angle = this.getForward();
      BlockPos pos = this.blockPosition().relative(Direction.getNearest(angle.x, angle.y, angle.z).getCounterClockWise());
      return this.shouldConsiderBlock(pos) ? pos : this.blockPosition();
   }

   public BlockPos getBackPos() {
      Vec3 angle = this.getForward();
      BlockPos pos = this.blockPosition().relative(Direction.getNearest(angle.x, angle.y, angle.z).getOpposite());
      return this.shouldConsiderBlock(pos) ? pos : this.blockPosition();
   }

   public boolean canVisitBlock(BlockPos pos) {
      return this.level().getBlockState(pos).getCollisionShape(this.level(), pos, CollisionContext.of(this)).isEmpty();
   }

   @Override
   public void tick() {
      this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
      super.tick();
      this.setYBodyRot(this.getYRot());
      this.setYHeadRot(this.getYRot());
      this.yBodyRotO = this.yRotO;
      this.yHeadRotO = this.yRotO;
   }

   public static class RotateToNextAxisGoal extends Goal {
      public final Roomba robot;
      public final float rotateSpeed;
      private float startYRot = 0.0F;
      private float goalYRot = 0.0F;
      private boolean positiveDir;

      public RotateToNextAxisGoal(Roomba robot, float rotateSpeed) {
         this.robot = robot;
         this.rotateSpeed = rotateSpeed;
      }

      public boolean shouldRotateClockwise() {
         return this.startYRot < this.goalYRot;
      }

      public boolean canUse() {
         return !this.robot.canVisitBlock(this.robot.getFrontPos()) && !this.robot.isLowBattery();
      }

      public boolean canContinueToUse() {
         return this.positiveDir == this.shouldRotateClockwise() && this.startYRot != this.goalYRot && !this.robot.isLowBattery();
      }

      public void start() {
         super.start();
         this.startYRot = Mth.positiveModulo(this.robot.getYRot(), 360.0F);
         boolean right = this.robot.canVisitBlock(this.robot.getRightPos());
         boolean left = this.robot.canVisitBlock(this.robot.getLeftPos());
         if (right && left) {
            this.goalYRot = this.startYRot + (this.robot.random.nextBoolean() ? 90.0F : -90.0F);
         } else if (right) {
            this.goalYRot = this.startYRot + 90.0F;
         } else if (left) {
            this.goalYRot = this.startYRot - 90.0F;
         } else if (this.robot.canVisitBlock(this.robot.getBackPos())) {
            this.goalYRot = this.startYRot + 180.0F;
         } else {
            this.goalYRot = this.startYRot + 90.0F;
         }

         this.goalYRot = this.robot.roundYRotToAxis(this.goalYRot);
         this.positiveDir = this.shouldRotateClockwise();
         this.robot.isRotating = true;
      }

      public void tick() {
         super.tick();
         if (this.shouldRotateClockwise()) {
            this.startYRot = this.startYRot + this.rotateSpeed;
         } else {
            this.startYRot = this.startYRot - this.rotateSpeed;
         }

         this.robot.setYRot(this.startYRot % 360.0F);
      }

      public void stop() {
         super.stop();
         this.robot.setYRot(this.goalYRot % 360.0F);
         this.robot.isRotating = false;
      }
   }

   public static class WanderGoal extends Goal {
      public final Roomba robot;

      public WanderGoal(Roomba robot) {
         this.robot = robot;
      }

      public boolean canUse() {
         return this.robot.canVisitBlock(this.robot.getFrontPos()) && !this.robot.isRotating && !this.robot.isLowBattery();
      }

      public void tick() {
         super.tick();
         this.robot.setYRot(this.robot.roundYRotToAxis(this.robot.getYRot()));
         Vec3 travelForward = this.robot.getForward().multiply(1.0, 0.0, 1.0).normalize();
         float speed = this.robot.getSpeed();
         this.robot.move(MoverType.SELF, travelForward.multiply((double)speed, (double)speed, (double)speed));
      }
   }
}
