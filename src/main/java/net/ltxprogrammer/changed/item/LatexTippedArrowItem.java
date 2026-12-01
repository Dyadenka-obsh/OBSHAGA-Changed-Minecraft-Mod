package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.TagUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = Changed.MODID)
public class LatexTippedArrowItem extends TippedArrowItem implements VariantHoldingBase {
   public static final String FORM_LOCATION = Changed.modResourceStr("form");

   public LatexTippedArrowItem() {
      super(new Properties());
      DispenserBlock.registerProjectileBehavior(this);
   }

   protected static LatexAssimilationDecision<?> makeAssimilationDecision(Arrow arrow, LivingEntity target) {
      TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT
         .getValue(TagUtil.getResourceLocation(arrow.getPersistentData(), FORM_LOCATION));
      return LatexAssimilationDecision.fromBlockOrItem(variant, TransfurContext.hazard(TransfurCause.GRAB_REPLICATE), 8.0F);
   }

   @SubscribeEvent
   public static void onLivingDamaged(LivingDamageEvent.Post event) {
      if (event.getSource().getDirectEntity() instanceof Arrow arrow && arrow.getPersistentData().contains(FORM_LOCATION)) {
         ProcessTransfur.progressTransfur(event.getEntity(), makeAssimilationDecision(arrow, event.getEntity()));
         arrow.remove(RemovalReason.DISCARDED);
      }
   }

   @Override
   public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter, @Nullable ItemStack weapon) {
      Arrow arrow = new Arrow(level, shooter, stack.copyWithCount(1), weapon);
      TagUtil.putResourceLocation(arrow.getPersistentData(), FORM_LOCATION, Syringe.getVariant(stack).getFormId());
      return arrow;
   }

   @Override
   public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
      Arrow arrow = new Arrow(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
      arrow.pickup = Pickup.ALLOWED;
      TagUtil.putResourceLocation(arrow.getPersistentData(), FORM_LOCATION, Syringe.getVariant(stack).getFormId());
      return arrow;
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Syringe.addVariantTooltip(stack, tooltip);
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      return this.getOrCreateDescriptionId();
   }

   @NotNull
   public Rarity getRarity(ItemStack stack) {
      Boolean safe = stack.get(ChangedDataComponents.SAFE);
      if (safe == null) {
         return stack.has(ChangedDataComponents.FORM) ? Rarity.UNCOMMON : Rarity.COMMON;
      } else {
         return safe ? Rarity.RARE : Rarity.UNCOMMON;
      }
   }

   @Override
   public Item getOriginalItem() {
      return Items.ARROW;
   }

   @Override
   public void fillItemList(Predicate<TransfurVariant<?>> predicate, ItemDisplayParameters parameters, Output output) {
      TransfurVariant.getPublicTransfurVariants()
         .filter(predicate)
         .forEach(
            variant -> output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(this), variant.getFormId()), UniversalDist.getLocalPlayer()))
         );
   }
}
