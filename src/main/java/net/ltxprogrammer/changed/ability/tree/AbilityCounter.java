package net.ltxprogrammer.changed.ability.tree;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class AbilityCounter {
   public final TransfurVariantInstance<?> variantInstance;
   public final IAbstractChangedEntity entity;
   private final Set<ResourceLocation> enabledFeatures = new HashSet<>();
   private final Map<Holder<Attribute>, Double> baselineAttributes;
   private final Map<Holder<Attribute>, Double> attributeAdders;
   private final Map<AbstractAbility<?>, AbstractAbilityInstance> activeAbilities;
   private final Map<AbilityTree.NodeEffect, AbilityTree.NodeEffectInstance> nodeEffectInstances;

   private static Map<Holder<Attribute>, Double> getBaseAttributeValues(AttributeMap attributeMap) {
      Map<Holder<Attribute>, Double> map = new HashMap<>();
      BuiltInRegistries.ATTRIBUTE.holders().filter(attributeMap::hasAttribute).forEach(attribute -> map.put(attribute, attributeMap.getBaseValue(attribute)));
      return map;
   }

   public AbilityCounter(TransfurVariantInstance<?> variantInstance) {
      this.variantInstance = variantInstance;
      this.entity = IAbstractChangedEntity.forPlayer(variantInstance.getHost());
      this.attributeAdders = getBaseAttributeValues(variantInstance.getHost().getAttributes());
      this.baselineAttributes = Map.copyOf(this.attributeAdders);
      this.activeAbilities = new HashMap<>(variantInstance.abilityInstances);
      this.nodeEffectInstances = new HashMap<>();
      this.attributeAdders.replaceAll((a, v) -> 0.0);
   }

   public Map<Holder<Attribute>, Double> getAttributeAdders() {
      return this.attributeAdders;
   }

   public void addEnabledFeature(ResourceLocation resourceLocation) {
      this.enabledFeatures.add(resourceLocation);
   }

   public void addAttributeMultiplier(Holder<Attribute> attribute, double basePercent) {
      if (this.baselineAttributes.containsKey(attribute)) {
         this.attributeAdders.computeIfPresent(attribute, (attr, current) -> current + this.baselineAttributes.get(attr) * basePercent);
      }
   }

   public void addAttributeAdder(Holder<Attribute> attribute, double value) {
      if (this.baselineAttributes.containsKey(attribute)) {
         this.attributeAdders.computeIfPresent(attribute, (attr, current) -> current + value);
      }
   }

   public AbilityTree.NodeEffectInstance addEffectInstance(AbilityTree.NodeEffect key, Function<IAbstractChangedEntity, AbilityTree.NodeEffectInstance> ctor) {
      return this.nodeEffectInstances.computeIfAbsent(key, ignored -> ctor.apply(this.entity));
   }
}
