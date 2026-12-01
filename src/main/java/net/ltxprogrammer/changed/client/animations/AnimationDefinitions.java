package net.ltxprogrammer.changed.client.animations;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.NotNull;

public class AnimationDefinitions extends SimplePreparableReloadListener<AnimationDefinitions.GatherAnimationsEvent> {
   public static AnimationDefinitions INSTANCE = new AnimationDefinitions();
   private static ImmutableMap<ResourceLocation, AnimationDefinition> definitions;

   public static AnimationDefinition getAnimation(ResourceLocation id) {
      return (AnimationDefinition)definitions.get(id);
   }

   private AnimationDefinition processJSONFile(JsonObject root) {
      return AnimationDefinition.CODEC.parse(JsonOps.INSTANCE, root).getOrThrow();
   }

   @NotNull
   protected AnimationDefinitions.GatherAnimationsEvent prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      LimbExtensions.gatherExtensions();
      Builder<ResourceLocation> jsonDefined = new Builder();
      HashMap<ResourceLocation, AnimationDefinition> builder = ResourceUtil.processJSONResources(
         new HashMap<>(), resourceManager, "animation_definitions", (map, filename, id, json) -> {
            map.put(id, this.processJSONFile(json));
            jsonDefined.add(id);
         }, (exception, filename) -> Changed.LOGGER.error("Failed to load animation definition from \"{}\" : {}", filename, exception)
      );
      return new AnimationDefinitions.GatherAnimationsEvent(jsonDefined.build(), builder);
   }

   protected void apply(@NotNull AnimationDefinitions.GatherAnimationsEvent event, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
      ModLoader.postEvent(event);
      definitions = event.build();
   }

   public static class GatherAnimationsEvent extends Event implements IModBusEvent {
      private final ImmutableSet<ResourceLocation> jsonDefined;
      private final HashMap<ResourceLocation, AnimationDefinition> builder;

      public GatherAnimationsEvent(ImmutableSet<ResourceLocation> jsonDefined, HashMap<ResourceLocation, AnimationDefinition> builder) {
         this.jsonDefined = jsonDefined;
         this.builder = builder;
      }

      public void addAnimationDefinition(ResourceLocation id, AnimationDefinition definition) {
         this.addAnimationDefinition(id, definition, AnimationDefinitions.GatherAnimationsEvent.OverridePolicy.YIELD_TO_JSON);
      }

      public void addAnimationDefinition(ResourceLocation id, AnimationDefinition definition, AnimationDefinitions.GatherAnimationsEvent.OverridePolicy policy) {
         if (policy == AnimationDefinitions.GatherAnimationsEvent.OverridePolicy.YIELD_TO_JSON && this.jsonDefined.contains(id)) {
            Changed.LOGGER.debug("Animation {} from gather event was ignored by prioritizing existing JSON definition", id);
         } else {
            this.builder.put(id, definition);
         }
      }

      private ImmutableMap<ResourceLocation, AnimationDefinition> build() {
         return ImmutableMap.copyOf(this.builder);
      }

      public static enum OverridePolicy {
         YIELD_TO_JSON,
         OVERRIDE_JSON;
      }
   }
}
