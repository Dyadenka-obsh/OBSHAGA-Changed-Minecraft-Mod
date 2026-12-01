package net.ltxprogrammer.changed.client.gui;
import net.ltxprogrammer.changed.network.ChangedPackets;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.EyeStyle;
import net.ltxprogrammer.changed.network.packet.BasicPlayerInfoPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class BasicPlayerInfoScreen extends Screen {
   public static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
      Changed.modResource("widget/basic_player_info"),
      Changed.modResource("widget/basic_player_info_highlighted")
   );
   private final Screen lastScreen;
   @Nullable
   private final Player player;
   @Nullable
   private Runnable toolTip = null;

   public BasicPlayerInfoScreen(Screen parent) {
      super(Component.translatable("changed.config.bpi.screen"));
      this.lastScreen = parent;
      this.player = null;
   }

   public BasicPlayerInfoScreen(Screen parent, Player player) {
      super(Component.translatable("changed.config.bpi.screen"));
      this.lastScreen = parent;
      this.player = player;
   }

   public void setToolTip(Runnable fn) {
      this.toolTip = fn;
   }

   public void removed() {
      Changed.config.saveAdditionalData();
      if (this.player != null) {
         ChangedPackets.sendToServer(BasicPlayerInfoPacket.Builder.of(this.player));
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   protected void init() {
      super.init();
      final BasicPlayerInfo bpi = Changed.config.client.basicPlayerInfo;
      int i = 0;
      this.addRenderableWidget(
         new ColorSelector(
            this.font,
            this.width / 2 - 155 + i % 2 * 160,
            this.height / 6 + 24 * (i >> 1),
            150,
            20,
            Component.translatable("changed.config.bpi.hair_color"),
            bpi::getHairColor,
            bpi::setHairColor
         )
      );
      i++;
      this.addRenderableWidget(
         new ColorSelector(
            this.font,
            this.width / 2 - 155 + i % 2 * 160,
            this.height / 6 + 24 * (i >> 1),
            150,
            20,
            Component.translatable("changed.config.bpi.sclera_color"),
            bpi::getScleraColor,
            bpi::setScleraColor
         )
      );
      i++;
      ColorSelector rightIris = (ColorSelector)this.addRenderableWidget(
         new ColorSelector(
            this.font,
            this.width / 2 - 155 + i % 2 * 160,
            this.height / 6 + 24 * (i >> 1),
            150,
            20,
            Component.translatable("changed.config.bpi.iris_color.right"),
            bpi::getRightIrisColor,
            bpi::setRightIrisColor
         )
      );
      i++;
      ColorSelector leftIris = (ColorSelector)this.addRenderableWidget(
         new ColorSelector(
            this.font,
            this.width / 2 - 155 + i % 2 * 160,
            this.height / 6 + 24 * (i >> 1),
            150,
            20,
            Component.translatable("changed.config.bpi.iris_color.left"),
            bpi::getLeftIrisColor,
            bpi::setLeftIrisColor
         )
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("changed.config.bpi.iris_color.sync"), button -> leftIris.setValue(rightIris.getValue()))
            .bounds(this.width / 2 - 155 + i % 2 * 160 + 110, this.height / 6 + 24 * (i >> 1) + 24, 40, 20)
            .tooltip(Tooltip.create(Component.translatable("changed.config.bpi.iris_color.sync_tooltip")))
            .build()
      );
      i++;
      this.addRenderableWidget(Button.builder(Component.translatable("changed.config.bpi.eye_style", new Object[]{bpi.getEyeStyle().getName()}), button -> {
         EyeStyle style = bpi.getEyeStyle();
         int id = style.ordinal();
         if (id < EyeStyle.values().length - 1) {
            id++;
         } else {
            id = 0;
         }

         style = EyeStyle.values()[id];
         bpi.setEyeStyle(style);
         button.setMessage(Component.translatable("changed.config.bpi.eye_style", new Object[]{style.getName()}));
      }).bounds(this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), 150, 20).build());
      i += 2;
      this.addRenderableWidget(
         new AbstractSliderButton(
            this.width / 2 - 155 + i % 2 * 160,
            this.height / 6 + 24 * (i >> 1),
            150,
            20,
            Component.translatable("changed.config.bpi.size"),
            bpi.getSizeValueForConfiguration(this.player)
         ) {
            {
               this.updateMessage();
            }

            private double convertToScaledValue() {
               float min = BasicPlayerInfo.getSizeMinimum(BasicPlayerInfoScreen.this.player);
               float max = BasicPlayerInfo.getSizeMaximum(BasicPlayerInfoScreen.this.player);
               return this.value * (double)(max - min) + (double)min;
            }

            protected void updateMessage() {
               this.setMessage(Component.translatable("changed.config.bpi.size.value", new Object[]{Math.round(this.convertToScaledValue() * 100.0)}));
            }

            protected void applyValue() {
               bpi.setSize((float)this.convertToScaledValue());
            }
         }
      );
      i += 2;
      this.addRenderableWidget(
         Checkbox.builder(Component.translatable("changed.config.bpi.override_dl_iris"), this.font)
            .pos(this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1))
            .selected(bpi.isOverrideIrisOnDarkLatex())
            .onValueChange((box, selected) -> bpi.setOverrideIrisOnDarkLatex(selected))
            .build()
      );
      i += 2;
      this.addRenderableWidget(
         Checkbox.builder(Component.translatable("changed.config.bpi.override_all_eye_styles"), this.font)
            .pos(this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1))
            .selected(bpi.isOverrideOthersToMatchStyle())
            .onValueChange((box, selected) -> bpi.setOverrideOthersToMatchStyle(selected))
            .build()
      );
      i += 2;
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, p_96700_ -> this.minecraft.setScreen(this.lastScreen))
            .bounds(this.width / 2 - 100, this.height / 6 + 24 * (i >> 1), 200, 20)
            .build()
      );
   }

   public void render(GuiGraphics graphics, int p_96563_, int p_96564_, float p_96565_) {
      super.render(graphics, p_96563_, p_96564_, p_96565_);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
      if (this.toolTip != null) {
         this.toolTip.run();
         this.toolTip = null;
      }
   }
}
