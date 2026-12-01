package net.ltxprogrammer.changed.client.animations;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.animation.AnimationAssociation;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class AnimationAssociations extends SimplePreparableReloadListener<ImmutableMultimap<ResourceLocation, AnimationAssociation>> {
   public static AnimationAssociations INSTANCE = new AnimationAssociations();
   private static ImmutableMultimap<ResourceLocation, AnimationAssociation> associations;

   private void processJSONFile(Builder<ResourceLocation, AnimationAssociation> map, ResourceLocation filename, JsonObject root) {
      root.entrySet()
         .forEach(
            entry -> {
               JsonObject object = ((JsonElement)entry.getValue()).getAsJsonObject();
               AnimationCategory category = AnimationCategory.fromSerial(GsonHelper.getAsString(object, "category")).getOrThrow();
               object.getAsJsonArray("animations")
                  .forEach(
                     animation -> {
                        JsonObject animationObject = animation.getAsJsonObject();
                        map.put(
                           ResourceLocation.parse((String)entry.getKey()),
                           new AnimationAssociation(
                              category, ResourceLocation.parse(animationObject.get("name").getAsString()), animationObject.getAsJsonObject("criteria")
                           )
                        );
                     }
                  );
            }
         );
   }

   @NotNull
   protected ImmutableMultimap<ResourceLocation, AnimationAssociation> prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      Builder<ResourceLocation, AnimationAssociation> builder = ResourceUtil.processJSONFiles(
         new Builder(),
         resourceManager,
         "animations.json",
         this::processJSONFile,
         (exception, filename) -> Changed.LOGGER.error("Failed to load animation associations from \"{}\" : {}", filename, exception)
      );
      return builder.build();
   }

   protected void apply(
      @NotNull ImmutableMultimap<ResourceLocation, AnimationAssociation> output, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler
   ) {
      associations = output;
   }

   public static <T extends AnimationParameters> void dispatchAnimation(
      LivingEntity livingEntity,
      AnimationEvent<T> event,
      @Nullable AnimationCategory category,
      @Nullable T parameters,
      List<LivingEntity> propEntities,
      List<ItemStack> propItems
   ) {
      List<AnimationAssociation> allowed = new ArrayList<>();
      List<AnimationAssociation> defaulted = new ArrayList<>();
      associations.get(ChangedRegistry.ANIMATION_EVENTS.getKey(event)).forEach(association -> {
         switch (parameters == null ? AnimationAssociation.Match.DEFAULT : parameters.matchesAssociation(association)) {
            case ALLOW:
               allowed.add(association);
               break;
            case DEFAULT:
               defaulted.add(association);
         }
      });
      Optional<AnimationAssociation> chosen = Util.getRandomSafe(allowed, livingEntity.getRandom()).or(() -> Util.getRandomSafe(defaulted, livingEntity.getRandom()));
      chosen.map(AnimationAssociation::getName)
         .map(AnimationDefinitions::getAnimation)
         .map(definition -> definition.createInstance(livingEntity, parameters))
         .ifPresent(instance -> {
            propEntities.forEach(instance::addEntity);
            propItems.forEach(instance::addItem);
            AnimationContainer.getForEntityOrCreate(livingEntity).addAnimation(category == null ? chosen.orElseThrow().getCategory() : category, instance);
         });
   }
}
