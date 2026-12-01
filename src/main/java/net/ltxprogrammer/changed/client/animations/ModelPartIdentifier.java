package net.ltxprogrammer.changed.client.animations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ModelPartIdentifier(@Nullable Limb limb, @Nullable LimbExtension extension, @Nullable String param) implements StringRepresentable {
   private static final String MATCH_ANY = "any";
   public static final Codec<ModelPartIdentifier> CODEC = Codec.STRING
      .comapFlatMap(
         string -> {
            if (string.contains("/")) {
               int slashIndx = string.indexOf(47);
               int tagIndx = string.indexOf(35);
               String param = tagIndx == -1 ? null : string.substring(tagIndx + 1);
               String limbName = string.substring(0, slashIndx);
               String extensionName = tagIndx == -1 ? string.substring(slashIndx + 1) : string.substring(slashIndx + 1, tagIndx);
               return ResourceLocation.read(extensionName)
                  .flatMap(LimbExtensions::fromSerial)
                  .flatMap(
                     extension -> "any".equals(limbName)
                           ? DataResult.success(forExtension(extension, param))
                           : Limb.fromSerial(limbName).map(limb -> forLimbAndExtension(limb, extension, param))
                  );
            } else {
               return Limb.fromSerial(string).map(ModelPartIdentifier::forLimb);
            }
         },
         ModelPartIdentifier::getSerializedName
      );

   public static ModelPartIdentifier forLimb(Limb limb) {
      return new ModelPartIdentifier(limb, null, null);
   }

   public static ModelPartIdentifier forExtension(LimbExtension extension) {
      return new ModelPartIdentifier(null, extension, null);
   }

   public static ModelPartIdentifier forLimbAndExtension(Limb limb, LimbExtension extension) {
      return new ModelPartIdentifier(limb, extension, null);
   }

   public static ModelPartIdentifier forExtension(LimbExtension extension, @Nullable String param) {
      return new ModelPartIdentifier(null, extension, param);
   }

   public static ModelPartIdentifier forLimbAndExtension(Limb limb, LimbExtension extension, @Nullable String param) {
      return new ModelPartIdentifier(limb, extension, param);
   }

   public boolean isVanillaPart() {
      return this.extension == null && this.limb != null && this.limb.isVanillaPart();
   }

   @Nullable
   public ModelPart getModelPart(HumanoidModel<?> model) {
      return this.extension == null && this.limb != null && this.limb.isVanillaPart() ? this.limb.getModelPart(model) : null;
   }

   public Optional<ModelPart> getModelPartSafe(HumanoidModel<?> model) {
      return Optional.ofNullable(this.getModelPart(model));
   }

   @Nullable
   private HumanoidAnimator<?, ?> getAnimatorOrNull(AdvancedHumanoidModel<?> model, ChangedEntity entity) {
      return ((AdvancedHumanoidModel<ChangedEntity>)model).getAnimator(entity);
   }

   @Nullable
   public ModelPart getModelPart(AdvancedHumanoidModel<?> model, ChangedEntity entity) {
      if (this.extension == null && this.limb != null) {
         return this.limb.getModelPart(model);
      } else if (this.extension != null && this.limb != null) {
         return this.extension.acceptsLimb(this.limb)
            ? this.extension.getModelPart(this.getAnimatorOrNull(model, entity), this.limb, this.limb.getModelPart(model), this.param)
            : null;
      } else if (this.extension != null) {
         HumanoidAnimator<?, ? extends AdvancedHumanoidModel<?>> animator = (HumanoidAnimator<?, ? extends AdvancedHumanoidModel<?>>)this.getAnimatorOrNull(
            model, entity
         );
         return Arrays.stream(Limb.values())
            .filter(this.extension::acceptsLimb)
            .map(limb -> this.extension.getModelPartSafe(animator, limb, limb.getModelPart(model), this.param))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .findFirst()
            .orElse(null);
      } else {
         return null;
      }
   }

   public Optional<ModelPart> getModelPartSafe(AdvancedHumanoidModel<?> model, ChangedEntity entity) {
      return Optional.ofNullable(this.getModelPart(model, entity));
   }

   @Override
   public String toString() {
      return this.getSerializedName();
   }

   @NotNull
   public String getSerializedName() {
      if (this.extension != null) {
         return this.param != null
            ? (this.limb == null ? "any" : this.limb.getSerializedName()) + "/" + LimbExtensions.toSerial(this.extension) + "#" + this.param
            : (this.limb == null ? "any" : this.limb.getSerializedName()) + "/" + LimbExtensions.toSerial(this.extension);
      } else {
         return Objects.requireNonNull(this.limb).getSerializedName();
      }
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof ModelPartIdentifier other)
         ? false
         : Objects.equals(this.limb, other.limb)
            && Objects.equals(this.extension, other.extension)
            && (this.extension == null || Objects.equals(this.param, other.param));
   }

   public boolean hasExtension() {
      return this.extension != null;
   }
}
