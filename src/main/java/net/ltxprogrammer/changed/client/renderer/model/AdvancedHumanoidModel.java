package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.ModelPartStem;
import net.ltxprogrammer.changed.client.PoseStackExtender;
import net.ltxprogrammer.changed.client.animations.AnimationContainer;
import net.ltxprogrammer.changed.client.animations.Limb;
import net.ltxprogrammer.changed.client.renderer.accessory.WornExoskeletonRenderer;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.layers.AccessoryLayer;
import net.ltxprogrammer.changed.client.tfanimations.HelperModel;
import net.ltxprogrammer.changed.client.tfanimations.TransfurHelper;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public abstract class AdvancedHumanoidModel<T extends ChangedEntity> extends PlayerModel<T> implements AdvancedArmedModel<T>, HeadedModel, TorsoedModel {
   public static final CubeDeformation NO_DEFORMATION = CubeDeformation.NONE;
   public static final CubeDeformation TEXTURE_DEFORMATION = new CubeDeformation(-0.01F);
   protected static final ModelPart NULL_PART = new ModelPart(List.of(), Map.of());
   protected final ModelPart rootModelPart;
   public Pose resetPoseStack = null;

   public static ModelPart createNullPart(String... children) {
      return new ModelPart(List.of(), Arrays.stream(children).collect(Collectors.toMap(Function.identity(), name -> new ModelPart(List.of(), Map.of()))));
   }

   public AdvancedHumanoidModel(ModelPart root) {
      super(
         createNullPart(
            "head",
            "hat",
            "body",
            "right_arm",
            "left_arm",
            "right_leg",
            "left_leg",
            "ear",
            "cloak",
            "left_sleeve",
            "right_sleeve",
            "left_pants",
            "right_pants",
            "jacket"
         ),
         false
      );
      this.rootModelPart = root;
   }

   public abstract HumanoidAnimator<T, ?> getAnimator(T var1);

   public void setupHand(T entity) {
      this.getAnimator(entity).setupHand();
   }

   public void scaleForBody(PoseStack poseStack) {
   }

   public void scaleForHead(PoseStack poseStack) {
   }

   public void syncPropertyModel(T entity) {
      this.getAnimator(entity).writePropertyModel(this);
   }

   public PlayerModel<?> preparePropertyModel(T entity) {
      this.syncPropertyModel(entity);
      return this;
   }

   public void swapResetPoseStack(PoseStack poseStack) {
      if (this.resetPoseStack != null && poseStack instanceof PoseStackExtender extender) {
         Pose copied = extender.copyLast();
         extender.setPose(this.resetPoseStack);
         this.resetPoseStack = copied;
      }
   }

   public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTicks) {
      super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
      this.setAllLimbsVisible(entity, true);
      this.getAnimator(entity).setupVariables(entity, partialTicks);
      if (ChangedCompatibility.isFirstPersonRendering()) {
         this.getHead().visible = false;
         this.getTorso().visible = !entity.isVisuallySwimming();
      } else {
         this.getHead().visible = true;
         this.getTorso().visible = true;
      }

      this.syncPropertyModel(entity);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      AnimationContainer.resetModel(this);
      this.getAnimator(entity).setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      AnimationContainer.getForEntity(entity).ifPresent(animationContainer -> animationContainer.animateModel(this, entity, Mth.positiveModulo(ageInTicks, 1.0F)));
      Exoskeleton.getEntityExoskeleton(entity).ifPresent(pair -> AccessoryLayer.getRenderer((ItemLike)pair.getSecond()).ifPresent(renderer -> {
            if (renderer instanceof WornExoskeletonRenderer exoRenderer) {
               exoRenderer.getModel().animateWearerLimbs(this, (ItemStack)pair.getFirst());
            }
         }));
      this.syncPropertyModel(entity);
   }

   public abstract ModelPart getArm(HumanoidArm var1);

   public abstract ModelPart getLeg(HumanoidArm var1);

   @Nullable
   public ModelPart getLimb(Limb limb) {
      return switch (limb) {
         case HEAD -> this.getHead();
         case HEAD2 -> this instanceof TripleHeadedModel<?> tripleHeadedModel
         ? tripleHeadedModel.getCenterHead()
         : (this instanceof DoubleHeadedModel<?> doubleHeadedModel ? doubleHeadedModel.getOtherHead() : null);
         case HEAD3 -> this instanceof TripleHeadedModel<?> tripleHeadedModel ? tripleHeadedModel.getOtherHead() : null;
         case TORSO -> this.getTorso();
         case LEFT_ARM -> this.getArm(HumanoidArm.LEFT);
         case RIGHT_ARM -> this.getArm(HumanoidArm.RIGHT);
         case LEFT_ARM2 -> this instanceof TripleArmedModel<?> tripleArmedModel
         ? tripleArmedModel.getMiddleArm(HumanoidArm.LEFT)
         : (this instanceof DoubleArmedModel<?> doubleArmedModel ? doubleArmedModel.getOtherArm(HumanoidArm.LEFT) : null);
         case RIGHT_ARM2 -> this instanceof TripleArmedModel<?> tripleArmedModel
         ? tripleArmedModel.getMiddleArm(HumanoidArm.RIGHT)
         : (this instanceof DoubleArmedModel<?> doubleArmedModel ? doubleArmedModel.getOtherArm(HumanoidArm.RIGHT) : null);
         case LEFT_ARM3 -> this instanceof TripleArmedModel<?> tripleArmedModel ? tripleArmedModel.getOtherArm(HumanoidArm.LEFT) : null;
         case RIGHT_ARM3 -> this instanceof TripleArmedModel<?> tripleArmedModel ? tripleArmedModel.getOtherArm(HumanoidArm.RIGHT) : null;
         case LEFT_LEG -> this.getLeg(HumanoidArm.LEFT);
         case RIGHT_LEG -> this.getLeg(HumanoidArm.RIGHT);
         case ABDOMEN -> this instanceof LeglessModel leglessModel ? leglessModel.getAbdomen() : null;
         case LOWER_TORSO -> this instanceof LowerTorsoedModel leglessModel ? leglessModel.getLowerTorso() : null;
         default -> null;
      };
   }

   @Nullable
   public HelperModel getTransfurHelperModel(Limb limb) {
      return switch (limb) {
         case HEAD -> TransfurHelper.getSnoutedHead();
         default -> null;
         case TORSO -> TransfurHelper.getTailedTorso();
         case LEFT_ARM -> TransfurHelper.getBasicLeftArm();
         case RIGHT_ARM -> TransfurHelper.getBasicRightArm();
         case LEFT_LEG -> TransfurHelper.getDigitigradeLeftLeg();
         case RIGHT_LEG -> TransfurHelper.getDigitigradeRightLeg();
      };
   }

   public boolean shouldPartTransfur(ModelPart part) {
      return true;
   }

   public boolean shouldModelSit(T entity) {
      return entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
   }

   @Override
   public void translateToHand(T entity, HumanoidArm arm, PoseStack poseStack) {
      this.getArm(arm).translateAndRotate(poseStack);
      double deltaArmLength = (double)(this.getAnimator(entity).armLength - 12.0F);
      if (deltaArmLength != 0.0) {
         poseStack.translate(0.0, deltaArmLength / 16.0, 0.0);
      }
   }

   @Deprecated
   private Stream<ModelPartStem> getAllPartsFor(ModelPart root) {
      return ModelPartStem.streamFromRoot(root);
   }

   public Stream<ModelPartStem> getAllParts() {
      return ModelPartStem.streamFromRoot(this.rootModelPart);
   }

   public Stream<ModelPart> getRootLevelLimbs() {
      return this.rootModelPart.children.values().stream();
   }

   public void setAllLimbsVisible(T entity, boolean visible) {
      this.getRootLevelLimbs().forEach(part -> part.visible = visible);
   }

   public ModelPart getRandomModelPart(RandomSource random) {
      List<ModelPart> partList = this.rootModelPart.getAllParts().toList();
      return partList.get(random.nextInt(partList.size()));
   }

   public static <T> T last(List<T> list) {
      return list.get(list.size() - 1);
   }

   public static List<Cube> findLargestCube(ModelPart part) {
      ArrayList<Cube> list = new ArrayList<>(part.cubes);

      for (Entry<String, ModelPart> entry : part.children.entrySet()) {
         list.addAll(findLargestCube(entry.getValue()));
      }

      list.sort((cubeA, cubeB) -> {
         float massA = (cubeA.maxX - cubeA.minX) * (cubeA.maxY - cubeA.minY) * (cubeA.maxZ - cubeA.minZ);
         float massB = (cubeB.maxX - cubeB.minX) * (cubeB.maxY - cubeB.minY) * (cubeB.maxZ - cubeB.minZ);
         return Float.compare(massB, massA);
      });
      return list;
   }

   public static enum GrabState {
      EMPTY,
      REACH,
      HOLD;
   }
}
