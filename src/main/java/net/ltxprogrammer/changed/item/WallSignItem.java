package net.ltxprogrammer.changed.item;

import java.util.Optional;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.entity.decoration.WallSign;
import net.ltxprogrammer.changed.entity.decoration.WallSignVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class WallSignItem extends Item {
    public Optional<WallSignVariant> getVariant() {
        return ChangedRegistry.WALL_SIGN_VARIANT.get().stream().filter(variant -> variant.getItem() == this).findFirst();
    }

    public WallSignItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos blockpos = context.getClickedPos();
        Direction direction = context.getClickedFace();
        BlockPos blockpos1 = blockpos.relative(direction);
        Player player = context.getPlayer();
        ItemStack itemstack = context.getItemInHand();
        if (player != null && !this.mayPlace(player, direction, itemstack, blockpos1)) {
            return InteractionResult.FAIL;
        } else {
            Level level = context.getLevel();
            return this.getVariant().flatMap(variant -> WallSign.create(level, blockpos1, direction, variant)).map(wallSign -> {
                CustomData entityData = itemstack.get(DataComponents.ENTITY_DATA);
                if (entityData != null) {
                    EntityType.updateCustomEntityTag(level, player, wallSign, entityData);
                }

                if (wallSign.survives()) {
                    if (!level.isClientSide) {
                        wallSign.playPlacementSound();
                        level.gameEvent(player, GameEvent.ENTITY_PLACE, wallSign.position());
                        level.addFreshEntity(wallSign);
                    }

                    itemstack.shrink(1);
                    return InteractionResult.sidedSuccess(level.isClientSide);
                } else {
                    return InteractionResult.CONSUME;
                }
            }).orElse(InteractionResult.FAIL);
        }
    }

    protected boolean mayPlace(Player player, Direction direction, ItemStack itemStack, BlockPos blockPos) {
        return !direction.getAxis().isVertical() && player.mayUseItemAt(blockPos, direction, itemStack);
    }

    public static void fillItemList(Predicate<WallSignVariant> predicate, ItemDisplayParameters parameters, Output output) {
        ChangedRegistry.WALL_SIGN_VARIANT.get().stream().filter(predicate).forEach(variant -> output.accept(variant.getItem()));
    }
}
