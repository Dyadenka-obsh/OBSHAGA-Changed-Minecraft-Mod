package net.ltxprogrammer.changed.client.gui;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ai.DarkLatexFavor;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.SingleRunnable;
import net.ltxprogrammer.changed.world.inventory.TamedDarkLatexMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

public class TamedDarkLatexScreen extends AbstractRadialScreen<TamedDarkLatexMenu> {
   private static final String PATH_GOO = "textures/gui/radial/goo/";
   private static final String PATH_GOO_SELECTED = "textures/gui/radial/goo_selected/";
   private static final Component ACTIVE = Component.translatable("changed.tamed_dark_latex.active");
   private static final Component INACTIVE = Component.translatable("changed.tamed_dark_latex.inactive");
   protected final ImmutableList<TamedDarkLatexScreen.Interaction> availableInteractions;

   public TamedDarkLatexScreen(TamedDarkLatexMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text, Color3.DARK, Color3.WHITE, menu.tamedDarkLatex);
      Builder<TamedDarkLatexScreen.Interaction> interactionsBuilder = ImmutableList.builder();
      interactionsBuilder.add(
         new TamedDarkLatexScreen.Interaction(
            "view_inventory", () -> List.of(Component.translatable("changed.tamed_dark_latex.title.view_inventory")), () -> false
         )
      );
      interactionsBuilder.add(
         new TamedDarkLatexScreen.Interaction(
            "cycle_follow",
            () -> List.of(
                  Component.translatable("changed.tamed_dark_latex.title.cycle_follow"),
                  Component.translatable(menu.tamedDarkLatex.isFollowingOwner() ? "changed.tamed_dark_latex.follow" : "changed.tamed_dark_latex.wander")
               ),
            () -> false
         )
      );
      interactionsBuilder.add(
         new TamedDarkLatexScreen.Interaction(
            "cycle_target_type",
            () -> List.of(Component.translatable("changed.tamed_dark_latex.title.cycle_target_type"), menu.tamedDarkLatex.getTargetType().getDisplayText()),
            () -> false
         )
      );
      interactionsBuilder.add(
         new TamedDarkLatexScreen.Interaction(
            "cycle_attack_type",
            () -> List.of(Component.translatable("changed.tamed_dark_latex.title.cycle_attack_type"), menu.tamedDarkLatex.getAttackType().getDisplayText()),
            () -> false
         )
      );
      interactionsBuilder.add(
         new TamedDarkLatexScreen.Interaction(
            "cycle_attack_condition",
            () -> List.of(
                  Component.translatable("changed.tamed_dark_latex.title.cycle_attack_condition"), menu.tamedDarkLatex.getAttackCondition().getDisplayText()
               ),
            () -> false
         )
      );
      if (menu.tamedDarkLatex.canDoFavor(DarkLatexFavor.FISHING)) {
         interactionsBuilder.add(
            new TamedDarkLatexScreen.Interaction(
               "favor_fishing",
               () -> List.of(
                     Component.translatable("changed.tamed_dark_latex.title.favor_fishing"),
                     menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.FISHING ? ACTIVE : INACTIVE
                  ),
               () -> menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.FISHING
            )
         );
      }

      if (menu.tamedDarkLatex.canDoFavor(DarkLatexFavor.CAVING)) {
         interactionsBuilder.add(
            new TamedDarkLatexScreen.Interaction(
               "favor_caving",
               () -> List.of(
                     Component.translatable("changed.tamed_dark_latex.title.favor_caving"),
                     menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.CAVING ? ACTIVE : INACTIVE
                  ),
               () -> menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.CAVING
            )
         );
      }

      if (menu.tamedDarkLatex.canDoFavor(DarkLatexFavor.SUIT_OWNER)) {
         interactionsBuilder.add(
            new TamedDarkLatexScreen.Interaction(
               "favor_suit_owner",
               () -> List.of(
                     Component.translatable("changed.tamed_dark_latex.title.favor_suit_owner"),
                     menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.SUIT_OWNER ? ACTIVE : INACTIVE
                  ),
               () -> menu.tamedDarkLatex.getCurrentFavor() == DarkLatexFavor.SUIT_OWNER
            )
         );
      }

      this.availableInteractions = interactionsBuilder.build();
   }

   protected ResourceLocation getTextureForSection(int section, boolean thisHovered, boolean anyHovered, boolean active) {
      return Changed.modResource(
         (!thisHovered && (anyHovered || !active) ? "textures/gui/radial/goo/" : "textures/gui/radial/goo_selected/") + section + ".png"
      );
   }

   @Override
   public int getCount() {
      return this.availableInteractions.size();
   }

   @Nullable
   @Override
   public List<Component> tooltipsFor(int section) {
      return ((TamedDarkLatexScreen.Interaction)this.availableInteractions.get(section)).tooltips.get();
   }

   protected Optional<TamedDarkLatexScreen.Interaction> getInteractionSafe(int interactionIndex) {
      return interactionIndex < this.availableInteractions.size()
         ? Optional.ofNullable((TamedDarkLatexScreen.Interaction)this.availableInteractions.get(interactionIndex))
         : Optional.empty();
   }

   @Override
   public void renderSectionBackground(
      GuiGraphics graphics, int section, double x, double y, float partialTicks, int mouseX, int mouseY, float red, float green, float blue
   ) {
      Optional<Integer> hovered = this.getSectionAt(mouseX, mouseY);
      boolean anyHovered = hovered.isPresent();
      boolean thisHovered = anyHovered && hovered.get() == section;
      graphics.setColor(red, green, blue, 1.0F);
      graphics.blit(
         this.getTextureForSection(
            section,
            thisHovered,
            anyHovered,
            this.getInteractionSafe(section).map(TamedDarkLatexScreen.Interaction::shouldHighlight).map(Supplier::get).orElse(false)
         ),
         (int)x - 32 + this.leftPos,
         (int)y - 32 + this.topPos,
         0.0F,
         0.0F,
         64,
         64,
         64,
         64
      );
   }

   @Override
   public void renderSectionForeground(
      GuiGraphics graphics, int section, double x, double y, float partialTicks, int mouseX, int mouseY, float red, float green, float blue, float alpha
   ) {
      graphics.setColor(0.0F, 0.0F, 0.0F, 0.5F);
      int var10002 = (int)x - 24 + this.leftPos + 3;
      graphics.blit(
         ((TamedDarkLatexScreen.Interaction)this.availableInteractions.get(section)).texture,
         var10002,
         (int)y - 24 + this.topPos + 3,
         0.0F,
         0.0F,
         48,
         48,
         48,
         48
      );
      graphics.setColor(red, green, blue, 1.0F);
      var10002 = (int)x - 24 + this.leftPos;
      int var10003 = (int)y - 24 + this.topPos;
      graphics.blit(((TamedDarkLatexScreen.Interaction)this.availableInteractions.get(section)).texture, var10002, var10003, 0.0F, 0.0F, 48, 48, 48, 48);
   }

   @Override
   public boolean handleClicked(int section, SingleRunnable close) {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      this.getInteractionSafe(section).ifPresent(interaction -> {
         CompoundTag tag = new CompoundTag();
         tag.putString("command", interaction.command);
         this.menu.setDirty(tag);
      });
      return false;
   }

   public static record Interaction(String command, ResourceLocation texture, Supplier<List<Component>> tooltips, Supplier<Boolean> shouldHighlight) {
      public Interaction(String command, Supplier<List<Component>> tooltips, Supplier<Boolean> shouldHighlight) {
         this(command, Changed.modResource("textures/gui/tamed_dl_interactions/" + command + ".png"), tooltips, shouldHighlight);
      }
   }
}
