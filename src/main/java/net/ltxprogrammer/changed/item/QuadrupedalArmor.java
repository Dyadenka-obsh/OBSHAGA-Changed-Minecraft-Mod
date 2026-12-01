package net.ltxprogrammer.changed.item;

import java.util.Locale;
import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

public class QuadrupedalArmor extends ArmorItem implements ExtendedItemProperties {
   public static boolean useQuadrupedalModel(EquipmentSlot slot) {
      return slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
   }

   public static boolean useInnerQuadrupedalModel(EquipmentSlot slot) {
      return slot == EquipmentSlot.LEGS;
   }

   public static net.minecraft.core.Holder<ArmorMaterial> increaseDurability(final net.minecraft.core.Holder<ArmorMaterial> material) {
      ArmorMaterial base = material.value();
      java.util.Map<Type, Integer> defense = new java.util.EnumMap<>(Type.class);
      for (Type t : Type.values()) {
         defense.put(t, base.getDefense(t) + 2);
      }
      return net.minecraft.core.Holder.direct(new ArmorMaterial(
         defense,
         base.enchantmentValue(),
         base.equipSound(),
         base.repairIngredient(),
         base.layers(),
         base.toughness(),
         base.knockbackResistance()
      ));
   }

   public QuadrupedalArmor(net.minecraft.core.Holder<ArmorMaterial> material, Type slot) {
      super(increaseDurability(material), slot, new Properties());
   }

   public QuadrupedalArmor(net.minecraft.core.Holder<ArmorMaterial> material, Type slot, Properties properties) {
      super(increaseDurability(material), slot, properties);
   }

   public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
      return this.material.is(ArmorMaterials.LEATHER) && this.type.getSlot() == EquipmentSlot.FEET;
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
   public ClothingShape.Legs getExpectedLegShape(ItemStack itemStack) {
      return ClothingShape.Legs.QUADRUPEDAL;
   }

   @Override
   public ClothingShape.Feet getExpectedFeetShape(ItemStack itemStack) {
      return ClothingShape.Feet.QUADRUPEDAL;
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
            "textures/models/quadrupedal_armor/%s_layer_%d%s.png",
            texture,
            useInnerQuadrupedalModel(slot) ? 2 : 1,
            layer.dyeable() ? "" : (this.material.value().layers().size() > 1 ? "_overlay" : "")
         )
      );
   }
}
