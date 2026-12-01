package net.ltxprogrammer.changed.item;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class FluidCanister extends BlockItem {
   @Nullable
   private final Supplier<? extends Fluid> fluid;

   public FluidCanister(Block block, Properties properties, @Nullable Supplier<? extends Fluid> fluid) {
      super(block, properties);
      this.fluid = fluid;
   }

   @Nullable
   public Fluid getFluid() {
      return this.fluid == null ? null : this.fluid.get();
   }
}
