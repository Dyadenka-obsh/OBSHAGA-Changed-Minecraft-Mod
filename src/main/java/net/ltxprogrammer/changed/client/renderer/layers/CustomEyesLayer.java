package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.EyeStyle;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class CustomEyesLayer<M extends AdvancedHumanoidModel<T>, T extends ChangedEntity> extends RenderLayer<T, M> {
   public static final ModelLayerLocation HEAD = new ModelLayerLocation(Changed.modResource("head"), "main");
   private final Map<CustomEyesLayer.HeadShape, ModelPart> shapedHeads;
   private final CustomEyesLayer.ColorFunction<T> scleraColorFn;
   private final CustomEyesLayer.ColorFunction<T> irisColorLeftFn;
   private final CustomEyesLayer.ColorFunction<T> irisColorRightFn;
   private final CustomEyesLayer.ColorFunction<T> eyeBrowsColorFn;
   private final CustomEyesLayer.ColorFunction<T> eyeLashesColorFn;
   private static final CustomEyesLayer.ColorData BLINK_COLOR = CustomEyesLayer.ColorData.ofColor(Color3.fromInt(7171437));
   private CustomEyesLayer.HeadShape headShape = CustomEyesLayer.HeadShape.NORMAL;

   public CustomEyesLayer<M, T> setHeadShape(CustomEyesLayer.HeadShape shape) {
      this.headShape = shape;
      return this;
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData noRender(T entity, BasicPlayerInfo bpi) {
      return null;
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData irisColorLeft(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofColor(bpi.getLeftIrisColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData irisColorRight(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofColor(bpi.getRightIrisColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData glowingIrisColorLeft(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofEmissiveColor(bpi.getLeftIrisColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData glowingIrisColorRight(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofEmissiveColor(bpi.getRightIrisColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> translucentIrisColorLeft(float alpha) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofTranslucentColor(bpi.getLeftIrisColor(), alpha);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> translucentIrisColorRight(float alpha) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofTranslucentColor(bpi.getRightIrisColor(), alpha);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData scleraColor(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofColor(bpi.getScleraColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorData hairColor(T entity, BasicPlayerInfo bpi) {
      return CustomEyesLayer.ColorData.ofColor(bpi.getHairColor());
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> fixedColor(Color3 color) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofColor(color);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> fixedColorGlowing(Color3 color) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofEmissiveColor(color);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> fixedColor(Color3 color, float alpha) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofTranslucentColor(color, alpha);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> fixedIfNotDarkLatexOverrideLeft(Color3 color) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofColor(bpi.isOverrideIrisOnDarkLatex() ? bpi.getLeftIrisColor() : color);
   }

   public static <T extends ChangedEntity> CustomEyesLayer.ColorFunction<T> fixedIfNotDarkLatexOverrideRight(Color3 color) {
      return (entity, bpi) -> CustomEyesLayer.ColorData.ofColor(bpi.isOverrideIrisOnDarkLatex() ? bpi.getRightIrisColor() : color);
   }

   public CustomEyesLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
      this(parent, modelSet, CustomEyesLayer::scleraColor, CustomEyesLayer::irisColorLeft, CustomEyesLayer::irisColorRight, CustomEyesLayer::noRender);
   }

   @Deprecated
   public CustomEyesLayer(
      RenderLayerParent<T, M> parent, EntityModelSet modelSet, CustomEyesLayer.ColorFunction<T> scleraColorFn, CustomEyesLayer.ColorFunction<T> irisColorDualFn
   ) {
      this(parent, modelSet, scleraColorFn, irisColorDualFn, irisColorDualFn);
   }

   @Deprecated
   public CustomEyesLayer(
      RenderLayerParent<T, M> parent,
      EntityModelSet modelSet,
      CustomEyesLayer.ColorFunction<T> scleraColorFn,
      CustomEyesLayer.ColorFunction<T> irisColorLeftFn,
      CustomEyesLayer.ColorFunction<T> irisColorRightFn
   ) {
      this(parent, modelSet, scleraColorFn, irisColorLeftFn, irisColorRightFn, CustomEyesLayer::noRender);
   }

   @Deprecated
   public CustomEyesLayer(
      RenderLayerParent<T, M> parent,
      EntityModelSet modelSet,
      CustomEyesLayer.ColorFunction<T> scleraColorFn,
      CustomEyesLayer.ColorFunction<T> irisColorLeftFn,
      CustomEyesLayer.ColorFunction<T> irisColorRightFn,
      CustomEyesLayer.ColorFunction<T> eyeBrowsColorFn
   ) {
      this(parent, modelSet, scleraColorFn, irisColorLeftFn, irisColorRightFn, eyeBrowsColorFn, CustomEyesLayer::noRender);
   }

   public CustomEyesLayer(
      RenderLayerParent<T, M> parent,
      EntityModelSet modelSet,
      CustomEyesLayer.ColorFunction<T> scleraColorFn,
      CustomEyesLayer.ColorFunction<T> irisColorLeftFn,
      CustomEyesLayer.ColorFunction<T> irisColorRightFn,
      CustomEyesLayer.ColorFunction<T> eyeBrowsColorFn,
      CustomEyesLayer.ColorFunction<T> eyeLashesColorFn
   ) {
      super(parent);
      ModelPart root = modelSet.bakeLayer(HEAD);
      this.shapedHeads = new EnumMap<>(CustomEyesLayer.HeadShape.class);
      Arrays.stream(CustomEyesLayer.HeadShape.values()).forEach(shape -> this.shapedHeads.put(shape, root.getChild(shape.getSerializedName())));
      this.scleraColorFn = scleraColorFn;
      this.irisColorLeftFn = irisColorLeftFn;
      this.irisColorRightFn = irisColorRightFn;
      this.eyeBrowsColorFn = eyeBrowsColorFn;
      this.eyeLashesColorFn = eyeLashesColorFn;
   }

   public static LayerDefinition createHead() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      Arrays.stream(CustomEyesLayer.HeadShape.values()).forEach(shape -> root.addOrReplaceChild(shape.getSerializedName(), shape.create(), PartPose.ZERO));
      return LayerDefinition.create(mesh, 32, 32);
   }

   private void renderHead(PoseStack pose, VertexConsumer buffer, int packedLight, int overlay, Color3 color, float alpha) {
      this.shapedHeads.get(this.headShape).render(pose, buffer, packedLight, overlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, color.red(), color.green(), color.blue()));
   }

   public static float getZFightingOffset(LivingEntity entity) {
      float distance = (float)Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(entity.getEyePosition());
      return Mth.clamp(Mth.map(distance, 8.0F, 50.0F, 0.0F, 0.05F), 0.0F, 0.05F);
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (!entity.isInvisible()) {
         if (!ChangedCompatibility.isFirstPersonRendering()) {
            BasicPlayerInfo info = new BasicPlayerInfo();
            info.copyFrom(entity.getBasicPlayerInfo());
            if (Changed.config.client.basicPlayerInfo.isOverrideOthersToMatchStyle()) {
               info.setEyeStyle(Changed.config.client.basicPlayerInfo.getEyeStyle());
            }

            EyeStyle style = info.getEyeStyle();
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            this.shapedHeads.get(this.headShape).copyFrom(((AdvancedHumanoidModel)this.getParentModel()).getHead());
            float zFightOffset = getZFightingOffset(entity);
            pose.pushPose();
            ((AdvancedHumanoidModel)this.getParentModel()).scaleForHead(pose);
            pose.scale(zFightOffset + 1.0F, zFightOffset + 1.0F, zFightOffset + 1.0F);
            if ((Boolean)Changed.config.client.useBlinkingEyes.get() && entity.isBlinking()) {
               this.renderHead(
                  pose, bufferSource.getBuffer(BLINK_COLOR.getRenderType(EyeStyle.V2.getSclera())), packedLight, overlay, BLINK_COLOR.color, BLINK_COLOR.alpha
               );
               this.renderHead(
                  pose, bufferSource.getBuffer(BLINK_COLOR.getRenderType(EyeStyle.V2.getLeftIris())), packedLight, overlay, BLINK_COLOR.color, BLINK_COLOR.alpha
               );
               this.renderHead(
                  pose, bufferSource.getBuffer(BLINK_COLOR.getRenderType(EyeStyle.V2.getRightIris())), packedLight, overlay, BLINK_COLOR.color, BLINK_COLOR.alpha
               );
               this.eyeBrowsColorFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getEyeBrows())), packedLight, overlay, data.color, data.alpha)
                  );
            } else {
               this.scleraColorFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getSclera())), packedLight, overlay, data.color, data.alpha)
                  );
               this.irisColorLeftFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getLeftIris())), packedLight, overlay, data.color, data.alpha)
                  );
               this.irisColorRightFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getRightIris())), packedLight, overlay, data.color, data.alpha)
                  );
               this.eyeBrowsColorFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getEyeBrows())), packedLight, overlay, data.color, data.alpha)
                  );
               this.eyeLashesColorFn
                  .getColorSafe(entity, info)
                  .ifPresent(
                     data -> this.renderHead(pose, bufferSource.getBuffer(data.getRenderType(style.getEyeLashes())), packedLight, overlay, data.color, data.alpha)
                  );
            }

            pose.popPose();
         }
      }
   }

   public static <M extends AdvancedHumanoidModel<T>, T extends ChangedEntity> CustomEyesLayer.Builder<M, T> builder(
      RenderLayerParent<T, M> parent, EntityModelSet modelSet
   ) {
      return new CustomEyesLayer.Builder<>(parent, modelSet);
   }

   public static class Builder<M extends AdvancedHumanoidModel<T>, T extends ChangedEntity> {
      private final RenderLayerParent<T, M> parent;
      private final EntityModelSet modelSet;
      private CustomEyesLayer.ColorFunction<T> scleraColorFn;
      private CustomEyesLayer.ColorFunction<T> irisColorLeftFn;
      private CustomEyesLayer.ColorFunction<T> irisColorRightFn;
      private CustomEyesLayer.ColorFunction<T> eyeBrowsColorFn;
      private CustomEyesLayer.ColorFunction<T> eyeLashesColorFn;

      public Builder(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
         this.parent = parent;
         this.modelSet = modelSet;
         this.scleraColorFn = CustomEyesLayer::scleraColor;
         this.irisColorLeftFn = CustomEyesLayer::irisColorLeft;
         this.irisColorRightFn = CustomEyesLayer::irisColorRight;
         this.eyeBrowsColorFn = CustomEyesLayer::noRender;
         this.eyeLashesColorFn = CustomEyesLayer::noRender;
      }

      public CustomEyesLayer.Builder<M, T> withSclera(Color3 fixedColor) {
         this.scleraColorFn = CustomEyesLayer.fixedColor(fixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withSclera(CustomEyesLayer.ColorFunction<T> colorFn) {
         this.scleraColorFn = colorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withIris(Color3 dualFixedColor) {
         this.irisColorLeftFn = CustomEyesLayer.fixedColor(dualFixedColor);
         this.irisColorRightFn = this.irisColorLeftFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withIris(CustomEyesLayer.ColorFunction<T> dualColorFn) {
         this.irisColorLeftFn = dualColorFn;
         this.irisColorRightFn = dualColorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withIris(Color3 leftFixedColor, Color3 rightFixedColor) {
         this.irisColorLeftFn = CustomEyesLayer.fixedColor(leftFixedColor);
         this.irisColorRightFn = CustomEyesLayer.fixedColor(rightFixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withIris(CustomEyesLayer.ColorFunction<T> leftColorFn, CustomEyesLayer.ColorFunction<T> rightColorFn) {
         this.irisColorLeftFn = leftColorFn;
         this.irisColorRightFn = rightColorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withLeftIris(Color3 fixedColor) {
         this.irisColorLeftFn = CustomEyesLayer.fixedColor(fixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withLeftIris(CustomEyesLayer.ColorFunction<T> colorFn) {
         this.irisColorLeftFn = colorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withRightIris(Color3 fixedColor) {
         this.irisColorRightFn = CustomEyesLayer.fixedColor(fixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withRightIris(CustomEyesLayer.ColorFunction<T> colorFn) {
         this.irisColorRightFn = colorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withEyebrows(Color3 fixedColor) {
         this.eyeBrowsColorFn = CustomEyesLayer.fixedColor(fixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withEyebrows(CustomEyesLayer.ColorFunction<T> colorFn) {
         this.eyeBrowsColorFn = colorFn;
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withEyelashes(Color3 fixedColor) {
         this.eyeLashesColorFn = CustomEyesLayer.fixedColor(fixedColor);
         return this;
      }

      public CustomEyesLayer.Builder<M, T> withEyelashes(CustomEyesLayer.ColorFunction<T> colorFn) {
         this.eyeLashesColorFn = colorFn;
         return this;
      }

      public CustomEyesLayer<M, T> build() {
         return new CustomEyesLayer<>(
            this.parent, this.modelSet, this.scleraColorFn, this.irisColorLeftFn, this.irisColorRightFn, this.eyeBrowsColorFn, this.eyeLashesColorFn
         );
      }
   }

   public static class ColorData {
      public final Color3 color;
      public final float alpha;
      public final boolean emissive;

      private ColorData(Color3 color, float alpha, boolean emissive) {
         this.color = color;
         this.alpha = alpha;
         this.emissive = emissive;
      }

      public static CustomEyesLayer.ColorData ofColor(Color3 color) {
         return new CustomEyesLayer.ColorData(color, 1.0F, false);
      }

      public static CustomEyesLayer.ColorData ofTranslucentColor(Color3 color, float alpha) {
         return new CustomEyesLayer.ColorData(color, alpha, false);
      }

      public static CustomEyesLayer.ColorData ofEmissiveColor(Color3 color) {
         return new CustomEyesLayer.ColorData(color, 1.0F, true);
      }

      public RenderType getRenderType(ResourceLocation texture) {
         return this.alpha < 1.0F ? RenderType.entityTranslucent(texture) : (this.emissive ? RenderType.eyes(texture) : RenderType.entityCutout(texture));
      }
   }

   public interface ColorFunction<T extends ChangedEntity> extends BiFunction<T, BasicPlayerInfo, CustomEyesLayer.ColorData> {
      @Nullable
      CustomEyesLayer.ColorData getColor(T var1, BasicPlayerInfo var2);

      default CustomEyesLayer.ColorData apply(T entity, BasicPlayerInfo bpi) {
         return this.getColor(entity, bpi);
      }

      default Optional<CustomEyesLayer.ColorData> getColorSafe(T entity, BasicPlayerInfo bpi) {
         Optional<CustomEyesLayer.ColorData> safe = Optional.ofNullable(this.getColor(entity, bpi));
         return safe.isPresent() && safe.get().alpha <= 0.0F ? Optional.empty() : safe;
      }
   }

   public static enum HeadShape implements StringRepresentable {
      NORMAL("normal", 0, 0, -4, -8, -4, 8, 8, 8, new CubeDeformation(0.0025F)),
      PUP_CONCAVE("pup_concave", 2, 2, -4, -4, -6, 8, 8, 6, new CubeDeformation(0.0025F)),
      PUP("pup", 2, 2, -4, -4, -7, 8, 8, 6, new CubeDeformation(0.0025F));

      final String serializedName;
      final int texX;
      final int texY;
      final int x;
      final int y;
      final int z;
      final int width;
      final int height;
      final int depth;
      final CubeDeformation deformation;

      private HeadShape(String serializedName, int texX, int texY, int x, int y, int z, int width, int height, int depth) {
         this(serializedName, texX, texY, x, y, z, width, height, depth, CubeDeformation.NONE);
      }

      private HeadShape(String serializedName, int texX, int texY, int x, int y, int z, int width, int height, int depth, CubeDeformation deformation) {
         this.serializedName = serializedName;
         this.texX = texX;
         this.texY = texY;
         this.x = x;
         this.y = y;
         this.z = z;
         this.width = width;
         this.height = height;
         this.depth = depth;
         this.deformation = deformation;
      }

      CubeListBuilder create() {
         return CubeListBuilder.create()
            .texOffs(this.texX, this.texY)
            .addBox((float)this.x, (float)this.y, (float)this.z, (float)this.width, (float)this.height, (float)this.depth, this.deformation);
      }

      @NotNull
      public String getSerializedName() {
         return this.serializedName;
      }
   }
}
