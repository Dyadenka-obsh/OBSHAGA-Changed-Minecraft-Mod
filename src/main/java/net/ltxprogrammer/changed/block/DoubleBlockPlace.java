package net.ltxprogrammer.changed.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public interface DoubleBlockPlace {
   void placeAt(LevelAccessor var1, BlockState var2, BlockPos var3, int var4);
}
