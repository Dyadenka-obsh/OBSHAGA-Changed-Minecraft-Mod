package net.ltxprogrammer.changed.block;

import java.util.List;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public abstract class AbstractLatexBlock extends Block implements LatexCoveringSource {
    private final Supplier<? extends SpreadingLatexType> latexType;
    private final Supplier<? extends Item> goo;
    private final Cacheable<LatexCoverState> simulatedCoverState;

    public static LatexType getSurfaceType(LevelReader level, BlockPos blockPos, Direction face, SupportType supportType) {
        LatexCoverState coverState = LatexCoverState.getAt(level, blockPos);
        BlockState otherBlockState = level.getBlockState(blockPos.relative(face));
        if (!otherBlockState.isFaceSturdy(level, blockPos.relative(face), face.getOpposite(), supportType)) {
            return ChangedLatexTypes.NONE.get();
        } else if (!coverState.isAir()) {
            return coverState.getType();
        } else {
            return otherBlockState.getBlock() instanceof AbstractLatexBlock block ? block.latexType.get() : ChangedLatexTypes.NONE.get();
        }
    }

    public static LatexType getSurfaceType(LevelReader level, BlockPos blockPos, Direction face) {
        return getSurfaceType(level, blockPos, face, SupportType.FULL);
    }

    public static LatexType getSurfaceType(LatexCoverGetter level, BlockPos blockPos, Direction face, SupportType supportType) {
        LatexCoverState coverState = level.getLatexCover(blockPos);
        BlockState otherBlockState = level.getBlockState(blockPos.relative(face));
        if (!otherBlockState.isFaceSturdy(level, blockPos.relative(face), face.getOpposite(), supportType)) {
            return ChangedLatexTypes.NONE.get();
        } else if (!coverState.isAir()) {
            return coverState.getType();
        } else {
            return otherBlockState.getBlock() instanceof AbstractLatexBlock block ? block.latexType.get() : ChangedLatexTypes.NONE.get();
        }
    }

    public static LatexType getSurfaceType(LatexCoverGetter level, BlockPos blockPos, Direction face) {
        return getSurfaceType(level, blockPos, face, SupportType.FULL);
    }

    public static boolean isSurfaceOfType(LevelReader level, BlockPos blockPos, Direction face, LatexType type) {
        return getSurfaceType(level, blockPos, face, SupportType.FULL) == type;
    }

    public static boolean isSurfaceOfType(LevelReader level, BlockPos blockPos, Direction face, SupportType supportType, LatexType type) {
        return getSurfaceType(level, blockPos, face, supportType) == type;
    }

    public static boolean isSurfaceOfType(LatexCoverGetter level, BlockPos blockPos, Direction face, LatexType type) {
        return getSurfaceType(level, blockPos, face, SupportType.FULL) == type;
    }

    public static boolean isSurfaceOfType(LatexCoverGetter level, BlockPos blockPos, Direction face, SupportType supportType, LatexType type) {
        return getSurfaceType(level, blockPos, face, supportType) == type;
    }

    public AbstractLatexBlock(Properties properties, Supplier<? extends SpreadingLatexType> latexType, Supplier<? extends Item> goo) {
        super(properties);
        this.latexType = latexType;
        this.goo = goo;
        this.simulatedCoverState = Cacheable.of(() -> latexType.get().sourceCoverState().setValue(SpreadingLatexType.DOWN, true));
    }

    public static boolean tryCover(Level level, BlockPos relative, LatexType type) {
        if (!(type instanceof SpreadingLatexType spreadingLatexType)) {
            return false;
        }
        LatexCoverState originalCover = LatexCoverState.getAt(level, relative);
        if (!originalCover.isAir()) {
            return false;
        }
        BlockState old = level.getBlockState(relative);
        if (!old.is(ChangedTags.Blocks.DENY_LATEX_COVER) && !old.isCollisionShapeFullBlock(level, relative)) {
            SpreadingLatexType.CoveringBlockEvent event = new SpreadingLatexType.CoveringBlockEvent(
                spreadingLatexType, old, old, spreadingLatexType.spreadState(level, relative, spreadingLatexType.sourceCoverState()), relative, level
            );
            spreadingLatexType.defaultCoverBehavior(event);
            if (Changed.postModEvent(event)) {
                return false;
            }
            if (event.originalState == event.getPlannedState() && event.plannedCoverState == originalCover) {
                return false;
            }
            level.setBlockAndUpdate(event.blockPos, event.getPlannedState());
            LatexCoverState.setAtAndUpdate(level, event.blockPos, event.plannedCoverState);
            event.getPostProcess().accept(level, event.blockPos);
            return true;
        }
        return false;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    @Override
    public void fallOn(Level level, BlockState blockState, BlockPos blockPos, Entity entity, float fallDistance) {
        if (!this.latexType.get().stepOn(level, blockPos.above(), this.simulatedCoverState.getOrThrow(), blockPos, blockState, entity)) {
            super.fallOn(level, blockState, blockPos, entity, fallDistance);
        }
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (!this.latexType.get().updateEntityAfterFallOn(LatexCoverGetter.extendDefault(level), this, this.simulatedCoverState.getOrThrow(), entity)) {
            super.updateEntityAfterFallOn(level, entity);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!this.latexType.get().stepOn(level, blockPos.above(), this.simulatedCoverState.getOrThrow(), blockPos, blockState, entity)) {
            super.stepOn(level, blockPos, blockState, entity);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState blockState, LootParams.Builder builder) {
        var silkTouch = builder.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, builder.getParameter(LootContextParams.TOOL)) > 0
            ? List.of(new ItemStack(this))
            : List.of(this.goo.get().getDefaultInstance(), this.goo.get().getDefaultInstance(), this.goo.get().getDefaultInstance());
    }
}
