package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedFluids;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class WhiteLatexFluidBlock extends AbstractLatexFluidBlock implements WhiteLatexTransportInterface {
    public WhiteLatexFluidBlock() {
        super(ChangedFluids.WHITE_LATEX, BlockBehaviour.Properties.of().replaceable().strength(100.0F));
    }

    @Override
    public @NotNull LatexCoverState getLatexCoverState(BlockState blockState, BlockPos blockPos) {
        return blockState.getValue(GROUNDED) ? ChangedLatexTypes.WHITE_LATEX.get().sourceCoverState() : ChangedLatexTypes.NONE.get().defaultCoverState();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (LatexType.getEntityLatexType(player) == ChangedLatexTypes.WHITE_LATEX.get()
                && player.getMainHandItem().isEmpty()
                && !WhiteLatexTransportInterface.isEntityInWhiteLatex(player)) {
            if (pos.distSqr(new BlockPos(player.getBlockX(), player.getBlockY(), player.getBlockZ())) > 4.0) {
                return super.useWithoutItem(state, level, pos, player, hitResult);
            }

            WhiteLatexTransportInterface.entityEnterLatex(player, pos);
            return InteractionResult.CONSUME;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);

        if (ChangedLatexTypes.WHITE_LATEX.get().isHostileTo(LatexType.getEntityLatexType(entity))) {
            entity.hurt(ChangedDamageSources.WHITE_LATEX.source(entity.level().registryAccess()), 3.0F);
        }
    }
}
