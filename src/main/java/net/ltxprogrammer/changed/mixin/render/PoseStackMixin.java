package net.ltxprogrammer.changed.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Deque;
import java.util.function.Function;
import net.ltxprogrammer.changed.client.PoseStackExtender;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({PoseStack.class})
public abstract class PoseStackMixin implements PoseStackExtender {
   @Shadow
   @Final
   private Deque<Pose> poseStack;

   @Shadow
   public abstract void pushPose();

   @Shadow
   public abstract void popPose();

   @Shadow
   public abstract Pose last();

   @Override
   public <T> T popAndRepush(Function<Pose, T> fn) {
      Pose originalLast = this.poseStack.removeLast();
      this.pushPose();
      T returnValue = fn.apply(this.poseStack.getLast());
      this.popPose();
      this.poseStack.addLast(originalLast);
      return returnValue;
   }

   @Override
   public Pose first() {
      return this.poseStack.getFirst();
   }

   @Override
   public void setPose(Pose pose) {
      this.popPose();
      this.poseStack.addLast(pose);
   }

   @Override
   public void setPose(Matrix4f pose, Matrix3f normal) {
      Pose l = this.last();
      l.pose().set(pose);
      l.normal().set(normal);
   }

   @Override
   public Pose copyLast() {
      PoseStack nstack = new PoseStack();
      ((PoseStackExtender)nstack).setPose(this.last().pose(), this.last().normal());
      return nstack.last();
   }
}
