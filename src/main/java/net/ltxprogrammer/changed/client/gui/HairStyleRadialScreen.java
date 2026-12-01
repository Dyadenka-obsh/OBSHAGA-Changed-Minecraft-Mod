package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexHumanoidHairLayer;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.util.SingleRunnable;
import net.ltxprogrammer.changed.world.inventory.HairStyleRadialMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class HairStyleRadialScreen extends VariantRadialScreen<HairStyleRadialMenu> {
   public final HairStyleRadialMenu menu;
   public final TransfurVariantInstance<?> variant;
   public final List<HairStyle> styles;
   private int tickCount = 0;

   public HairStyleRadialScreen(HairStyleRadialMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text, menu.variant);
      this.menu = menu;
      this.variant = menu.variant;
      this.styles = this.variant.getChangedEntity().getValidHairStyles();
   }

   public static void renderEntityHeadWithHair(GuiGraphics graphics, int x, int y, int scale, float lookX, float lookY, ChangedEntity entity, float alpha) {
      float f = (float)Math.atan((double)(lookX / 40.0F));
      float f1 = (float)Math.atan((double)(lookY / 40.0F));
      org.joml.Matrix4fStack posestack = RenderSystem.getModelViewStack();
      posestack.pushMatrix();
      posestack.translate((float)x, (float)y, 1050.0F);
      posestack.scale(1.0F, 1.0F, -1.0F);
      RenderSystem.applyModelViewMatrix();
      PoseStack posestack1 = new PoseStack();
      posestack1.translate(0.0, 0.0, 1000.0);
      posestack1.scale((float)scale, (float)scale, (float)scale);
      Quaternionf quaternion = Axis.YP.rotationDegrees(f * 20.0F);
      Quaternionf quaternion1 = Axis.XP.rotationDegrees(-f1 * 20.0F);
      quaternion.mul(quaternion1);
      posestack1.mulPose(quaternion);
      float f2 = entity.yBodyRot;
      float f3 = entity.getYRot();
      float f4 = entity.getXRot();
      float f5 = entity.yHeadRotO;
      float f6 = entity.yHeadRot;
      entity.yBodyRot = 180.0F + f * 20.0F;
      entity.setYRot(180.0F + f * 40.0F);
      entity.setXRot(-f1 * 20.0F);
      entity.yHeadRot = entity.getYRot();
      entity.yHeadRotO = entity.getYRot();
      Lighting.setupForEntityInInventory();
      EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
      quaternion1.conjugate();
      dispatcher.overrideCameraOrientation(quaternion1);
      dispatcher.setRenderShadow(false);
      BufferSource bufferSource = graphics.bufferSource();
      RenderSystem.runAsFancy(
         () -> {
            if (dispatcher.getRenderer(entity) instanceof AdvancedHumanoidRenderer latexRenderer) {
               ModelPart head = latexRenderer.getModel(entity).getHead();
               boolean vis = head.visible;
               head.visible = true;
               head.render(
                  posestack1,
                  bufferSource.getBuffer(latexRenderer.getModel(entity).renderType(latexRenderer.getTextureLocation(entity))),
                  15728880,
                  OverlayTexture.NO_OVERLAY,
                  net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F)
               );
               head.visible = vis;
               LatexHumanoidHairLayer hairLayer = latexRenderer.getHairLayer();
               if (hairLayer != null) {
                  hairLayer.render(posestack1, bufferSource, 15728880, entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, alpha);
               }
            }
         }
      );
      bufferSource.endBatch();
      dispatcher.setRenderShadow(true);
      entity.yBodyRot = f2;
      entity.setYRot(f3);
      entity.setXRot(f4);
      entity.yHeadRotO = f5;
      entity.yHeadRot = f6;
      posestack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      Lighting.setupFor3DItems();
   }

   @Override
   public int getCount() {
      return this.styles.size();
   }

   @Nullable
   @Override
   public List<Component> tooltipsFor(int section) {
      return null;
   }

   @Override
   public void renderSectionForeground(
      GuiGraphics graphics, int section, double x, double y, float partialTicks, int mouseX, int mouseY, float red, float green, float blue, float alpha
   ) {
      x *= 0.9;
      y = y * 0.9 - 16.0;
      HairStyle oldStyle = this.variant.getChangedEntity().getHairStyle();
      this.variant.getChangedEntity().setHairStyle(this.styles.get(section));
      renderEntityHeadWithHair(
         graphics,
         (int)x + this.leftPos,
         (int)y + 32 + this.topPos,
         40,
         (float)this.leftPos - (float)mouseX + (float)((int)x),
         (float)this.topPos - (float)mouseY + (float)((int)y),
         this.variant.getChangedEntity(),
         alpha
      );
      this.variant.getChangedEntity().setHairStyle(oldStyle);
   }

   @Override
   public boolean handleClicked(int section, SingleRunnable close) {
      this.variant.getChangedEntity().setHairStyle(this.styles.get(section));
      ChangedAbilities.getAbility(ChangedAbilities.SELECT_HAIRSTYLE.getId()).setDirty(IAbstractChangedEntity.forPlayer(this.menu.player));
      return true;
   }

   @Override
   public boolean isSelected(int section) {
      return this.styles.size() > section && this.variant.getChangedEntity().getHairStyle() == this.styles.get(section);
   }
}
