package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedEnchantments;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.function.Supplier;

import static net.ltxprogrammer.changed.block.AbstractDoubleTransfurCrystal.HALF;

public abstract class TransfurCrystalBlock extends BushBlock {
    public static final VoxelShape SHAPE_WHOLE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    public static final MapCodec<TransfurCrystalBlock> CODEC = MapCodec.unit(() -> {
        throw new UnsupportedOperationException("TransfurCrystalBlock cannot be deserialized directly");
    });

    private final Supplier<? extends TransfurVariant<?>> variant;
    private final Supplier<? extends Item> crystal;

    public TransfurCrystalBlock(Supplier<? extends TransfurVariant<?>> variant, Supplier<? extends Item> crystal, Properties properties) {
        super(properties.pushReaction(PushReaction.DESTROY));
        this.variant = variant;
        this.crystal = crystal;
    }

    public TransfurCrystalBlock(Supplier<? extends Item> crystal, Properties properties) {
        super(properties.pushReaction(PushReaction.DESTROY));
        this.variant = null;
        this.crystal = crystal;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE_WHOLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_WHOLE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState otherBlock, BlockGetter level, BlockPos blockPos) {
        return otherBlock.is(ChangedTags.Blocks.GROWS_LATEX_CRYSTALS)
                || AbstractLatexBlock.isSurfaceOfType(LatexCoverGetter.extendDefault(level), blockPos, Direction.DOWN, SupportType.RIGID, ChangedLatexTypes.DARK_LATEX.get());
    }

    @Override
    protected boolean canSurvive(BlockState blockState, LevelReader level, BlockPos blockPos) {
        if (!canSupportRigidBlock(level, blockPos.below())) {
            return false;
        }
        return level.getBlockState(blockPos.below()).is(ChangedTags.Blocks.GROWS_LATEX_CRYSTALS)
                || AbstractLatexBlock.isSurfaceOfType(level, blockPos, Direction.DOWN, SupportType.RIGID, ChangedLatexTypes.DARK_LATEX.get());
    }

    protected LatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
        return LatexAssimilationDecision.fromBlockOrItem(variant.get(), TransfurContext.hazard(TransfurCause.CRYSTAL), 8.3f);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75D, 0.8F));

        if (variant == null) return;

        if (entity instanceof LivingEntity le && !(entity instanceof ChangedEntity)) {
            if (!LevelUtil.isTouchingBlockInteraction(level, pos, state, entity)) {
                return;
            }
            if (entity instanceof Player player && ProcessTransfur.isPlayerTransfurred(player)) {
                return;
            }
            if (!level.isClientSide) {
                ProcessTransfur.progressTransfur(le, this.makeAssimilationDecision(le));
            }
        }
    }

    public boolean shouldDrop(BlockState blockState) {
        return !blockState.getProperties().contains(HALF) || blockState.getValue(HALF) != net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState blockState, LootParams.Builder lootBuilder) {
        if (!shouldDrop(blockState)) {
            return List.of();
        }

        if (ChangedEnchantments.getItemEnchantmentLevel(lootBuilder.getLevel().registryAccess(), Enchantments.SILK_TOUCH, lootBuilder.getParameter(LootContextParams.TOOL)) > 0) {
            return List.of(new ItemStack(this));
        }

        if (this instanceof AbstractDoubleTransfurCrystal) {
            return List.of(new ItemStack(crystal.get(), 2));
        } else {
            return List.of(new ItemStack(crystal.get(), 1));
        }
    }
}
