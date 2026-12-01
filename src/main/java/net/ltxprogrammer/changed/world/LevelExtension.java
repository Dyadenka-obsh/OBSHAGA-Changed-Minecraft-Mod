package net.ltxprogrammer.changed.world;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public class LevelExtension {
    public static final LevelExtension INSTANCE = new LevelExtension();

    public void customLevelEvent(LevelAccessor level, @Nullable Player source, int id, BlockPos blockPos, int param) {
    }

    public void customLevelEvent(LevelAccessor level, int id, BlockPos blockPos, int param) {
        this.customLevelEvent(level, null, id, blockPos, param);
    }

    public boolean destroyLatexCover(LevelAccessor level, BlockPos blockPos, boolean doDrops, @Nullable Entity cause) {
        return this.destroyLatexCover(level, blockPos, doDrops, cause, 512);
    }

    public boolean destroyLatexCover(LevelAccessor level, BlockPos blockPos, boolean doDrops, @Nullable Entity cause, int timeToLive) {
        LatexCoverState coverState = LatexCoverState.getAt(level, blockPos);
        if (coverState.isAir()) {
            return false;
        } else {
            if (!coverState.getType().isAir()) {
                this.customLevelEvent(level, 2001, blockPos, ChangedLatexTypes.getLatexCoverStateIDMap().getId(coverState));
                if (doDrops && level instanceof Level realLevel) {
                    LatexType.dropResources(coverState, realLevel, blockPos, cause, ItemStack.EMPTY);
                }
            }

            boolean flag = level instanceof LevelWriter writer
                && LatexCoverState.setAt(writer, blockPos, ((LatexType.None)ChangedLatexTypes.NONE.get()).defaultCoverState(), 3, timeToLive);
            if (flag) {
                level.gameEvent(GameEvent.BLOCK_DESTROY, blockPos, Context.of(cause, level.getBlockState(blockPos)));
            }

            return flag;
        }
    }

    public void setCoversDirty(LevelAccessor level, BlockPos blockPos, LatexCoverState oldState, LatexCoverState newState) {
    }

    public void sendCoverUpdated(LevelAccessor level, BlockPos blockPos, LatexCoverState oldState, LatexCoverState newState, int flags) {
    }

    public void coverUpdated(Level level, BlockPos blockPos, LatexType oldType) {
    }

    public void onLatexCoverStateChange(Level level, BlockPos blockPos, LatexCoverState oldState, LatexCoverState newState) {
    }
}
