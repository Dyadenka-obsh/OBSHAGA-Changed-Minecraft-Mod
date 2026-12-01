package net.ltxprogrammer.changed.client.tfanimations;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

public interface HelperModel extends Supplier<ModelPart> {
   ModelPart getModelPart();

   TransfurAnimator.ModelPose prepareModelPart(TransfurAnimator.ModelPose var1, HumanoidModel<?> var2);

   void transitionOriginal(HumanoidModel<?> var1, float var2);

   default ModelPart get() {
      return this.getModelPart();
   }

   static HelperModel fixed(final ModelPart part) {
      return new HelperModel() {
         @Override
         public ModelPart getModelPart() {
            return part;
         }

         @Override
         public TransfurAnimator.ModelPose prepareModelPart(TransfurAnimator.ModelPose before, HumanoidModel<?> model) {
            return before;
         }

         @Override
         public void transitionOriginal(HumanoidModel<?> model, float preMorphProgression) {
         }
      };
   }

   static HelperModel withPrepare(
      final ModelPart part, final HelperModel.TriFunction<TransfurAnimator.ModelPose, ModelPart, HumanoidModel<?>, TransfurAnimator.ModelPose> fn
   ) {
      return new HelperModel() {
         @Override
         public ModelPart getModelPart() {
            return part;
         }

         @Override
         public TransfurAnimator.ModelPose prepareModelPart(TransfurAnimator.ModelPose before, HumanoidModel<?> model) {
            return fn.apply(before, part, model);
         }

         @Override
         public void transitionOriginal(HumanoidModel<?> model, float preMorphProgression) {
         }
      };
   }

   static HelperModel withPrepareAndTransition(
      final ModelPart part,
      final HelperModel.TriFunction<TransfurAnimator.ModelPose, ModelPart, HumanoidModel<?>, TransfurAnimator.ModelPose> fn,
      final BiConsumer<HumanoidModel<?>, Float> transition
   ) {
      return new HelperModel() {
         @Override
         public ModelPart getModelPart() {
            return part;
         }

         @Override
         public TransfurAnimator.ModelPose prepareModelPart(TransfurAnimator.ModelPose before, HumanoidModel<?> model) {
            return fn.apply(before, part, model);
         }

         @Override
         public void transitionOriginal(HumanoidModel<?> model, float preMorphProgression) {
            transition.accept(model, preMorphProgression);
         }
      };
   }

   public interface TriFunction<P0, P1, P2, R> {
      R apply(P0 var1, P1 var2, P2 var3);
   }
}
