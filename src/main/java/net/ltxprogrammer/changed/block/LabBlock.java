package net.ltxprogrammer.changed.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class LabBlock extends ChangedBlock {
   public LabBlock(Properties properties) {
      super(properties.requiresCorrectToolForDrops());
   }
}
