package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AccessChestAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.HypnosisAbility;
import net.ltxprogrammer.changed.ability.PuddleAbility;
import net.ltxprogrammer.changed.ability.SelectHairstyleAbility;
import net.ltxprogrammer.changed.ability.SimpleCreateItemAbility;
import net.ltxprogrammer.changed.ability.SirenSingAbility;
import net.ltxprogrammer.changed.ability.SlitherAbility;
import net.ltxprogrammer.changed.ability.SummonSharksAbility;
import net.ltxprogrammer.changed.ability.SwitchGenderAbility;
import net.ltxprogrammer.changed.ability.SwitchHandsAbility;
import net.ltxprogrammer.changed.ability.SwitchTransfurModeAbility;
import net.ltxprogrammer.changed.ability.ToggleNightVisionAbility;
import net.ltxprogrammer.changed.ability.ToggleWaveVisionAbility;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedAbilities {
   public static final DeferredRegister<AbstractAbility<?>> REGISTRY = ChangedRegistry.ABILITY.createDeferred("changed");
   public static final DeferredHolder<AbstractAbility<?>, SwitchTransfurModeAbility> SWITCH_TRANSFUR_MODE = REGISTRY.register(
      "switch_transfur_mode", SwitchTransfurModeAbility::new
   );
   public static final DeferredHolder<AbstractAbility<?>, SimpleCreateItemAbility> CREATE_COBWEB = REGISTRY.register(
      "create_cobweb", () -> new SimpleCreateItemAbility(() -> new ItemStack(Items.COBWEB), 5.0F, 6.0F)
   );
   public static final DeferredHolder<AbstractAbility<?>, SimpleCreateItemAbility> CREATE_INKBALL = REGISTRY.register(
      "create_inkball", () -> new SimpleCreateItemAbility(() -> new ItemStack((ItemLike)ChangedItems.LATEX_INKBALL.get()), 5.0F, 6.0F)
   );
   public static final DeferredHolder<AbstractAbility<?>, SimpleCreateItemAbility> CREATE_HONEYCOMB = REGISTRY.register(
      "create_honeycomb", () -> new SimpleCreateItemAbility(() -> new ItemStack(Items.HONEYCOMB), 5.0F, 6.0F)
   );
   public static final DeferredHolder<AbstractAbility<?>, SwitchHandsAbility> SWITCH_HANDS = REGISTRY.register("switch_hands", SwitchHandsAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, AccessChestAbility> ACCESS_CHEST = REGISTRY.register("access_chest", AccessChestAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, SwitchGenderAbility> SWITCH_GENDER = REGISTRY.register("switch_gender", SwitchGenderAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, SlitherAbility> SLITHER = REGISTRY.register("slither", SlitherAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, SelectHairstyleAbility> SELECT_HAIRSTYLE = REGISTRY.register(
      "select_hairstyle", SelectHairstyleAbility::new
   );
   public static final DeferredHolder<AbstractAbility<?>, SummonSharksAbility> SUMMON_SHARKS = REGISTRY.register("summon_sharks", SummonSharksAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, HypnosisAbility> HYPNOSIS = REGISTRY.register("hypnosis", HypnosisAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, SirenSingAbility> SIREN_SING = REGISTRY.register("siren_sing", SirenSingAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, ToggleNightVisionAbility> TOGGLE_NIGHT_VISION = REGISTRY.register(
      "toggle_night_vision", ToggleNightVisionAbility::new
   );
   public static final DeferredHolder<AbstractAbility<?>, PuddleAbility> PUDDLE = REGISTRY.register("puddle", PuddleAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, GrabEntityAbility> GRAB_ENTITY_ABILITY = REGISTRY.register("grab_entity", GrabEntityAbility::new);
   public static final DeferredHolder<AbstractAbility<?>, ToggleWaveVisionAbility> TOGGLE_WAVE_VISION = REGISTRY.register(
      "toggle_wave_vision", ToggleWaveVisionAbility::new
   );

   public static AbstractAbility<?> getAbility(ResourceLocation location) {
      return ChangedRegistry.ABILITY.getValue(location);
   }
}
