package net.ltxprogrammer.changed.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.client.gui.AbstractRadialScreen;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;

public class AbilityColors {
   public static final int DEFAULT = -1;
   private final Map<ResourceLocation, AbilityColor> abilityColors = new HashMap<>();

   public static AbstractRadialScreen.ColorScheme getAbilityColors(AbstractAbilityInstance abilityInstance) {
      return AbstractRadialScreen.getColors(abilityInstance.entity.getTransfurVariantInstance()).setForegroundToBright();
   }

   public static AbilityColors createDefault() {
      AbilityColors colors = new AbilityColors();
      colors.register((abilityInstance, layer) -> {
         AbstractRadialScreen.ColorScheme scheme = getAbilityColors(abilityInstance);

         return Optional.of(switch (layer) {
            case 0 -> scheme.foreground().toInt();
            default -> -1;
         });
      }, ChangedRegistry.ABILITY.get().stream().toList());
      colors.register((abilityInstance, layer) -> {
         AbstractRadialScreen.ColorScheme scheme = getAbilityColors(abilityInstance);
         TransfurMode mode = abilityInstance.entity.getTransfurMode();
         if (layer == 0 && mode == TransfurMode.REPLICATION) {
            return Optional.of(scheme.foreground().toInt());
         } else {
            return layer == 1 && mode == TransfurMode.ABSORPTION ? Optional.of(scheme.foreground().toInt()) : Optional.empty();
         }
      }, (AbstractAbility)ChangedAbilities.SWITCH_TRANSFUR_MODE.get());
      return colors;
   }

   public Optional<Integer> getColor(AbstractAbilityInstance abilityInstance, int layer) {
      AbilityColor color = this.abilityColors.get(ChangedRegistry.ABILITY.getKey(abilityInstance.getAbility()));
      return color == null ? Optional.of(-1) : color.getColor(abilityInstance, layer);
   }

   public void register(AbilityColor abilityColor, AbstractAbility<?>... abilities) {
      for (AbstractAbility<?> ability : abilities) {
         this.abilityColors.put(ChangedRegistry.ABILITY.getKey(ability), abilityColor);
      }
   }

   public void register(AbilityColor abilityColor, Collection<AbstractAbility<?>> abilities) {
      for (AbstractAbility<?> ability : abilities) {
         this.abilityColors.put(ChangedRegistry.ABILITY.getKey(ability), abilityColor);
      }
   }
}
