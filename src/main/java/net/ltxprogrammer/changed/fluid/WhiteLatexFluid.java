package net.ltxprogrammer.changed.fluid;

import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedFluids;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.List;

public abstract class WhiteLatexFluid extends AbstractLatexFluid {
    public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(
            ChangedFluids.WHITE_LATEX_FLUID, ChangedFluids.WHITE_LATEX, ChangedFluids.WHITE_LATEX_FLOWING)
            .tickRate(50)
            .levelDecreasePerBlock(9999)
            .explosionResistance(100.0F)
            .bucket(ChangedItems.WHITE_LATEX_BUCKET)
            .block(ChangedBlocks.WHITE_LATEX_FLUID);

    public static FluidType createFluidType() {
        return new FluidType(AbstractLatexFluid.createProperties().descriptionId("white_latex")) {
            @Override
            public boolean canDrownIn(LivingEntity entity) {
                return !ChangedLatexTypes.WHITE_LATEX.get().isFriendlyTo(LatexType.getEntityLatexType(entity));
            }
        };
    }

    public WhiteLatexFluid() {
        super(PROPERTIES, ChangedLatexTypes.WHITE_LATEX, List.of(ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF));
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return ChangedBlocks.WHITE_LATEX_FLUID.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public boolean canEntityStandOn(LivingEntity entity) {
        return this.getLatexType().isFriendlyTo(LatexType.getEntityLatexType(entity));
    }

    public static class Source extends WhiteLatexFluid {
        public Source() {
            super();
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    public static class Flowing extends WhiteLatexFluid {
        public Flowing() {
            super();
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
