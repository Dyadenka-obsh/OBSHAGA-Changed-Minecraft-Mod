package net.ltxprogrammer.changed.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public interface OpenableDoor {
   boolean openDoor(BlockState var1, Level var2, BlockPos var3);

   boolean closeDoor(BlockState var1, Level var2, BlockPos var3);

   boolean isOpen(BlockState var1, Level var2, BlockPos var3);

   AABB getDetectionSize(BlockState var1, Level var2, BlockPos var3);
}
