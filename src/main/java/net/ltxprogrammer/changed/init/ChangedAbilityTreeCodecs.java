package net.ltxprogrammer.changed.init;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.ability.tree.AbilityTree;
import net.ltxprogrammer.changed.ability.tree.AttributeModifierNodeEffect;
import net.ltxprogrammer.changed.ability.tree.CreateItemAbilityNodeEffect;
import net.ltxprogrammer.changed.ability.tree.GroupNodeEffect;
import net.ltxprogrammer.changed.ability.tree.MobEffectNodeEffect;
import net.ltxprogrammer.changed.ability.tree.ToggleGroupNodeEffect;
import net.ltxprogrammer.changed.ability.tree.condition.AbstractCondition;
import net.ltxprogrammer.changed.ability.tree.condition.AllCondition;
import net.ltxprogrammer.changed.ability.tree.condition.AnyCondition;
import net.ltxprogrammer.changed.ability.tree.condition.InFluidCondition;
import net.ltxprogrammer.changed.ability.tree.condition.LightExposureCondition;
import net.ltxprogrammer.changed.ability.tree.condition.NoneCondition;
import net.ltxprogrammer.changed.ability.tree.condition.NthTickCondition;
import net.ltxprogrammer.changed.ability.tree.condition.StandingOnCondition;
import net.ltxprogrammer.changed.ability.tree.condition.TrueCondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedAbilityTreeCodecs {
   public static final DeferredRegister<MapCodec<? extends AbilityTree.NodeEffect>> NODE_EFFECT_REGISTRY = ChangedRegistry.ABILITY_NODE_EFFECTS
      .createDeferred("changed");
   public static final DeferredHolder<MapCodec<? extends AbilityTree.NodeEffect>, MapCodec<GroupNodeEffect>> GROUP_EFFECT = NODE_EFFECT_REGISTRY.register(
      "group", () -> GroupNodeEffect.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbilityTree.NodeEffect>, MapCodec<ToggleGroupNodeEffect>> TOGGLE_GROUP_EFFECT = NODE_EFFECT_REGISTRY.register(
      "active/toggle_group", () -> ToggleGroupNodeEffect.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbilityTree.NodeEffect>, MapCodec<AttributeModifierNodeEffect>> ATTRIBUTE_MODIFIER_EFFECT = NODE_EFFECT_REGISTRY.register(
      "attribute_modifier", () -> AttributeModifierNodeEffect.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbilityTree.NodeEffect>, MapCodec<MobEffectNodeEffect>> MOB_EFFECT_EFFECT = NODE_EFFECT_REGISTRY.register(
      "mob_effect", () -> MobEffectNodeEffect.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbilityTree.NodeEffect>, MapCodec<CreateItemAbilityNodeEffect>> CREATE_ITEM_ABILITY_EFFECT = NODE_EFFECT_REGISTRY.register(
      "active/create_item_effect", () -> CreateItemAbilityNodeEffect.CODEC
   );
   public static final DeferredRegister<MapCodec<? extends AbstractCondition>> EFFECT_CONDITION_REGISTRY = ChangedRegistry.ABILITY_EFFECT_CONDITIONS
      .createDeferred("changed");
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<TrueCondition>> TRUE_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "true", () -> TrueCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<AllCondition>> ALL_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "all", () -> AllCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<AnyCondition>> ANY_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "any", () -> AnyCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<NoneCondition>> NONE_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "none", () -> NoneCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<NthTickCondition>> NTH_TICK_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "nth_tick", () -> NthTickCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<StandingOnCondition>> STANDING_ON_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "standing_on", () -> StandingOnCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<InFluidCondition>> IN_FLUID_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "in_fluid", () -> InFluidCondition.CODEC
   );
   public static final DeferredHolder<MapCodec<? extends AbstractCondition>, MapCodec<LightExposureCondition>> LIGHT_EXPOSURE_CONDITION = EFFECT_CONDITION_REGISTRY.register(
      "light_exposure", () -> LightExposureCondition.CODEC
   );
}
