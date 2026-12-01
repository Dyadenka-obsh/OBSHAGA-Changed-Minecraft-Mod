package net.ltxprogrammer.changed.fluid;

import java.util.List;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties;
import net.neoforged.neoforge.fluids.FluidType;

@EventBusSubscriber(modid = Changed.MODID)
public abstract class AbstractLatexFluid extends BaseFlowingFluid {
   private final List<Supplier<? extends TransfurVariant<?>>> form;
   private final Supplier<? extends LatexType> gooType;

   protected AbstractLatexFluid(Properties properties, Supplier<? extends LatexType> gooType, List<Supplier<? extends TransfurVariant<?>>> form) {
      super(properties);
      this.gooType = gooType;
      this.form = form;
   }

   public static FluidType.Properties createProperties() {
      return FluidType.Properties.create().density(6000).viscosity(6000).motionScale(-0.014);
   }

   protected boolean isRandomlyTicking() {
      return true;
   }

   public LatexType getLatexType() {
      return this.gooType.get();
   }

   public abstract boolean canEntityStandOn(LivingEntity var1);

   protected LatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
      return LatexAssimilationDecision.fromBlockOrItem(
         (TransfurVariant)((Supplier)Util.getRandom(this.form, target.getRandom())).get(), TransfurContext.hazard(TransfurCause.LATEX_PUDDLE), 5.0F
      );
   }

   @SubscribeEvent
   public static void onEntityTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
         return;
      }
      Level level = livingEntity.level();
      AbstractLatexFluid fluid = null;
      BlockState state = Blocks.AIR.defaultBlockState();
      if (level.getFluidState(livingEntity.blockPosition()).getType() instanceof AbstractLatexFluid fluidFeet) {
         state = level.getBlockState(livingEntity.blockPosition());
         fluid = fluidFeet;
      }

      if (level.getFluidState(EntityUtil.getEyeBlock(livingEntity)).getType() instanceof AbstractLatexFluid fluidHead) {
         state = level.getBlockState(livingEntity.blockPosition());
         fluid = fluidHead;
      }

      if (fluid != null) {
         if (TransfurVariant.getEntityVariant(livingEntity) != null) {
            Vec3 delta = livingEntity.getDeltaMovement();
            livingEntity.resetFallDistance();
            livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().multiply(1.0, delta.y > 0.0 ? 1.1 : 0.5, 1.0));
         } else {
            livingEntity.makeStuckInBlock(state, new Vec3(0.75, 0.75, 0.75));
         }
      }

      if (livingEntity.isAlive() && !livingEntity.isDeadOrDying() && fluid != null) {
         LatexType latexType = LatexType.getEntityLatexType(livingEntity);
         if (latexType == null) {
            ProcessTransfur.progressTransfur(livingEntity, fluid.makeAssimilationDecision(livingEntity));
         } else if (fluid.getLatexType().isHostileTo(latexType)) {
            livingEntity.hurt(ChangedDamageSources.LATEX_FLUID.source(livingEntity.level().registryAccess()), 2.0F);
         }
      }
   }

   private void fizz(LevelAccessor level, BlockPos pos) {
      level.levelEvent(1501, pos, 0);
   }

   protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState blockState, Direction direction, FluidState fluidState) {
      if (direction != Direction.UP) {
         FluidState otherState = level.getFluidState(pos);
         if (this.is(ChangedTags.Fluids.LATEX) && otherState.is(FluidTags.LAVA)) {
            if (blockState.getBlock() instanceof LiquidBlock) {
               level.setBlock(pos, EventHooks.fireFluidPlaceBlockEvent(level, pos, pos, Blocks.SOUL_SOIL.defaultBlockState()), 3);
            }

            this.fizz(level, pos);
            return;
         }
      }

      super.spreadTo(level, pos, blockState, direction, fluidState);
   }
}
