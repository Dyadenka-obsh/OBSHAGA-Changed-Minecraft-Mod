package net.ltxprogrammer.changed.client.tfanimations;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.client.PoseStackExtender;
import net.ltxprogrammer.changed.client.animations.AnimationContainer;
import net.ltxprogrammer.changed.client.animations.Limb;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.accessory.TransitionalAccessory;
import net.ltxprogrammer.changed.client.renderer.layers.AccessoryLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexHumanoidArmorLayer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.LatexHumanoidArmorModel;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LimbCoverTransition;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.ReversibleKeyedMap;
import net.ltxprogrammer.changed.util.Transition;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public abstract class TransfurAnimator {
   public static ReversibleKeyedMap<ModelPart, EntityGeometry> TRANSITIONS_CACHE = new ReversibleKeyedMap<>();
   public static final TransfurAnimator.ModelPose NULL_POSE = new TransfurAnimator.ModelPose(new PoseStack().last(), PartPose.ZERO);
   private static final Map<ModelPart, TransfurAnimator.ModelPose> CAPTURED_MODELS = new HashMap<>();
   private static final Comparator<EntityGeometry.Cube> MASS_SORT = (left, right) -> {
      Vector3f max = left.getMax();
      Vector3f min = left.getMin();
      max.sub(min);
      float leftMass = max.x * max.y * max.z;
      max = right.getMax();
      min = right.getMin();
      max.sub(min);
      float rightMass = max.x * max.y * max.z;
      return Float.compare(rightMass, leftMass);
   };
   private static final Comparator<String> PRIORITIZE_SKELETON = (left, right) -> {
      if (EntityGeometry.isSkeletonName(left) && !EntityGeometry.isSkeletonName(right)) {
         return -1;
      } else {
         return !EntityGeometry.isSkeletonName(left) && EntityGeometry.isSkeletonName(right) ? 1 : left.compareTo(right);
      }
   };
   private static final float GOOP_CUBE_WIDTH = 16.0F;
   private static final float GOOP_CUBE_HEIGHT = 16.0F;
   private static boolean capturingPose = false;
   private static boolean forceRenderPlayer = false;

   private static EntityGeometry deepCopyPart(@Nullable ModelPart part, Predicate<ModelPart> predicate, boolean copyVisibility) {
      if (part == null) {
         return null;
      } else {
         EntityGeometry copied = new EntityGeometry(part, predicate);
         if (!copyVisibility) {
            copied.visit(visited -> visited.visible = true);
         }

         return copied;
      }
   }

   private static Pair<EntityGeometry, EntityGeometry> matchCubeCount(EntityGeometry begin, EntityGeometry end) {
      return matchCubeCount(begin, end, SplittingSource.empty(), SplittingSource.empty());
   }

   private static Pair<EntityGeometry, EntityGeometry> matchCubeCount(
      EntityGeometry begin, EntityGeometry end, SplittingSource beginSplittingSource, SplittingSource endSplittingSource
   ) {
      int targetCubeCount = Math.max(begin.cubes.size(), end.cubes.size());
      int targetChildrenCount = Math.max(begin.children.size(), end.children.size());
      List<EntityGeometry.Cube> beginCubesSorted = begin.cubes.stream().sorted(MASS_SORT).toList();
      List<EntityGeometry.Cube> endCubesSorted = end.cubes.stream().sorted(MASS_SORT).toList();
      List<EntityGeometry.Cube> beginResultCubes = new ArrayList<>(targetCubeCount);
      List<EntityGeometry.Cube> endResultCubes = new ArrayList<>(targetCubeCount);
      Map<String, EntityGeometry> beginResultChildren = new Object2ObjectArrayMap(targetChildrenCount);
      Map<String, EntityGeometry> endResultChildren = new Object2ObjectArrayMap(targetChildrenCount);
      SplittingSource subBeginSplittingSource = SplittingSource.forSources(SplittingSource.forSourceCubes(beginCubesSorted), beginSplittingSource);
      SplittingSource subEndSplittingSource = SplittingSource.forSources(SplittingSource.forSourceCubes(endCubesSorted), endSplittingSource);
      if (Math.min(begin.cubes.size(), end.cubes.size()) == 0 && (subBeginSplittingSource.isEmpty() || subEndSplittingSource.isEmpty())) {
         targetCubeCount = 0;
      }

      if (targetCubeCount >= 1) {
         if (beginCubesSorted.size() == 1 && endCubesSorted.size() == 1) {
            beginResultCubes.addAll(beginCubesSorted);
            endResultCubes.addAll(endCubesSorted);
         } else if (beginCubesSorted.size() == 1 && !endCubesSorted.isEmpty()) {
            beginResultCubes.addAll(EntityGeometry.Cube.segment(subBeginSplittingSource, endCubesSorted));
            endResultCubes.addAll(endCubesSorted);
         } else if (endCubesSorted.size() == 1 && !beginCubesSorted.isEmpty()) {
            beginResultCubes.addAll(beginCubesSorted);
            endResultCubes.addAll(EntityGeometry.Cube.segment(subEndSplittingSource, beginCubesSorted));
         } else if (endCubesSorted.size() > beginCubesSorted.size()) {
            beginResultCubes.addAll(EntityGeometry.Cube.segment(subBeginSplittingSource, endCubesSorted));
            endResultCubes.addAll(endCubesSorted);
         } else {
            beginResultCubes.addAll(beginCubesSorted);
            endResultCubes.addAll(EntityGeometry.Cube.segment(subEndSplittingSource, beginCubesSorted));
         }

         for (int i = 0; i < beginResultCubes.size(); i++) {
            final int idx = i;
            SplittingSource source = subBeginSplittingSource.findSourceFor(beginResultCubes.get(i));
            if (source != null) {
               source.setResizeConsumer((oldCube, newCube) -> beginResultCubes.set(idx, newCube));
            }
         }

         for (int ix = 0; ix < endResultCubes.size(); ix++) {
            final int idx = ix;
            SplittingSource source = subEndSplittingSource.findSourceFor(endResultCubes.get(ix));
            if (source != null) {
               source.setResizeConsumer((oldCube, newCube) -> endResultCubes.set(idx, newCube));
            }
         }
      }

      if (targetChildrenCount >= 1) {
         for (String childName : begin.children.keySet().stream().sorted(PRIORITIZE_SKELETON).toList()) {
            EntityGeometry child = (EntityGeometry)begin.children.get(childName);
            if (!endResultChildren.containsKey(childName)) {
               if (end.children.containsKey(childName)) {
                  Pair<EntityGeometry, EntityGeometry> pair = matchCubeCount(child, (EntityGeometry)end.children.get(childName));
                  beginResultChildren.put(childName, (EntityGeometry)pair.getFirst());
                  endResultChildren.put(childName, (EntityGeometry)pair.getSecond());
               } else {
                  Pair<EntityGeometry, EntityGeometry> pair = matchCubeCount(
                     new EntityGeometry(child).embedPositioning(), new EntityGeometry(), SplittingSource.empty(), subEndSplittingSource
                  );
                  beginResultChildren.put(childName, child);
                  endResultChildren.put(childName, (EntityGeometry)pair.getSecond());
               }
            }
         }

         for (String childNamex : end.children.keySet().stream().sorted(PRIORITIZE_SKELETON).toList()) {
            EntityGeometry child = (EntityGeometry)end.children.get(childNamex);
            if (!beginResultChildren.containsKey(childNamex)) {
               if (begin.children.containsKey(childNamex)) {
                  Pair<EntityGeometry, EntityGeometry> pair = matchCubeCount((EntityGeometry)begin.children.get(childNamex), child);
                  beginResultChildren.put(childNamex, (EntityGeometry)pair.getFirst());
                  endResultChildren.put(childNamex, (EntityGeometry)pair.getSecond());
               } else {
                  Pair<EntityGeometry, EntityGeometry> pair = matchCubeCount(
                     new EntityGeometry(), new EntityGeometry(child).embedPositioning(), subBeginSplittingSource, SplittingSource.empty()
                  );
                  beginResultChildren.put(childNamex, (EntityGeometry)pair.getFirst());
                  endResultChildren.put(childNamex, child);
               }
            }
         }
      }

      if (beginResultCubes.size() == targetCubeCount && endResultCubes.size() == targetCubeCount) {
         EntityGeometry beginResult = new EntityGeometry(beginResultCubes, beginResultChildren);
         EntityGeometry endResult = new EntityGeometry(endResultCubes, endResultChildren);

         for (int ixx = 0; ixx < beginResult.cubes.size(); ixx++) {
            SplittingSource source = subBeginSplittingSource.findSourceFor((EntityGeometry.Cube)beginResult.cubes.get(ixx));
            int myIndex = ixx;
            if (source != null) {
               source.setResizeConsumer((oldCube, newCube) -> beginResult.cubes.set(myIndex, newCube));
            }
         }

         for (int ixxx = 0; ixxx < endResult.cubes.size(); ixxx++) {
            SplittingSource source = subEndSplittingSource.findSourceFor((EntityGeometry.Cube)endResult.cubes.get(ixxx));
            int myIndex = ixxx;
            if (source != null) {
               source.setResizeConsumer((oldCube, newCube) -> endResult.cubes.set(myIndex, newCube));
            }
         }

         return Pair.of(beginResult, endResult);
      } else {
         throw new IllegalStateException("Begin and ending cubes aren't both equal to target count");
      }
   }

   private static EntityGeometry.Vertex lerpVertex(EntityGeometry.Vertex a, EntityGeometry.Vertex b, float lerp) {
      return new EntityGeometry.Vertex(
         Mth.lerp(lerp, a.pos.x(), b.pos.x()),
         Mth.lerp(lerp, a.pos.y(), b.pos.y()),
         Mth.lerp(lerp, a.pos.z(), b.pos.z()),
         Mth.lerp(lerp, a.u, b.u),
         Mth.lerp(lerp, a.v, b.v)
      );
   }

   private static EntityGeometry.Polygon lerpPolygon(@NotNull EntityGeometry.Polygon a, @NotNull EntityGeometry.Polygon b, float lerp, boolean remapUV) {
      EntityGeometry.Polygon ret = new EntityGeometry.Polygon(a);

      for (int i = 0; i < ret.vertices.length; i++) {
         ret.vertices[i] = lerpVertex(a.vertices[i], b.vertices[i], lerp);
      }

      if (remapUV) {
         float polygonHeight;
         float polygonWidth;
         if (Mth.abs(a.normal.x()) > 0.0F) {
            polygonWidth = Mth.abs(ret.vertices[1].pos.z() - ret.vertices[0].pos.z());
            polygonHeight = Mth.abs(ret.vertices[2].pos.y() - ret.vertices[1].pos.y());
         } else if (Mth.abs(a.normal.y()) > 0.0F) {
            polygonWidth = Mth.abs(ret.vertices[1].pos.x() - ret.vertices[0].pos.x());
            polygonHeight = Mth.abs(ret.vertices[2].pos.z() - ret.vertices[1].pos.z());
         } else {
            polygonWidth = Mth.abs(ret.vertices[1].pos.x() - ret.vertices[0].pos.x());
            polygonHeight = Mth.abs(ret.vertices[2].pos.y() - ret.vertices[1].pos.y());
         }

         polygonWidth /= 16.0F;
         polygonHeight /= 16.0F;
         ret.vertices[0] = ret.vertices[0].remap(polygonWidth, 0.0F);
         ret.vertices[1] = ret.vertices[1].remap(0.0F, 0.0F);
         ret.vertices[2] = ret.vertices[2].remap(0.0F, polygonHeight);
         ret.vertices[3] = ret.vertices[3].remap(polygonWidth, polygonHeight);
      }

      return ret;
   }

   private static EntityGeometry.Cube lerpCube(@NotNull EntityGeometry.Cube a, @NotNull EntityGeometry.Cube b, float lerp, boolean remapUV) {
      EntityGeometry.Cube ret = new EntityGeometry.Cube(a);

      for (Direction normal : Direction.values()) {
         EntityGeometry.Polygon faceA = a.getFace(normal);
         EntityGeometry.Polygon faceB = b.getFace(normal);
         if (faceA != null && faceB != null) {
            ret.putFace(lerpPolygon(faceA, faceB, lerp, remapUV));
         } else {
            ret.removeFace(normal);
         }
      }

      return ret;
   }

   private static EntityGeometry lerpModelPart(@NotNull EntityGeometry a, @NotNull EntityGeometry b, float lerp, boolean remapUV) {
      List<EntityGeometry.Cube> copiedCubes = new ArrayList<>();

      for (int i = 0; i < a.cubes.size(); i++) {
         copiedCubes.add(lerpCube((EntityGeometry.Cube)a.cubes.get(i), (EntityGeometry.Cube)b.cubes.get(i), lerp, remapUV));
      }

      Map<String, EntityGeometry> copiedChildren = new HashMap<>();
      ObjectIterator lerped = a.children.keySet().iterator();

      while (lerped.hasNext()) {
         String k = (String)lerped.next();
         copiedChildren.put(k, lerpModelPart((EntityGeometry)a.children.get(k), (EntityGeometry)b.children.get(k), lerp, remapUV));
      }

      EntityGeometry lerpedx = new EntityGeometry(copiedCubes, copiedChildren);
      lerpedx.x = Mth.lerp(lerp, a.x, b.x);
      lerpedx.y = Mth.lerp(lerp, a.y, b.y);
      lerpedx.z = Mth.lerp(lerp, a.z, b.z);
      lerpedx.xRot = Mth.lerp(lerp, a.xRot, b.xRot);
      lerpedx.yRot = Mth.lerp(lerp, a.yRot, b.yRot);
      lerpedx.zRot = Mth.lerp(lerp, a.zRot, b.zRot);
      lerpedx.visible = a.visible && b.visible;
      return lerpedx;
   }

   private static Pair<EntityGeometry, EntityGeometry> createTransitionModels(EntityGeometry before, EntityGeometry after) {
      return matchCubeCount(before, after);
   }

   private static EntityGeometry transitionModelPart(
      ModelPart beforeCache, ModelPart afterCache, EntityGeometry before, EntityGeometry after, float lerp, boolean remapUV, boolean copyAfterVisibility
   ) {
      Pair<EntityGeometry, EntityGeometry> pair = TRANSITIONS_CACHE.computeIfAbsent(
         beforeCache, afterCache, (left, right) -> createTransitionModels(before, after)
      );
      EntityGeometry transitionBefore = (EntityGeometry)pair.getFirst();
      EntityGeometry transitionAfter = (EntityGeometry)pair.getSecond();
      transitionBefore.copyPoseTreeFrom(before);
      transitionAfter.copyPoseTreeFrom(after);
      return lerpModelPart(transitionBefore, transitionAfter, lerp, remapUV);
   }

   private static Matrix4f lerpMatrix(Matrix4f a, Matrix4f b, float lerp) {
      Matrix4f out = new Matrix4f(a);
      out.lerp(b, lerp);
      return out;
   }

   private static Matrix3f lerpMatrix(Matrix3f a, Matrix3f b, float lerp) {
      Matrix3f out = new Matrix3f(a);
      out.lerp(b, lerp);
      return out;
   }

   private static float wrapRadians(float angle) {
      float f = angle % (float) (Math.PI * 2);
      if (f >= (float) Math.PI) {
         f -= (float) (Math.PI * 2);
      }

      if (f < (float) -Math.PI) {
         f += (float) (Math.PI * 2);
      }

      return f;
   }

   private static float rotLerp(float lerp, float r0, float r1) {
      return r0 + lerp * wrapRadians(r1 - r0);
   }

   public static PartPose lerpPartPose(PartPose before, PartPose after, float lerp) {
      return PartPose.offsetAndRotation(
         Mth.lerp(lerp, before.x, after.x),
         Mth.lerp(lerp, before.y, after.y),
         Mth.lerp(lerp, before.z, after.z),
         rotLerp(lerp, before.xRot, after.xRot),
         rotLerp(lerp, before.yRot, after.yRot),
         rotLerp(lerp, before.zRot, after.zRot)
      );
   }

   private static TransfurAnimator.ModelPose transitionModelPose(TransfurAnimator.ModelPose before, TransfurAnimator.ModelPose after, float lerp) {
      PoseStack tmp = new PoseStack();
      tmp.pushPose();
      Matrix4f m = lerpMatrix(before.matrix.pose(), after.matrix.pose(), lerp);
      Matrix3f n = lerpMatrix(before.matrix.normal(), after.matrix.normal(), lerp);
      ((PoseStackExtender)tmp).setPose(m, n);
      return new TransfurAnimator.ModelPose(tmp.last(), lerpPartPose(before.pose, after.pose, lerp));
   }

   private static Optional<HelperModel> maybeReplaceWithHelper(AdvancedHumanoidModel<?> afterModel, Limb limb) {
      return Optional.ofNullable(afterModel.getTransfurHelperModel(limb));
   }

   private static void renderMorphedLimb(
      LivingEntity entity,
      Limb limb,
      HumanoidModel<?> beforeModel,
      AdvancedHumanoidModel<?> afterModel,
      float partialTicks,
      float morphProgress,
      Color3 color,
      float alpha,
      PoseStack stack,
      MultiBufferSource buffer,
      int light,
      @Nullable ResourceLocation texture,
      boolean listenToAfterVisible,
      boolean applyAnimation
   ) {
      ModelPart before = limb.getModelPart(beforeModel);
      ModelPart after = limb.getModelPart(afterModel);
      if (before != null && after != null) {
         if (before.visible) {
            TransfurAnimator.ModelPose beforePose = CAPTURED_MODELS.getOrDefault(before, NULL_POSE);
            TransfurAnimator.ModelPose afterPose = CAPTURED_MODELS.getOrDefault(after, NULL_POSE);
            if (afterPose != NULL_POSE) {
               Optional<HelperModel> helper = maybeReplaceWithHelper(afterModel, limb);
               final TransfurAnimator.ModelPose finalBeforePose = beforePose;
               beforePose = helper.<TransfurAnimator.ModelPose>map(h -> h.prepareModelPart(finalBeforePose, beforeModel)).orElse(beforePose);
               before = helper.map(HelperModel::getModelPart).orElse(before);
               EntityGeometry afterCopied = deepCopyPart(limb.getModelPart(afterModel), afterModel::shouldPartTransfur, listenToAfterVisible);
               EntityGeometry transitionPart = transitionModelPart(
                  before,
                  after,
                  new EntityGeometry(before).collapseSimple(),
                  afterCopied.collapseSimple(),
                  morphProgress,
                  texture == null,
                  listenToAfterVisible
               );
               TransfurAnimator.ModelPose transitionPose = transitionModelPose(beforePose, afterPose, morphProgress);
               if (texture == null) {
                  texture = LimbCoverTransition.LATEX_CUBE;
               }

               VertexConsumer vertexConsumer = buffer.getBuffer(alpha >= 1.0F ? RenderType.entityCutoutNoCull(texture) : RenderType.entityTranslucent(texture));
               int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
               stack.pushPose();
               ((PoseStackExtender)stack).setPose(transitionPose.matrix);
               transitionPart.loadPose(transitionPose.pose);
               if (applyAnimation) {
                  AnimationContainer.getForEntity(entity)
                     .ifPresent(
                        container -> container.getOrderedAnimations()
                              .forEach(instance -> transitionPart.loadPose(instance.animatePartAs(limb, transitionPart.storePose(), partialTicks)))
                     );
               }

               transitionPart.render(stack, vertexConsumer, light, overlay, color.red(), color.green(), color.blue(), alpha);
               stack.popPose();
            }
         }
      }
   }

   public static void renderMorphedEntity(
      LivingEntity entity,
      HumanoidModel<?> beforeModel,
      AdvancedHumanoidModel<?> afterModel,
      float partialTicks,
      float morphProgress,
      Color3 color,
      float alpha,
      PoseStack stack,
      MultiBufferSource buffer,
      int light,
      @Nullable ResourceLocation texture,
      boolean listenToAfterVisible
   ) {
      Arrays.stream(Limb.values())
         .forEach(
            limb -> {
               if (!ChangedCompatibility.isFirstPersonRendering() || limb != Limb.HEAD) {
                  if (!ChangedCompatibility.isFirstPersonRendering() || !entity.isSwimming() || limb != Limb.TORSO) {
                     try {
                        renderMorphedLimb(
                           entity,
                           limb,
                           beforeModel,
                           afterModel,
                           partialTicks,
                           morphProgress,
                           color,
                           alpha,
                           stack,
                           buffer,
                           light,
                           texture,
                           listenToAfterVisible,
                           true
                        );
                     } catch (Exception var16) {
                        CrashReport report = CrashReport.forThrowable(var16, "Rendering transfurring entity's limb");
                        CrashReportCategory category = report.addCategory("Limb being renderered");
                        category.setDetail("Limb Name", limb.getSerializedName());
                        throw new ReportedException(report);
                     }
                  }
               }
            }
         );
   }

   public static float getPreMorphProgression(float transfurProgression) {
      return Transition.easeInOutSine(Mth.clamp(Mth.map(transfurProgression, 0.2F, 0.35F, 0.0F, 1.0F), 0.0F, 1.0F));
   }

   public static float getCoverProgression(float transfurProgression) {
      return Mth.clamp(Mth.map(transfurProgression, 0.0F, 0.33F, 0.0F, 1.0F), 0.0F, 1.0F);
   }

   public static float getCoverAlpha(float transfurProgression) {
      return Mth.clamp(Mth.map(transfurProgression, 0.33F, 0.45F, 1.0F, 0.0F), 0.0F, 1.0F);
   }

   public static float getMorphAlpha(float transfurProgression) {
      return transfurProgression < 0.5F
         ? Mth.clamp(Mth.map(transfurProgression, 0.35F, 0.45F, 0.0F, 1.0F), 0.0F, 1.0F)
         : Mth.clamp(Mth.map(transfurProgression, 0.8F, 0.85F, 1.0F, 0.0F), 0.0F, 1.0F);
   }

   private static void renderCoveringLimb(
      LivingEntity entity,
      TransfurVariantInstance<?> variant,
      float partialTicks,
      float coverProgress,
      float coverAlpha,
      ModelPart part,
      Limb limb,
      PoseStack stack,
      MultiBufferSource buffer,
      int light,
      boolean applyAnimation
   ) {
      float progress = switch (limb) {
         case HEAD -> variant.transfurContext.cause().getHeadProgress(coverProgress);
         case TORSO -> variant.transfurContext.cause().getTorsoProgress(coverProgress);
         case LEFT_ARM -> variant.transfurContext.cause().getLeftArmProgress(coverProgress);
         case RIGHT_ARM -> variant.transfurContext.cause().getRightArmProgress(coverProgress);
         case LEFT_LEG -> variant.transfurContext.cause().getLeftLegProgress(coverProgress);
         case RIGHT_LEG -> variant.transfurContext.cause().getRightLegProgress(coverProgress);
         default -> 1.0F;
      };

      LimbCoverTransition transition = switch (limb) {
         case HEAD -> variant.transfurContext.cause().getHeadTransition();
         case TORSO -> variant.transfurContext.cause().getTorsoTransition();
         case LEFT_ARM -> variant.transfurContext.cause().getLeftArmTransition();
         case RIGHT_ARM -> variant.transfurContext.cause().getRightArmTransition();
         case LEFT_LEG -> variant.transfurContext.cause().getLeftLegTransition();
         case RIGHT_LEG -> variant.transfurContext.cause().getRightLegTransition();
         default -> LimbCoverTransition.INSTANT;
      };
      if (!(progress <= 0.0F)) {
         float shrink = (coverAlpha - 1.0F) * 0.5F;
         EntityGeometry copiedPart = deepCopyPart(part, pred -> true, false).offsetSize(shrink, shrink, shrink);
         TransfurAnimator.ModelPose pose = CAPTURED_MODELS.getOrDefault(part, NULL_POSE);
         stack.pushPose();
         ((PoseStackExtender)stack).setPose(pose.matrix);
         stack.scale(1.005F, 1.005F, 1.005F);
         stack.translate(0.0F, -0.0025F, 0.0F);
         float alpha = transition.getAlphaForProgress(progress);
         VertexConsumer vertexConsumer = buffer.getBuffer(
            alpha >= 1.0F ? RenderType.entityCutoutNoCull(transition.getTextureForProgress(progress)) : RenderType.entityTranslucent(transition.getTextureForProgress(progress))
         );
         Color3 color = variant.getTransfurColor();
         copiedPart.loadPose(pose.pose);
         if (applyAnimation) {
            AnimationContainer.getForEntity(entity)
               .ifPresent(
                  container -> container.getOrderedAnimations()
                        .forEach(instance -> copiedPart.loadPose(instance.animatePartAs(limb, copiedPart.storePose(), partialTicks)))
               );
         }

         copiedPart.render(stack, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), color.red(), color.green(), color.blue(), alpha);
         stack.popPose();
      }
   }

   private static Optional<HumanoidArmorLayer<?, ?, ?>> findArmorLayer(LivingEntityRenderer<?, ?> renderer) {
      for (RenderLayer<? extends LivingEntity, ? extends EntityModel<? extends LivingEntity>> layer : renderer.layers) {
         if (layer instanceof HumanoidArmorLayer<?, ?, ?> armorLayer) {
            return Optional.of(armorLayer);
         }
      }

      return Optional.empty();
   }

   private static Optional<AccessoryLayer<?, ?>> findAccessoryLayer(LivingEntityRenderer<?, ?> renderer) {
      for (RenderLayer<? extends LivingEntity, ? extends EntityModel<? extends LivingEntity>> layer : renderer.layers) {
         if (layer instanceof AccessoryLayer<?, ?> accessoryLayer) {
            return Optional.of(accessoryLayer);
         }
      }

      return Optional.empty();
   }

   public static void renderTransfurringPlayer(
      Player player, TransfurVariantInstance<?> variant, PoseStack stack, MultiBufferSource buffer, int light, float partialTick
   ) {
      Minecraft minecraft = Minecraft.getInstance();
      EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
      EntityRenderer<? super Player> playerRenderer = dispatcher.getRenderer(player);
      EntityRenderer<? super ChangedEntity> latexRenderer = dispatcher.getRenderer(variant.getChangedEntity());
      if (playerRenderer instanceof LivingEntityRenderer<?, ?> livingPlayerRenderer) {
         if (livingPlayerRenderer.getModel() instanceof HumanoidModel<?> playerHumanoidModel) {
            if (latexRenderer instanceof AdvancedHumanoidRenderer latexHumanoidRenderer) {
               int variantLight = FormRenderHandler.maxPackedLight(light, ((LivingEntityRenderer)latexHumanoidRenderer).getPackedLightCoords(variant.getChangedEntity(), partialTick));
               float transfurProgression = variant.getTransfurProgression(partialTick);
               float coverProgress = getCoverProgression(transfurProgression);
               float coverAlpha = Transition.easeInOutSine(getCoverAlpha(transfurProgression));
               float morphProgress = variant.getMorphProgression(partialTick);
               float morphAlpha = Transition.easeInOutSine(getMorphAlpha(transfurProgression));
               if (morphAlpha < 1.0F) {
                  if (coverProgress < 1.0F) {
                     forceRenderPlayer = true;
                     FormRenderHandler.renderLiving(player, stack, buffer, light, partialTick);
                     ChangedCompatibility.forceIsFirstPersonRenderingToFrozen();
                     forceRenderPlayer = false;
                  } else if (morphProgress > 0.5F) {
                     FormRenderHandler.renderLiving(variant.getChangedEntity(), stack, buffer, variantLight, partialTick);
                  }
               }

               if (coverAlpha > 0.0F) {
                  if (!ChangedCompatibility.isFirstPersonRendering()) {
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.head, Limb.HEAD, stack, buffer, variantLight, true
                     );
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, coverAlpha, playerHumanoidModel.hat, Limb.HEAD, stack, buffer, variantLight, true
                     );
                  }

                  if (!ChangedCompatibility.isFirstPersonRendering() || !player.isSwimming()) {
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.body, Limb.TORSO, stack, buffer, variantLight, true
                     );
                  }

                  renderCoveringLimb(
                     player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.leftArm, Limb.LEFT_ARM, stack, buffer, variantLight, true
                  );
                  renderCoveringLimb(
                     player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.rightArm, Limb.RIGHT_ARM, stack, buffer, variantLight, true
                  );
                  renderCoveringLimb(
                     player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.leftLeg, Limb.LEFT_LEG, stack, buffer, variantLight, true
                  );
                  renderCoveringLimb(
                     player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.rightLeg, Limb.RIGHT_LEG, stack, buffer, variantLight, true
                  );
                  if (playerHumanoidModel instanceof PlayerModel<?> playerModel) {
                     if (!ChangedCompatibility.isFirstPersonRendering() || !player.isSwimming()) {
                        renderCoveringLimb(
                           player, variant, partialTick, coverProgress, coverAlpha, playerModel.jacket, Limb.TORSO, stack, buffer, variantLight, true
                        );
                     }

                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, coverAlpha, playerModel.leftSleeve, Limb.LEFT_ARM, stack, buffer, variantLight, true
                     );
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, coverAlpha, playerModel.rightSleeve, Limb.RIGHT_ARM, stack, buffer, variantLight, true
                     );
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, coverAlpha, playerModel.leftPants, Limb.LEFT_LEG, stack, buffer, variantLight, true
                     );
                     renderCoveringLimb(
                        player, variant, partialTick, coverProgress, coverAlpha, playerModel.rightPants, Limb.RIGHT_LEG, stack, buffer, variantLight, true
                     );
                  }
               }

               int coverLight = FormRenderHandler.lerpPackedLight(light, variantLight, coverProgress);
               if (morphAlpha > 0.0F) {
                  Color3 colors = variant.getTransfurColor();

                  try {
                     renderMorphedEntity(
                        player,
                        playerHumanoidModel,
                        latexHumanoidRenderer.getModel(variant.getChangedEntity()),
                        partialTick,
                        morphProgress,
                        colors,
                        morphAlpha,
                        stack,
                        buffer,
                        variantLight,
                        null,
                        false
                     );
                  } catch (Exception var23) {
                     CrashReport report = CrashReport.forThrowable(var23, "Rendering entity partially transfurred");
                     throw new ReportedException(report);
                  }
               }

               if (coverProgress >= 1.0F) {
                  findArmorLayer(livingPlayerRenderer)
                     .ifPresent(
                        armorLayer -> Arrays.stream(EquipmentSlot.values())
                              .filter(slot -> slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                              .forEach(
                                 armorSlot -> {
                                    ItemStack item = player.getItemBySlot(armorSlot);
                                    ResourceLocation texture = null;
                                    if (item.getItem() instanceof ArmorItem armorItem) {
                                       var layer = armorItem.getMaterial().value().layers().get(0);
                                       texture = net.neoforged.neoforge.client.ClientHooks.getArmorTexture(player, item, layer, false, armorSlot);
                                    }

                                    if (texture != null) {
                                       HumanoidModel model = armorLayer.getArmorModel(armorSlot);
                                       ((net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer)armorLayer).setPartVisibility(model, armorSlot);
                                       LatexHumanoidArmorModel afterModel = latexHumanoidRenderer.getArmorLayer()
                                          .getArmorModel(variant.getChangedEntity(), armorSlot);

                                       try {
                                          afterModel.prepareVisibility(armorSlot, item);
                                          renderMorphedEntity(
                                             player,
                                             model,
                                             afterModel,
                                             partialTick,
                                             morphProgress,
                                             Color3.WHITE,
                                             1.0F,
                                             stack,
                                             buffer,
                                             coverLight,
                                             texture,
                                             true
                                          );
                                       } catch (Exception var17x) {
                                          CrashReport reportx = CrashReport.forThrowable(var17x, "Rendering transfurring entity's armor");
                                          CrashReportCategory category = reportx.addCategory("Armor being rendered");
                                          category.setDetail("Armor Item", item);
                                          category.setDetail("Armor Slot", armorSlot);
                                          throw new ReportedException(reportx);
                                       }
                                    }
                                 }
                              )
                     );
                  Predicate<AccessorySlotType> slotTypePredicate = AccessoryEntities.INSTANCE
                     .canEntityTypeUseSlot(AccessoryEntities.getApparentEntityType(variant.getChangedEntity()));
                  findAccessoryLayer(livingPlayerRenderer)
                     .flatMap(accessoryLayer -> AccessorySlots.getForEntity(player))
                     .ifPresent(
                        slots -> slots.forEachSlot(
                              (slotType, itemStack) -> {
                                 if (!itemStack.isEmpty()) {
                                    if (slotTypePredicate.test(slotType) && slotType.canHoldItem(itemStack, player)) {
                                       AccessorySlotContext<Player> slotContextPlayer = new AccessorySlotContext(player, slotType, itemStack);
                                       AccessorySlotContext<ChangedEntity> slotContextVariant = new AccessorySlotContext(
                                          variant.getChangedEntity(), slotType, itemStack
                                       );
                                       AccessoryLayer.getRenderer(itemStack.getItem())
                                          .ifPresent(
                                             renderer -> {
                                                if (renderer instanceof TransitionalAccessory transitionalAccessory) {
                                                   Optional<ResourceLocation> texture = transitionalAccessory.getModelTexture(slotContextVariant);
                                                   Optional<HumanoidModel<?>> before = transitionalAccessory.getBeforeModel(
                                                      slotContextPlayer, livingPlayerRenderer
                                                   );
                                                   if (texture.isEmpty() || before.isEmpty()) {
                                                      return;
                                                   }

                                                   transitionalAccessory.getAfterModels(slotContextPlayer, latexHumanoidRenderer)
                                                      .forEach(
                                                         after -> {
                                                            try {
                                                               renderMorphedEntity(
                                                                  player,
                                                                  before.get(),
                                                                  (AdvancedHumanoidModel<?>)after,
                                                                  partialTick,
                                                                  morphProgress,
                                                                  Color3.WHITE,
                                                                  1.0F,
                                                                  stack,
                                                                  buffer,
                                                                  coverLight,
                                                                  texture.get(),
                                                                  true
                                                               );
                                                            } catch (Exception var14x) {
                                                               CrashReport reportx = CrashReport.forThrowable(
                                                                  var14x, "Rendering transfurring entity's accessories"
                                                               );
                                                               CrashReportCategory category = reportx.addCategory("Accessory being rendered");
                                                               category.setDetail("Accessory Item", itemStack);
                                                               category.setDetail("Accessory Slot", ChangedRegistry.ACCESSORY_SLOTS.getKey(slotType));
                                                               throw new ReportedException(reportx);
                                                            }
                                                         }
                                                      );
                                                }
                                             }
                                          );
                                    }
                                 }
                              }
                           )
                     );
               }
            }
         }
      }
   }

   public static void renderTransfurringArm(
      Player player,
      HumanoidArm arm,
      PartPose armPose,
      TransfurVariantInstance<?> variant,
      PoseStack stack,
      MultiBufferSource buffer,
      int light,
      float partialTick,
      @Nullable ResourceLocation texture
   ) {
      Minecraft minecraft = Minecraft.getInstance();
      EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
      EntityRenderer<? super Player> playerRenderer = dispatcher.getRenderer(player);
      EntityRenderer<? super ChangedEntity> latexRenderer = dispatcher.getRenderer(variant.getChangedEntity());
      if (playerRenderer instanceof LivingEntityRenderer<?, ?> livingPlayerRenderer) {
         if (livingPlayerRenderer.getModel() instanceof HumanoidModel<?> playerHumanoidModel) {
            if (latexRenderer instanceof AdvancedHumanoidRenderer<?, ?> latexHumanoidRenderer) {
               int variantLight = FormRenderHandler.maxPackedLight(light, ((LivingEntityRenderer)latexHumanoidRenderer).getPackedLightCoords(variant.getChangedEntity(), partialTick));
               float transfurProgression = variant.getTransfurProgression(partialTick);
               float coverProgress = getCoverProgression(transfurProgression);
               float coverAlpha = Transition.easeInOutSine(getCoverAlpha(transfurProgression));
               float morphProgress = variant.getMorphProgression(partialTick);
               float morphAlpha = Transition.easeInOutSine(getMorphAlpha(transfurProgression));
               if (morphAlpha < 1.0F) {
                  if (coverProgress < 1.0F) {
                     forceRenderPlayer = true;
                     FormRenderHandler.renderHand(player, arm, armPose, stack, buffer, light, partialTick);
                     ChangedCompatibility.forceIsFirstPersonRenderingToFrozen();
                     forceRenderPlayer = false;
                  } else if (morphProgress > 0.5F) {
                     FormRenderHandler.renderHand(variant.getChangedEntity(), arm, armPose, stack, buffer, variantLight, partialTick);
                  }
               }

               Limb limb = arm == HumanoidArm.LEFT ? Limb.LEFT_ARM : Limb.RIGHT_ARM;
               if (coverAlpha > 0.0F) {
                  switch (arm) {
                     case RIGHT:
                        renderCoveringLimb(
                           player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.rightArm, Limb.RIGHT_ARM, stack, buffer, variantLight, false
                        );
                        break;
                     case LEFT:
                        renderCoveringLimb(
                           player, variant, partialTick, coverProgress, 1.0F, playerHumanoidModel.leftArm, Limb.LEFT_ARM, stack, buffer, variantLight, false
                        );
                  }

                  if (playerHumanoidModel instanceof PlayerModel<?> playerModel) {
                     switch (arm) {
                        case RIGHT:
                           renderCoveringLimb(
                              player, variant, partialTick, coverProgress, 1.0F, playerModel.rightSleeve, Limb.RIGHT_ARM, stack, buffer, variantLight, false
                           );
                           break;
                        case LEFT:
                           renderCoveringLimb(
                              player, variant, partialTick, coverProgress, 1.0F, playerModel.leftSleeve, Limb.LEFT_ARM, stack, buffer, variantLight, false
                           );
                     }
                  }
               }

               if (!(morphAlpha <= 0.0F)) {
                  Color3 color = variant.getTransfurColor();

                  try {
                     renderMorphedLimb(
                        player,
                        limb,
                        playerHumanoidModel,
                        latexHumanoidRenderer.getModel(variant.getChangedEntity()),
                        partialTick,
                        morphProgress,
                        color,
                        morphAlpha,
                        stack,
                        buffer,
                        light,
                        texture,
                        false,
                        false
                     );
                  } catch (Exception var27) {
                     CrashReport report = CrashReport.forThrowable(var27, "Rendering transfurring entity's arm");
                     CrashReportCategory category = report.addCategory("Limb being rendered");
                     category.setDetail("Limb Name", limb.getSerializedName());
                     throw new ReportedException(report);
                  }
               }
            }
         }
      }
   }

   public static void startCapture() {
      capturingPose = true;
      CAPTURED_MODELS.clear();
   }

   public static void endCapture() {
      capturingPose = false;
   }

   public static boolean shouldRenderHuman() {
      return capturingPose || forceRenderPlayer;
   }

   public static boolean isCapturing() {
      return capturingPose;
   }

   public static boolean capture(ModelPart part, PoseStack pose) {
      if (!capturingPose) {
         return false;
      } else {
         if (!CAPTURED_MODELS.containsKey(part)) {
            CAPTURED_MODELS.put(part, new TransfurAnimator.ModelPose(((PoseStackExtender)pose).copyLast(), part.storePose()));
         }

         return true;
      }
   }

   public static <T extends LivingEntity, M extends EntityModel<T>> boolean isLayerAllowed(RenderLayer<T, M> layer) {
      if (layer instanceof HumanoidArmorLayer) {
         return true;
      } else {
         return layer instanceof LatexHumanoidArmorLayer ? true : layer instanceof AccessoryLayer;
      }
   }

   public static record ModelPose(Pose matrix, PartPose pose) {
      public TransfurAnimator.ModelPose translate(float x, float y, float z) {
         return new TransfurAnimator.ModelPose(
            this.matrix,
            PartPose.offsetAndRotation(
               this.pose.x + x, this.pose.y + y, this.pose.z + z, this.pose.xRot, this.pose.yRot, this.pose.zRot
            )
         );
      }

      public TransfurAnimator.ModelPose copyRotation(ModelPart part) {
         return new TransfurAnimator.ModelPose(
            this.matrix, PartPose.offsetAndRotation(this.pose.x, this.pose.y, this.pose.z, part.xRot, part.yRot, part.zRot)
         );
      }

      public TransfurAnimator.ModelPose averageRotation(ModelPart part1, ModelPart part2) {
         return new TransfurAnimator.ModelPose(
            this.matrix,
            PartPose.offsetAndRotation(
               this.pose.x,
               this.pose.y,
               this.pose.z,
               (part1.xRot + part2.xRot) / 2.0F,
               (part1.yRot + part2.yRot) / 2.0F,
               (part1.zRot + part2.zRot) / 2.0F
            )
         );
      }
   }
}
