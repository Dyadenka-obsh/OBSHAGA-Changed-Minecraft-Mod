package net.ltxprogrammer.changed.client.animations;

import java.util.Optional;
import java.util.Set;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class LimbExtension {
   public abstract boolean acceptsLimb(@Nullable Limb var1);

   @Nullable
   public abstract ModelPart getModelPart(@Nullable HumanoidAnimator<?, ?> var1, @NotNull Limb var2, @Nullable ModelPart var3, String var4);

   public Optional<ModelPart> getModelPartSafe(HumanoidAnimator<?, ?> animator, @NotNull Limb limb, @Nullable ModelPart limbRoot, String param) {
      return Optional.ofNullable(this.getModelPart(animator, limb, limbRoot, param));
   }

   public static LimbExtension simple(Set<Limb> parents, String childName) {
      return forFetcher(
         parents, (animator, limb, limbRoot, param) -> limbRoot != null && limbRoot.children.containsKey(childName) ? limbRoot.getChild(childName) : null
      );
   }

   public static LimbExtension forFetcher(final Set<Limb> parents, final LimbExtension.ModelPartFetcher fetcher) {
      return new LimbExtension() {
         @Override
         public boolean acceptsLimb(@Nullable Limb limb) {
            return parents.contains(limb);
         }

         @Nullable
         @Override
         public ModelPart getModelPart(@Nullable HumanoidAnimator<?, ?> animator, @NotNull Limb limb, @Nullable ModelPart limbRoot, String param) {
            return fetcher.getModelPart(animator, limb, limbRoot, param);
         }
      };
   }

   public static <T extends HumanoidAnimator.Animator<?, ?>> LimbExtension forAnimator(
      final Set<Limb> parents, final Class<?> animatorBaseClass, final LimbExtension.ModelPartFetcherWithStage<T> fetcher
   ) {
      return new LimbExtension() {
         @Override
         public boolean acceptsLimb(@Nullable Limb limb) {
            return parents.contains(limb);
         }

         @Nullable
         @Override
         public ModelPart getModelPart(@Nullable HumanoidAnimator<?, ?> animator, @NotNull Limb limb, @Nullable ModelPart limbRoot, String param) {
            return animator == null
               ? null
               : animator.getAnimators(HumanoidAnimator.AnimateStage.INIT)
                  .filter(subAnimator -> animatorBaseClass.isAssignableFrom(subAnimator.getClass()))
                  .findFirst()
                  .map(subAnimator -> fetcher.getModelPart((T)subAnimator, limb, limbRoot, param))
                  .orElse(null);
         }
      };
   }

   public interface ModelPartFetcher {
      @Nullable
      ModelPart getModelPart(@Nullable HumanoidAnimator<?, ?> var1, @NotNull Limb var2, @Nullable ModelPart var3, String var4);
   }

   public interface ModelPartFetcherWithStage<T extends HumanoidAnimator.Animator<?, ?>> {
      @Nullable
      ModelPart getModelPart(T var1, @NotNull Limb var2, @Nullable ModelPart var3, String var4);
   }
}
