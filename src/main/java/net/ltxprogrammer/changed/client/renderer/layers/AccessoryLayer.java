package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.client.renderer.accessory.AccessoryRenderer;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class AccessoryLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> implements FirstPersonLayer<T> {
   private static final Map<ItemLike, Cacheable<AccessoryRenderer>> RENDERERS = new HashMap<>();
   private static final List<Set<ItemLike>> RENDERER_ORDER = new ArrayList<>();
   private static final Cacheable<Function<ItemLike, Integer>> renderOrderCache = Cacheable.of(() -> Util.memoize(itemLike -> {
         for (int i = 0; i < RENDERER_ORDER.size(); i++) {
            if (RENDERER_ORDER.get(i).contains(itemLike)) {
               return i;
            }
         }

         return RENDERER_ORDER.size();
      }));
   private final RenderLayerParent<T, M> parent;

   public static void registerRenderer(ItemLike item, Supplier<AccessoryRenderer> renderer) {
      RENDERERS.put(item, Cacheable.of(renderer));
   }

   public static void registerItemRenderOrder(Collection<ItemLike> items, AccessoryLayer.RenderOrder order, ItemLike referenceItem) {
      int referenceSet = -1;

      for (int i = 0; i < RENDERER_ORDER.size(); i++) {
         if (RENDERER_ORDER.get(i).contains(referenceItem)) {
            referenceSet = i;
         }
      }

      if (referenceSet == -1) {
         RENDERER_ORDER.add(new HashSet<>(Collections.singleton(referenceItem)));
         referenceSet = RENDERER_ORDER.size() - 1;
      }

      switch (order) {
         case SAME:
            RENDERER_ORDER.get(referenceSet).addAll(items);
            break;
         case ABOVE:
            if (referenceSet == RENDERER_ORDER.size() - 1) {
               RENDERER_ORDER.add(new HashSet<>());
            }

            RENDERER_ORDER.get(referenceSet + 1).addAll(items);
            break;
         case BELOW:
            if (referenceSet == 0) {
               RENDERER_ORDER.add(0, new HashSet<>());
               referenceSet++;
            }

            RENDERER_ORDER.get(referenceSet - 1).addAll(items);
      }

      renderOrderCache.clear();
   }

   public static void registerItemRenderOrder(ItemLike item, AccessoryLayer.RenderOrder order, ItemLike referenceItem) {
      registerItemRenderOrder(Collections.singleton(item), order, referenceItem);
   }

   public static Optional<AccessoryRenderer> getRenderer(ItemLike item) {
      return Optional.ofNullable(RENDERERS.get(item)).map(Supplier::get);
   }

   public AccessoryLayer(RenderLayerParent<T, M> parent) {
      super(parent);
      this.parent = parent;
   }

   private int findOrderedItemIndex(ItemLike item) {
      return renderOrderCache.get().apply(item);
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource buffers,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      Predicate<AccessorySlotType> slotTypePredicate = AccessoryEntities.INSTANCE.canEntityTypeUseSlot(AccessoryEntities.getApparentEntityType(entity));
      AccessorySlots.getForEntity(entity)
         .ifPresent(
            slots -> slots.getSlotTypes()
                  .map(slotType -> {
                     ItemStack stack = slots.getItem(slotType).orElse(ItemStack.EMPTY);
                     if (stack.isEmpty()) {
                        return null;
                     } else if (!RENDERERS.containsKey(stack.getItem())) {
                        return null;
                     } else {
                        return slotTypePredicate.test(slotType) && slotType.canHoldItem(stack, entity)
                           ? new AccessorySlotContext(entity, slotType, stack)
                           : null;
                     }
                  })
                  .filter(Objects::nonNull)
                  .sorted((leftSlotContext, rightSlotContext) -> {
                     int slotLeft = this.findOrderedItemIndex(leftSlotContext.stack().getItem());
                     int slotRight = this.findOrderedItemIndex(rightSlotContext.stack().getItem());
                     return Integer.compare(slotLeft, slotRight);
                  })
                  .forEach(
                     slotContext -> RENDERERS.get(slotContext.stack().getItem())
                           .get()
                           .render(
                              (AccessorySlotContext<T>)slotContext,
                              poseStack,
                              this.parent,
                              buffers,
                              packedLight,
                              limbSwing,
                              limbSwingAmount,
                              partialTicks,
                              ageInTicks,
                              netHeadYaw,
                              headPitch
                           )
                  )
         );
   }

   @Override
   public void renderFirstPersonOnArms(
      PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity, HumanoidArm arm, PartPose armPose, float partialTick
   ) {
      Predicate<AccessorySlotType> slotTypePredicate = AccessoryEntities.INSTANCE.canEntityTypeUseSlot(AccessoryEntities.getApparentEntityType(entity));
      AccessorySlots.getForEntity(entity)
         .ifPresent(
            slots -> slots.getSlotTypes()
                  .map(slotType -> {
                     ItemStack stack = slots.getItem(slotType).orElse(ItemStack.EMPTY);
                     if (stack.isEmpty()) {
                        return null;
                     } else if (!RENDERERS.containsKey(stack.getItem())) {
                        return null;
                     } else {
                        return slotTypePredicate.test(slotType) && slotType.canHoldItem(stack, entity)
                           ? new AccessorySlotContext(entity, slotType, stack)
                           : null;
                     }
                  })
                  .filter(Objects::nonNull)
                  .sorted((leftSlotContext, rightSlotContext) -> {
                     int slotLeft = this.findOrderedItemIndex(leftSlotContext.stack().getItem());
                     int slotRight = this.findOrderedItemIndex(rightSlotContext.stack().getItem());
                     return Integer.compare(slotLeft, slotRight);
                  })
                  .forEach(
                     slotContext -> RENDERERS.get(slotContext.stack().getItem())
                           .get()
                           .renderFirstPersonOnArms(
                              (AccessorySlotContext<T>)slotContext, poseStack, this.parent, buffers, packedLight, arm, armPose, partialTick
                           )
                  )
         );
   }

   public static enum RenderOrder {
      BELOW,
      SAME,
      ABOVE;
   }
}
