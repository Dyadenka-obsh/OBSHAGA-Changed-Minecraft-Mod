package net.ltxprogrammer.changed.fluid;

import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedFluids;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;

public abstract class SkunkGas extends TransfurGas {
    public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(
            ChangedFluids.SKUNK_TRANSFUR_GAS, ChangedFluids.SKUNK_GAS, ChangedFluids.SKUNK_GAS_FLOWING)
            .tickRate(4)
            .levelDecreasePerBlock(1)
            .explosionResistance(100.0F)
            .block(ChangedBlocks.SKUNK_GAS);

    public static FluidType createFluidType() {
        return new GasFluidType(Gas.createProperties().descriptionId("skunk_transfur_gas").rarity(Rarity.RARE));
    }

    protected SkunkGas() {
        super(PROPERTIES, ChangedTransfurVariants.GAS_SKUNK);
    }

    @Override
    public Color3 getColor() {
        return Color3.fromInt(0xb3e53a);
    }

    @Override
    public BlockState createLegacyBlock(FluidState fluidState) {
        return ChangedBlocks.SKUNK_GAS.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
    }

    public static class Flowing extends SkunkGas {
        public Flowing() {
            registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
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

    public static class Source extends SkunkGas {
        public Source() {}

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
}
