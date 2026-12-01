package net.ltxprogrammer.changed.init;

import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedFacilityZones {
    public static final DeferredRegister<Zone> REGISTRY = ChangedRegistry.FACILITY_ZONES.createDeferred(Changed.MODID);
    public static final DeferredHolder<Zone, Zone> GENERAL_ZONE = registerZone("general", Zone.anyBiome(false, 1));
    public static final DeferredHolder<Zone, Zone> SERVER_ZONE = registerZone("server", Zone.anyBiome(true, 3));
    public static final DeferredHolder<Zone, Zone> OFFICE_ZONE = registerZone("office", Zone.anyBiome(true, 4));
    public static final DeferredHolder<Zone, Zone> DARK_LATEX_ZONE = registerZone("dark_latex", Zone.anyBiome(true, 2));
    public static final DeferredHolder<Zone, Zone> LIBRARY_ZONE = registerZone("library", Zone.anyBiome(true, 3));
    public static final DeferredHolder<Zone, Zone> VENT_ZONE = registerZone("vent", Zone.anyBiome(true, 2));
    public static final DeferredHolder<Zone, Zone> GREENHOUSE_ZONE = registerZone("greenhouse", Zone.anyBiome(true, 3));
    public static final DeferredHolder<Zone, Zone> MAINTENANCE_ZONE = registerZone("maintenance", Zone.anyBiome(true, 4));
    public static final DeferredHolder<Zone, Zone> WHITE_LATEX_ZONE = registerZone("white_latex", Zone.anyBiome(true, 2));
    public static final DeferredHolder<Zone, Zone> ENTRANCE_ZONE = registerZone("entrance", Zone.anyBiome(true, 4));

    private static DeferredHolder<Zone, Zone> registerZone(String name, Function<ResourceLocation, Zone> ctor) {
        ResourceLocation id = Changed.modResource(name);
        return REGISTRY.register(name, () -> ctor.apply(id));
    }
}
