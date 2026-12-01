package net.ltxprogrammer.changed.entity.decoration;

import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class LeglessArmorStand extends AbstractArmorStand {
   public LeglessArmorStand(EntityType<? extends LeglessArmorStand> entityType, Level level) {
      super(entityType, level);
   }

   public LeglessArmorStand(Level level, double x, double y, double z) {
      this((EntityType<? extends LeglessArmorStand>)ChangedEntities.LEGLESS_ARMOR_STAND.get(), level);
      this.setPos(x, y, z);
   }

   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ChangedItems.LEGLESS_ARMOR_STAND.get());
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.MER;
   }
}
