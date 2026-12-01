package net.ltxprogrammer.changed.client.gui;
import net.ltxprogrammer.changed.network.ChangedPackets;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.VariantAbilityActivate;
import net.ltxprogrammer.changed.util.SingleRunnable;
import net.ltxprogrammer.changed.world.inventory.AbilityRadialMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AbilityRadialScreen extends VariantRadialScreen<AbilityRadialMenu> {
   public final AbilityRadialMenu menu;
   public final TransfurVariantInstance<?> variant;
   public final List<AbstractAbility<?>> abilities;

   public AbilityRadialScreen(AbilityRadialMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text, menu.variant);
      this.menu = menu;
      this.variant = menu.variant;
      this.abilities = menu.variant
         .abilityInstances
         .keySet()
         .stream()
         .filter(ability -> ability != ChangedAbilities.SELECT_HAIRSTYLE.get() || ability.canUse(IAbstractChangedEntity.forPlayer(menu.player)))
         .collect(Collectors.toList());
   }

   @Override
   public int getCount() {
      return this.abilities.size();
   }

   @Nullable
   @Override
   public List<Component> tooltipsFor(int section) {
      AbstractAbilityInstance abilityInstance = this.menu.variant.getAbilityInstance((AbstractAbility<AbstractAbilityInstance>)this.abilities.get(section));
      if (abilityInstance == null) {
         return List.of();
      } else {
         Collection<Component> desc = abilityInstance.getAbilityDescription();
         Builder<Component> builder = ImmutableList.<Component>builder().add(abilityInstance.getAbilityName());
         if (!desc.isEmpty()) {
            builder.add(Component.empty());
            builder.addAll(desc);
         }

         if (this.minecraft.options.advancedItemTooltips) {
            builder.add(Component.literal(ChangedRegistry.ABILITY.getKey(abilityInstance.ability).toString()).withStyle(ChatFormatting.DARK_GRAY));
         }

         return builder.build();
      }
   }

   @Override
   public void renderSectionForeground(
      GuiGraphics graphics, int section, double x, double y, float partialTicks, int mouseX, int mouseY, float red, float green, float blue, float alpha
   ) {
      boolean enabled = false;
      boolean selected = false;
      if (this.menu.variant.abilityInstances.containsKey(this.abilities.get(section))) {
         AbstractAbilityInstance ability = (AbstractAbilityInstance)this.menu.variant.abilityInstances.get(this.abilities.get(section));
         if (ability != null) {
            enabled = ability.canUse();
         }
      }

      AbstractAbility<?> ability = this.abilities.get(section);
      if (ability == ChangedAbilities.SELECT_HAIRSTYLE.get()) {
         x *= 0.9;
         y = y * 0.9 - 16.0;
         HairStyleRadialScreen.renderEntityHeadWithHair(
            graphics,
            (int)x + this.leftPos,
            (int)y + 32 + this.topPos,
            40,
            (float)this.leftPos - (float)mouseX + (float)((int)x),
            (float)this.topPos - (float)mouseY + (float)((int)y),
            this.variant.getChangedEntity(),
            alpha
         );
      } else {
         ChangedClient.abilityRenderer
            .getOrThrow()
            .renderAndDecorateAbility(
               graphics,
               this.menu.player,
               this.menu.variant.getAbilityInstance((AbstractAbility<AbstractAbilityInstance>)this.abilities.get(section)),
               (int)(x - 24.0 + (double)this.leftPos),
               (int)(y - 24.0 + (double)this.topPos),
               48,
               enabled ? 1.0F : 0.5F,
               enabled,
               0
            );
      }
   }

   @Override
   public boolean handleClicked(int section, SingleRunnable close) {
      close.run();
      AbstractAbility<?> ability = this.abilities.get(section);
      this.variant.setSelectedAbility(ability);
      ChangedPackets.sendToServer(new VariantAbilityActivate(this.menu.player, this.variant.abilityKey.isEffectivelyDown(), ability));
      return false;
   }

   @Override
   public boolean isSelected(int section) {
      if (this.abilities.size() > section && this.menu.variant.abilityInstances.containsKey(this.abilities.get(section))) {
         AbstractAbilityInstance ability = (AbstractAbilityInstance)this.menu.variant.abilityInstances.get(this.abilities.get(section));
         if (ability != null) {
            return this.menu.variant.selectedAbility == ability.ability;
         }
      }

      return false;
   }

   public void onClose() {
      super.onClose();
      this.variant.resetTicksSinceLastAbilityActivity();
   }
}
