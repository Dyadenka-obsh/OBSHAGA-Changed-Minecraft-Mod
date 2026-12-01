package net.ltxprogrammer.changed.client;

import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import net.ltxprogrammer.changed.entity.ComplexRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterComplexRenderersEvent extends Event implements IModBusEvent {
   private final Map<EntityType<? extends ComplexRenderer>, Builder<String, EntityRendererProvider<? extends ComplexRenderer>>> builder = new HashMap<>();

   public <T extends Entity & ComplexRenderer> void registerDefaultEntityRenderer(EntityType<T> entityType, EntityRendererProvider<T> provider) {
      this.registerEntityRenderer(entityType, "default", provider);
   }

   public <T extends Entity & ComplexRenderer> void registerEntityRenderer(EntityType<T> entityType, String modelName, EntityRendererProvider<T> provider) {
      this.builder.computeIfAbsent(entityType, type -> new Builder()).put(modelName, provider);
   }

   public <T extends Entity & ComplexRenderer> void registerEntityRenderer(EntityType<T> entityType, Map<String, EntityRendererProvider<T>> providers) {
      Builder<String, EntityRendererProvider<? extends ComplexRenderer>> mapBuilder = this.builder.computeIfAbsent(entityType, type -> new Builder());
      providers.forEach(mapBuilder::put);
   }

   public Map<EntityType<? extends ComplexRenderer>, Map<String, EntityRenderer<? extends ComplexRenderer>>> build(Context context) {
      Builder<EntityType<? extends ComplexRenderer>, Map<String, EntityRenderer<? extends ComplexRenderer>>> finalized = new Builder();
      this.builder
         .forEach(
            (type, builder) -> {
               Builder<String, EntityRenderer<? extends ComplexRenderer>> renderers = new Builder();
               builder.buildOrThrow()
                  .entrySet()
                  .stream()
                  .map(entry -> Pair.of((String)entry.getKey(), ((EntityRendererProvider)entry.getValue()).create(context)))
                  .forEach(entry -> renderers.put((String)entry.getFirst(), (EntityRenderer)entry.getSecond()));
               finalized.put(type, renderers.buildOrThrow());
            }
         );
      return finalized.buildOrThrow();
   }
}
