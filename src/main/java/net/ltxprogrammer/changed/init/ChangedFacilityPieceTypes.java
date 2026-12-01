package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.features.structures.facility.types.CorridorType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.EntranceType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.RoomType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.SealType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.SplitType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.StaircaseEndType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.StaircaseSectionType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.StaircaseStartType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.TransitionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedFacilityPieceTypes {
   public static final DeferredRegister<PieceType<?>> REGISTRY = ChangedRegistry.FACILITY_PIECE_TYPES.createDeferred(Changed.MODID);
   public static final DeferredHolder<PieceType<?>, EntranceType> ENTRANCE = REGISTRY.register("entrance", EntranceType::new);
   public static final DeferredHolder<PieceType<?>, StaircaseStartType> STAIRCASE_START = REGISTRY.register("staircase_start", StaircaseStartType::new);
   public static final DeferredHolder<PieceType<?>, StaircaseSectionType> STAIRCASE_SECTION = REGISTRY.register("staircase_section", StaircaseSectionType::new);
   public static final DeferredHolder<PieceType<?>, StaircaseEndType> STAIRCASE_END = REGISTRY.register("staircase_end", StaircaseEndType::new);
   public static final DeferredHolder<PieceType<?>, CorridorType> CORRIDOR = REGISTRY.register("corridor", CorridorType::new);
   public static final DeferredHolder<PieceType<?>, SplitType> SPLIT = REGISTRY.register("split", SplitType::new);
   public static final DeferredHolder<PieceType<?>, TransitionType> TRANSITION = REGISTRY.register("transition", TransitionType::new);
   public static final DeferredHolder<PieceType<?>, SealType> SEAL = REGISTRY.register("seal", SealType::new);
   public static final DeferredHolder<PieceType<?>, RoomType> ROOM = REGISTRY.register("room", RoomType::new);
}
