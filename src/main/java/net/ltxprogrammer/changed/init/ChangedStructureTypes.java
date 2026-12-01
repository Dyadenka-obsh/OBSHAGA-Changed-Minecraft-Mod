package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.features.structures.Beehive;
import net.ltxprogrammer.changed.world.features.structures.DecayedLab;
import net.ltxprogrammer.changed.world.features.structures.Facility;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedStructureTypes {
   public static final DeferredRegister<StructureType<?>> REGISTRY = DeferredRegister.create(Registries.STRUCTURE_TYPE, Changed.MODID);
   public static final DeferredHolder<StructureType<?>, StructureType<Beehive>> BEEHIVE = REGISTRY.register("beehive", () -> () -> Beehive.CODEC);
   public static final DeferredHolder<StructureType<?>, StructureType<DecayedLab>> DECAYED_LAB = REGISTRY.register("decayed_lab", () -> () -> DecayedLab.CODEC);
   public static final DeferredHolder<StructureType<?>, StructureType<Facility>> FACILITY = REGISTRY.register("facility", () -> () -> Facility.CODEC);
}
