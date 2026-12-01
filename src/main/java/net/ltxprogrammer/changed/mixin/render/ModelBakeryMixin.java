package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.math.Transformation;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.client.BakeryExtender;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ModelBakery.class})
public abstract class ModelBakeryMixin implements BakeryExtender {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   @Final
   private Map<Object, BakedModel> bakedCache;
   @Shadow
   @Final
   private Map<ResourceLocation, UnbakedModel> unbakedCache;

   @Shadow
   protected abstract void registerModelAndLoadDependencies(ModelResourceLocation var1, UnbakedModel var2);

   @Shadow
   abstract UnbakedModel getModel(ResourceLocation var1);

   @Shadow
   protected abstract BlockModel loadBlockModel(ResourceLocation var1) throws IOException;

   @WrapMethod(
      method = {"registerModelAndLoadDependencies"}
   )
   public void orLoadAbilityModel(ModelResourceLocation modelLocation, UnbakedModel model, Operation<Void> original) {
      if (Objects.equals(modelLocation.getVariant(), "ability")) {
         try {
            ResourceLocation resourcelocation = modelLocation.id().withPrefix("ability/");
            BlockModel blockmodel = this.loadBlockModel(resourcelocation);
            original.call(modelLocation, blockmodel);
            this.unbakedCache.put(resourcelocation, blockmodel);
            return;
         } catch (IOException e) {
            LOGGER.warn("Unable to load ability model: '{}'", modelLocation, e);
         }
      }

      original.call(modelLocation, model);
   }

   @Unique
   @Override
   public void removeFromCacheIf(Predicate<Triple<ResourceLocation, Transformation, Boolean>> predicate) {
      this.bakedCache.keySet().removeIf(key -> {
         try {
            var cls = key.getClass();
            ResourceLocation id = (ResourceLocation) cls.getMethod("id").invoke(key);
            Transformation transformation = (Transformation) cls.getMethod("transformation").invoke(key);
            boolean uvLocked = (Boolean) cls.getMethod("isUvLocked").invoke(key);
            return predicate.test(Triple.of(id, transformation, uvLocked));
         } catch (ReflectiveOperationException e) {
            return false;
         }
      });
   }
}
