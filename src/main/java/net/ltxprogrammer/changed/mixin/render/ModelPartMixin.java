package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.ltxprogrammer.changed.client.CubeExtender;
import net.ltxprogrammer.changed.client.ModelPartExtender;
import net.ltxprogrammer.changed.client.Triangle;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.tfanimations.TransfurAnimator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ModelPart.class})
public abstract class ModelPartMixin implements ModelPartExtender {
   @Shadow
   @Final
   public Map<String, ModelPart> children;
   @Shadow
   public boolean visible;
   @Shadow
   @Final
   public List<Cube> cubes;
   @Unique
   public List<Triangle> triangles = new ArrayList<>();

   @Unique
   private List<Triangle> getOrCreateTriangles() {
      if (this.triangles == null) {
         this.triangles = new ArrayList<>();
      }

      return this.triangles;
   }

   @Shadow
   public abstract void translateAndRotate(PoseStack var1);

   @Inject(
      method = {"compile"},
      at = {@At("HEAD")}
   )
   public void andCompileTriangles(
      Pose pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, CallbackInfo ci
   ) {
      if (this.triangles == null || this.triangles.isEmpty()) {
         return;
      }

      float red = FastColor.ARGB32.red(color) / 255.0F;
      float green = FastColor.ARGB32.green(color) / 255.0F;
      float blue = FastColor.ARGB32.blue(color) / 255.0F;
      float alpha = FastColor.ARGB32.alpha(color) / 255.0F;
      this.triangles.forEach(triangle -> triangle.compile(pose, consumer, packedLight, packedOverlay, red, green, blue, alpha));
   }

   @WrapOperation(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;isEmpty()Z"
      )}
   )
   public boolean hasNoCubesOrTriangles(List<Cube> instance, Operation<Boolean> original) {
      return (Boolean)original.call(new Object[]{instance}) && (this.triangles == null || this.triangles.isEmpty());
   }

   @Override
   public void addTriangle(Triangle triangle) {
      this.getOrCreateTriangles().add(triangle);
   }

   @Override
   public Cube getRandomCubeWeighted(RandomSource random) {
      float[] weights = new float[this.cubes.size()];
      float totalWeight = 0.0F;

      for (int i = 0; i < this.cubes.size(); i++) {
         Cube cube = this.cubes.get(i);
         Vector3f min = ((CubeExtender)cube).getVisualMin();
         Vector3f max = ((CubeExtender)cube).getVisualMax();
         if (min == null) {
            weights[i] = 0.0F;
         } else {
            if (max.x == min.x) {
               weights[i] = Math.abs((max.y - min.y) * (max.z - min.z));
            } else if (max.y == min.y) {
               weights[i] = Math.abs((max.x - min.x) * (max.z - min.z));
            } else if (max.z == min.z) {
               weights[i] = Math.abs((max.x - min.x) * (max.y - min.y));
            } else {
               weights[i] = Math.abs((max.x - min.x) * (max.y - min.y) * (max.z - min.z));
            }

            totalWeight += weights[i];
         }
      }

      float chosenPolygon = random.nextFloat() * totalWeight;

      for (int ix = 0; ix < this.cubes.size(); ix++) {
         if (!(weights[ix] <= 0.0F) && !((chosenPolygon -= weights[ix]) > 0.0F)) {
            return this.cubes.get(ix);
         }
      }

      throw new IndexOutOfBoundsException();
   }

   @WrapMethod(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"}
   )
   public void orCapturePartPose(
      PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color, Operation<Void> original
   ) {
      if (TransfurAnimator.isCapturing()) {
         pose.pushPose();
         if (TransfurAnimator.capture((ModelPart)(Object)this, pose)) {
            this.translateAndRotate(pose);

            for (ModelPart modelpart : this.children.values()) {
               modelpart.render(pose, buffer, packedLight, packedOverlay, color);
            }
         }

         pose.popPose();
      } else if (!LatexParticlesLayer.isCapturing()) {
         original.call(new Object[]{pose, buffer, packedLight, packedOverlay, color});
      } else {
         pose.pushPose();
         this.translateAndRotate(pose);
         if (LatexParticlesLayer.capture((ModelPart)(Object)this, pose)) {
            for (ModelPart modelpart : this.children.values()) {
               modelpart.render(pose, buffer, packedLight, packedOverlay, color);
            }
         }

         pose.popPose();
      }
   }
}
