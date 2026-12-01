package net.ltxprogrammer.changed.entity.decoration;

import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class BipedArmorStand extends AbstractArmorStand {
   public BipedArmorStand(EntityType<? extends BipedArmorStand> entityType, Level level) {
      super(entityType, level);
   }

   public BipedArmorStand(Level level, double x, double y, double z) {
      this((EntityType<? extends BipedArmorStand>)ChangedEntities.BIPED_ARMOR_STAND.get(), level);
      this.setPos(x, y, z);
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.ANTHRO;
   }

   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ChangedItems.BIPED_ARMOR_STAND.get());
   }
}
