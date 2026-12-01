package net.ltxprogrammer.changed.item;

import java.util.List;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.Computer;
import net.ltxprogrammer.changed.computers.DiscData;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CompactDisc extends ItemNameBlockItem {
    public static final String TAG_TITLE = "title";
    public static final String TAG_AUTHOR = "author";
    public static final String TAG_DATA = "data";
    public static final String TAG_TRANSLATE = "translate";

    public CompactDisc() {
        super(ChangedBlocks.CD_STACK.get(), new Properties().stacksTo(16));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> hoverText, TooltipFlag tooltipFlag) {
        CompoundTag tag = stack.get(ChangedDataComponents.DISC_DATA.get());
        if (tag != null) {
            String s = DiscData.getName(tag);
            if (!StringUtil.isNullOrEmpty(s)) {
                hoverText.add(Component.translatable("text.changed.compact_disc.title", s).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        BlockState blockstate = level.getBlockState(blockpos);
        if (blockstate.is(ChangedBlocks.COMPUTER.get())) {
            return Computer.tryUseDisk(context.getPlayer(), level, blockpos, blockstate, context.getItemInHand())
                    ? InteractionResult.sidedSuccess(level.isClientSide)
                    : InteractionResult.PASS;
        } else {
            return super.useOn(context);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ChangedDataComponents.DISC_DATA.get()) || stack.has(ChangedDataComponents.DISC_TEXT.get());
    }
}
