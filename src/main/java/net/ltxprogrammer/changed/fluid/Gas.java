package net.ltxprogrammer.changed.fluid;

import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public abstract class Gas extends BaseFlowingFluid {
    protected Gas(Properties properties) {
        super(properties);
    }

    @NotNull
    public static FluidType.Properties createProperties() {
        return FluidType.Properties.create()
            .density(200)
            .viscosity(200)
            .motionScale(0.0)
            .fallDistanceModifier(1.0F)
            .canDrown(false)
            .canPushEntity(false)
            .canSwim(false);
    }

    public abstract Color3 getColor();

    @Override
    public float getOwnHeight(FluidState state) {
        return Mth.map(super.getOwnHeight(state), 0.0F, 1.0F, 0.65F, 1.0F);
    }

    @Override
    protected FluidState getNewLiquid(Level level, BlockPos pos, BlockState state) {
        int maxNeighborAmount = 0;
        int sourceNeighbors = 0;

        for (Direction direction : Plane.HORIZONTAL) {
            BlockPos blockpos = pos.relative(direction);
            BlockState blockstate = level.getBlockState(blockpos);
            FluidState fluidstate = blockstate.getFluidState();
            if (fluidstate.getType().isSame(this) && this.canPassThroughWall(direction, level, pos, state, blockpos, blockstate)) {
                if (fluidstate.isSource() && EventHooks.canCreateFluidSource(level, blockpos, blockstate)) {
                    sourceNeighbors++;
                }

                maxNeighborAmount = Math.max(maxNeighborAmount, fluidstate.getAmount());
            }
        }

        if (sourceNeighbors >= 2) {
            BlockState surfaceBlockState = level.getBlockState(pos.below());
            FluidState surfaceFluidState = surfaceBlockState.getFluidState();
            if (surfaceBlockState.isSolid() || this.isSourceBlockOfThisType(surfaceFluidState)) {
                return this.getSource(false);
            }
        }

        BlockPos abovePos = pos.above();
        BlockState aboveBlockState = level.getBlockState(abovePos);
        FluidState aboveFluidState = aboveBlockState.getFluidState();
        if (!aboveFluidState.isEmpty() && aboveFluidState.getType().isSame(this) && this.canPassThroughWall(Direction.UP, level, pos, state, abovePos, aboveBlockState)) {
            return this.getFlowing(Math.min(aboveFluidState.getAmount(), 7), false);
        } else {
            int k = maxNeighborAmount - this.getDropOff(level);
            return k <= 0 ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(k, false);
        }
    }

    @Override
    protected boolean isWaterHole(BlockGetter level, Fluid fluid, BlockPos pos, BlockState state, BlockPos otherPos, BlockState otherState) {
        return false;
    }

    @Override
    protected boolean canSpreadTo(
        BlockGetter level, BlockPos pos, BlockState state, Direction direction, BlockPos otherPos, BlockState otherState, FluidState otherFluidState, Fluid fluid
    ) {
        return super.canSpreadTo(level, pos, state, direction, otherPos, otherState, otherFluidState, fluid)
            && !otherState.is(ChangedBlocks.FRESH_AIR.get())
            && (otherState.is(Blocks.AIR) || otherState.is(Blocks.CAVE_AIR))
            && (otherFluidState.isEmpty() || otherFluidState.is(this));
    }

    @Override
    public void animateTick(Level level, BlockPos blockPos, FluidState state, RandomSource random) {
        super.animateTick(level, blockPos, state, random);
        float fluidLevel = (float) state.getAmount() / 8.0F;
        if (random.nextFloat() < 0.1F * fluidLevel) {
            Color3 color = this.getColor().lerp(0.2F + random.nextFloat() * 0.2F, Color3.fromInt(12566463));
            float x = (float) blockPos.getX();
            float y = (float) blockPos.getY();
            float z = (float) blockPos.getZ();
            float dx = random.nextFloat();
            float dy = random.nextFloat() * fluidLevel;
            float dz = random.nextFloat();
            level.addParticle(
                new DustParticleOptions(new Vector3f(color.red(), color.green(), color.blue()), 1.0F),
                (double) (x + dx),
                (double) (y + dy),
                (double) (z + dz),
                0.0,
                0.0,
                0.0
            );
        }
    }

    public static class GasFluidType extends FluidType {
        public GasFluidType(FluidType.Properties properties) {
            super(properties);
        }
    }
}
