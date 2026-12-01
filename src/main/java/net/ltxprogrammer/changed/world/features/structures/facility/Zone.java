package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class Zone {
   private final ResourceLocation name;
   private final boolean unique;
   private final int minimumLength;
   private final RegistryElementPredicate<Biome> surfaceBiomePredicate;

   public Zone(ResourceLocation name, boolean unique, int minimumLength, RegistryElementPredicate<Biome> surfaceBiomePredicate) {
      this.name = name;
      this.unique = unique;
      this.minimumLength = minimumLength;
      this.surfaceBiomePredicate = surfaceBiomePredicate;
   }

   public int getMinimumLength() {
      return this.minimumLength;
   }

   public static Function<ResourceLocation, Zone> anyBiome(boolean unique, int minimumLength) {
      return name -> new Zone(
         name,
         unique,
         minimumLength,
         RegistryElementPredicate.forAll(
            ServerLifecycleHooks.getCurrentServer() != null
               ? ServerLifecycleHooks.getCurrentServer().registryAccess().registryOrThrow(Registries.BIOME)
               : null
         )
      );
   }

   public static Function<ResourceLocation, Zone> taggedBiome(boolean unique, int minimumLength, TagKey<Biome> biomeTag) {
      return name -> new Zone(
         name,
         unique,
         minimumLength,
         RegistryElementPredicate.forTag(
            ServerLifecycleHooks.getCurrentServer() != null
               ? ServerLifecycleHooks.getCurrentServer().registryAccess().registryOrThrow(Registries.BIOME)
               : null,
            biomeTag
         )
      );
   }

   public static Zone random(RandomSource r) {
      List<Zone> values = ChangedRegistry.FACILITY_ZONES.get().stream().toList();
      AtomicInteger index = new AtomicInteger(r.nextInt(values.size()));
      return values.stream().filter(zone -> index.getAndDecrement() == 0).findAny().orElse(null);
   }

   public static Zone findNext(Zone previous) {
      List<Zone> list = ChangedRegistry.FACILITY_ZONES.get().stream().toList();
      int index = list.indexOf(previous);
      if (index == -1) {
         throw new IllegalArgumentException("Zone is not registered");
      } else {
         return index + 1 >= list.size() ? list.get(0) : list.get(index + 1);
      }
   }

   public Component getTranslatedName() {
      return Component.translatable("facility.zone." + this.name);
   }

   public boolean canConnectTo(Zone other) {
      return this == other;
   }

   public RegistryElementPredicate<Biome> getSurfaceBiomePredicate() {
      return this.surfaceBiomePredicate;
   }

   @Override
   public String toString() {
      return this.name.toString();
   }

   public boolean isUnique() {
      return this.unique;
   }
}
