package net.ltxprogrammer.changed.item;

import java.util.Locale;
import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import org.jetbrains.annotations.Nullable;

public class AbdomenArmor extends ArmorItem implements ExtendedItemProperties {
   public static boolean useAbdomenModel(EquipmentSlot slot) {
      return slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
   }

   public static boolean useInnerAbdomenModel(EquipmentSlot slot) {
      return slot == EquipmentSlot.FEET;
   }

   public AbdomenArmor(net.minecraft.core.Holder<ArmorMaterial> material, Type slot) {
      super(material, slot, new Properties());
   }

   public AbdomenArmor(net.minecraft.core.Holder<ArmorMaterial> material, Type slot, Properties properties) {
      super(material, slot, properties);
   }

   public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
      return this.material.is(ArmorMaterials.LEATHER) && this.getEquipmentSlot() == EquipmentSlot.FEET;
   }

   @Override
   public void wearTick(ItemStack itemStack, LivingEntity wearer) {
   }

   @Override
   public boolean allowedToWear(ItemStack itemStack, LivingEntity wearer, EquipmentSlot slot) {
      TransfurVariantInstance<?> instance = ProcessTransfur.getPlayerTransfurVariant(EntityUtil.playerOrNull(wearer));
      return instance != null && !instance.shouldApplyAbilities() ? false : ExtendedItemProperties.super.allowedToWear(itemStack, wearer, slot);
   }

   @Override
   @Nullable
   public net.minecraft.resources.ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
      net.minecraft.resources.ResourceLocation matId = this.material.unwrapKey()
         .map(net.minecraft.resources.ResourceKey::location)
         .orElse(net.minecraft.resources.ResourceLocation.withDefaultNamespace("leather"));
      String domain = matId.getNamespace().equals("minecraft") ? "changed" : matId.getNamespace();
      String texture = matId.getPath();

      return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
         domain,
         String.format(
            Locale.ROOT,
            "textures/models/abdomen_armor/%s_layer_%d%s.png",
            texture,
            useInnerAbdomenModel(slot) ? 2 : 1,
            layer.dyeable() ? "" : (this.material.value().layers().size() > 1 ? "_overlay" : "")
         )
      );
   }

   @Override
   public ClothingShape.Legs getExpectedLegShape(ItemStack itemStack) {
      return ClothingShape.Legs.TAIL;
   }

   @Override
   public ClothingShape.Feet getExpectedFeetShape(ItemStack itemStack) {
      return ClothingShape.Feet.TAIL;
   }
}
