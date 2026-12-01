package net.ltxprogrammer.changed.init;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.AbstractCanBlock;
import net.ltxprogrammer.changed.block.AbstractLabDoor;
import net.ltxprogrammer.changed.block.AbstractLargeLabDoor;
import net.ltxprogrammer.changed.block.AbstractLatexIceBlock;
import net.ltxprogrammer.changed.block.AbstractPuddle;
import net.ltxprogrammer.changed.block.AirConditionerBlock;
import net.ltxprogrammer.changed.block.AlertingPuddle;
import net.ltxprogrammer.changed.block.BarStool;
import net.ltxprogrammer.changed.block.BarTopBlock;
import net.ltxprogrammer.changed.block.Beaker;
import net.ltxprogrammer.changed.block.BedsideIVRack;
import net.ltxprogrammer.changed.block.BeehiveBed;
import net.ltxprogrammer.changed.block.BeehiveWall;
import net.ltxprogrammer.changed.block.BeifengCrystal;
import net.ltxprogrammer.changed.block.BeifengCrystalSmall;
import net.ltxprogrammer.changed.block.BookStack;
import net.ltxprogrammer.changed.block.BoxPile;
import net.ltxprogrammer.changed.block.CDStack;
import net.ltxprogrammer.changed.block.CannedSoup;
import net.ltxprogrammer.changed.block.CardboardBox;
import net.ltxprogrammer.changed.block.CardboardBoxSmall;
import net.ltxprogrammer.changed.block.CardboardBoxTall;
import net.ltxprogrammer.changed.block.ChangedBlock;
import net.ltxprogrammer.changed.block.ClipboardBlock;
import net.ltxprogrammer.changed.block.Computer;
import net.ltxprogrammer.changed.block.ConnectedFloorBlock;
import net.ltxprogrammer.changed.block.DarkDragonCrystal;
import net.ltxprogrammer.changed.block.DarkLatexBlock;
import net.ltxprogrammer.changed.block.DarkLatexFluidBlock;
import net.ltxprogrammer.changed.block.DarkTransfurCrystalLarge;
import net.ltxprogrammer.changed.block.DroppedOrange;
import net.ltxprogrammer.changed.block.DroppedSyringe;
import net.ltxprogrammer.changed.block.DuctBlock;
import net.ltxprogrammer.changed.block.ErlenmeyerFlask;
import net.ltxprogrammer.changed.block.ExoskeletonCharger;
import net.ltxprogrammer.changed.block.FloorSignBlock;
import net.ltxprogrammer.changed.block.FluidCanisterBlock;
import net.ltxprogrammer.changed.block.FreshAirBlock;
import net.ltxprogrammer.changed.block.GasFluidBlock;
import net.ltxprogrammer.changed.block.Generator;
import net.ltxprogrammer.changed.block.GluBlock;
import net.ltxprogrammer.changed.block.Infuser;
import net.ltxprogrammer.changed.block.IronCrate;
import net.ltxprogrammer.changed.block.KeypadBlock;
import net.ltxprogrammer.changed.block.LabBlock;
import net.ltxprogrammer.changed.block.LabLight;
import net.ltxprogrammer.changed.block.LabLightSmall;
import net.ltxprogrammer.changed.block.LabSlabBlock;
import net.ltxprogrammer.changed.block.LabStairBlock;
import net.ltxprogrammer.changed.block.LabTable;
import net.ltxprogrammer.changed.block.LaserEmitterBlock;
import net.ltxprogrammer.changed.block.LatexContainerBlock;
import net.ltxprogrammer.changed.block.LatexCrystal;
import net.ltxprogrammer.changed.block.LatexPupCrystal;
import net.ltxprogrammer.changed.block.LatexTrafficCone;
import net.ltxprogrammer.changed.block.LatexWallSplotch;
import net.ltxprogrammer.changed.block.MicrophoneBlock;
import net.ltxprogrammer.changed.block.Microscope;
import net.ltxprogrammer.changed.block.MugBlock;
import net.ltxprogrammer.changed.block.Note;
import net.ltxprogrammer.changed.block.OfficeChair;
import net.ltxprogrammer.changed.block.PenBox;
import net.ltxprogrammer.changed.block.PetriDishBlock;
import net.ltxprogrammer.changed.block.Pillow;
import net.ltxprogrammer.changed.block.PipeBlock;
import net.ltxprogrammer.changed.block.Purifier;
import net.ltxprogrammer.changed.block.RailingBlock;
import net.ltxprogrammer.changed.block.RetinalScanner;
import net.ltxprogrammer.changed.block.RoombaCharger;
import net.ltxprogrammer.changed.block.ShippingContainer;
import net.ltxprogrammer.changed.block.SmallWolfCrystal;
import net.ltxprogrammer.changed.block.SpeakerBlock;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.block.TapeRecorder;
import net.ltxprogrammer.changed.block.VentFanBlock;
import net.ltxprogrammer.changed.block.VentHatchBlock;
import net.ltxprogrammer.changed.block.WhiteLatexBlock;
import net.ltxprogrammer.changed.block.WhiteLatexFluidBlock;
import net.ltxprogrammer.changed.block.WhiteLatexPillar;
import net.ltxprogrammer.changed.block.WolfCrystal;
import net.ltxprogrammer.changed.block.WolfCrystalBlock;
import net.ltxprogrammer.changed.entity.beast.DarkLatexEntity;
import net.ltxprogrammer.changed.item.BlockEntityRenderedBlockItem;
import net.ltxprogrammer.changed.item.EmptyMug;
import net.ltxprogrammer.changed.item.FluidCanister;
import net.ltxprogrammer.changed.item.GasCanister;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedBlocks {
    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, Changed.MODID);

    public static final DeferredHolder<Block, BarTopBlock> BAR_TOP = register("bar_top", () -> new BarTopBlock(Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final DeferredHolder<Block, BedsideIVRack> BEDSIDE_IV_RACK = register("bedside_iv_rack", BedsideIVRack::new);
    public static final DeferredHolder<Block, BeehiveWall> BEEHIVE_WALL = register("beehive_wall", BeehiveWall::new);
    public static final DeferredHolder<Block, RailingBlock> BLACK_RAILING = register(
        "black_railing", () -> new RailingBlock(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(3.0F, 5.0F))
    );
    public static final DeferredHolder<Block, BookStack> BOOK_STACK = registerNoItem(
        "book_stack", () -> new BookStack(Properties.of().sound(SoundType.WOOD).strength(0.5F))
    );
    public static final DeferredHolder<Block, BoxPile> BOX_PILE = register("box_pile", BoxPile::new);
    public static final DeferredHolder<Block, AbstractCanBlock> CANNED_PEACHES = register("canned_peaches", AbstractCanBlock::new);
    public static final DeferredHolder<Block, CannedSoup> CANNED_SOUP = register("canned_soup", CannedSoup::new);
    public static final DeferredHolder<Block, DroppedOrange> DROPPED_ORANGE = registerNoItem("dropped_orange", DroppedOrange::new);
    public static final DeferredHolder<Block, FloorSignBlock> FLOOR_SIGN_ELECTRICAL = register(
        "floor_sign_electrical", () -> new FloorSignBlock(Properties.of().sound(SoundType.WOOD))
    );
    public static final DeferredHolder<Block, FloorSignBlock> FLOOR_SIGN_EXIT = register(
        "floor_sign_exit", () -> new FloorSignBlock(Properties.of().sound(SoundType.WOOD))
    );
    public static final DeferredHolder<Block, FloorSignBlock> FLOOR_SIGN_WET = register(
        "floor_sign_wet", () -> new FloorSignBlock(Properties.of().sound(SoundType.WOOD))
    );
    public static final DeferredHolder<Block, Generator> GENERATOR = register("generator", Generator::new);
    public static final DeferredHolder<Block, IronCrate> IRON_CRATE = register(
        "iron_crate", () -> new IronCrate(Properties.of().sound(SoundType.COPPER).requiresCorrectToolForDrops().strength(5.0F, 6.0F))
    );
    public static final DeferredHolder<Block, LabLight> LAB_LIGHT = register(
        "lab_light", () -> new LabLight(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(3.0F, 3.0F))
    );
    public static final DeferredHolder<Block, LabLightSmall> LAB_LIGHT_SMALL = register(
        "lab_light_small", () -> new LabLightSmall(Properties.ofFullCopy(LAB_LIGHT.get()))
    );
    public static final DeferredHolder<Block, LabTable> LAB_TABLE = register(
        "lab_table", () -> new LabTable(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(3.0F, 5.0F))
    );
    public static final DeferredHolder<Block, MugBlock> MUG = register(
        "mug", MugBlock::new, block -> new EmptyMug(block, new Item.Properties())
    );
    public static final DeferredHolder<Block, PipeBlock> PIPE = register("pipe", PipeBlock::new);
    public static final DeferredHolder<Block, PenBox> PEN_BOX = register("pen_box", PenBox::new);
    public static final DeferredHolder<Block, PetriDishBlock> PETRI_DISH = register(
        "petri_dish", () -> new PetriDishBlock(Properties.of().sound(SoundType.GLASS).instabreak().dynamicShape())
    );
    public static final DeferredHolder<Block, RetinalScanner> RETINAL_SCANNER = register(
        "retinal_scanner", () -> new RetinalScanner(Properties.of().sound(SoundType.METAL).strength(3.0F, 3.0F))
    );
    public static final DeferredHolder<Block, ShippingContainer> SHIPPING_CONTAINER_BLUE = register("shipping_container_blue", ShippingContainer::new);
    public static final DeferredHolder<Block, ShippingContainer> SHIPPING_CONTAINER_ORANGE = register("shipping_container_orange", ShippingContainer::new);
    public static final DeferredHolder<Block, SpeakerBlock> SPEAKER = register(
        "speaker", () -> new SpeakerBlock(Properties.ofFullCopy(RETINAL_SCANNER.get()))
    );
    public static final DeferredHolder<Block, MicrophoneBlock> MICROPHONE = register(
        "microphone", () -> new MicrophoneBlock(Properties.ofFullCopy(RETINAL_SCANNER.get()))
    );
    public static final DeferredHolder<Block, Microscope> MICROSCOPE = register(
        "microscope", () -> new Microscope(Properties.of().sound(SoundType.METAL).strength(1.0F, 4.0F))
    );
    public static final DeferredHolder<Block, TapeRecorder> TAPE_RECORDER = register(
        "tape_recorder", () -> new TapeRecorder(Properties.of().sound(SoundType.METAL).strength(1.0F, 4.0F))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_BLUE = register(
        "tiles_blue", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_BLUE_SMALL = register(
        "tiles_blue_small", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_CAUTION = register(
        "tiles_caution", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_CAUTION_SLAB = register(
        "tiles_caution_slab", () -> new LabSlabBlock(() -> TILES_CAUTION.get().defaultBlockState(), Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_CAUTION_STAIRS = register(
        "tiles_caution_stairs", () -> new LabStairBlock(() -> TILES_CAUTION.get().defaultBlockState(), Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, ConnectedFloorBlock> TILES_GREENHOUSE = register(
        "tiles_greenhouse", () -> new ConnectedFloorBlock(Properties.ofFullCopy(Blocks.OAK_PLANKS))
    );
    public static final DeferredHolder<Block, ChangedBlock> WALL_GREENHOUSE = register(
        "wall_greenhouse", () -> new ChangedBlock(Properties.ofFullCopy(Blocks.OAK_PLANKS))
    );
    public static final DeferredHolder<Block, ConnectedFloorBlock> TILES_GRAYBLUE = register(
        "tiles_grayblue", () -> new ConnectedFloorBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_GRAYBLUE_SLAB = register(
        "tiles_grayblue_slab", () -> new LabSlabBlock(() -> TILES_GRAYBLUE.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAYBLUE.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_GRAYBLUE_STAIRS = register(
        "tiles_grayblue_stairs", () -> new LabStairBlock(() -> TILES_GRAYBLUE.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAYBLUE.get()))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_GRAY = register(
        "tiles_gray", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_GRAY_SLAB = register(
        "tiles_gray_slab", () -> new LabSlabBlock(() -> TILES_GRAY.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_GRAY_STAIRS = register(
        "tiles_gray_stairs", () -> new LabStairBlock(() -> TILES_GRAY.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_GRAYBLUE_BOLTED = register(
        "tiles_grayblue_bolted", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, ConnectedFloorBlock> TILES_GRAYBLUE_BOLTED_CONNECTED = register(
        "tiles_grayblue_bolted_connected", () -> new ConnectedFloorBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_GRAYBLUE_BOLTED_SLAB = register(
        "tiles_grayblue_bolted_slab", () -> new LabSlabBlock(() -> TILES_GRAYBLUE_BOLTED.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAYBLUE_BOLTED.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_GRAYBLUE_BOLTED_STAIRS = register(
        "tiles_grayblue_bolted_stairs", () -> new LabStairBlock(() -> TILES_GRAYBLUE_BOLTED.get().defaultBlockState(), Properties.ofFullCopy(TILES_GRAYBLUE_BOLTED.get()))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_LIBRARY_BROWN = register(
        "tiles_library_brown", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_LIBRARY_BROWN_SLAB = register(
        "tiles_library_brown_slab", () -> new LabSlabBlock(() -> TILES_LIBRARY_BROWN.get().defaultBlockState(), Properties.ofFullCopy(TILES_LIBRARY_BROWN.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_LIBRARY_BROWN_STAIRS = register(
        "tiles_library_brown_stairs", () -> new LabStairBlock(() -> TILES_LIBRARY_BROWN.get().defaultBlockState(), Properties.ofFullCopy(TILES_LIBRARY_BROWN.get()))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_LIBRARY_TAN = register(
        "tiles_library_tan", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_LIBRARY_TAN_SLAB = register(
        "tiles_library_tan_slab", () -> new LabSlabBlock(() -> TILES_LIBRARY_TAN.get().defaultBlockState(), Properties.ofFullCopy(TILES_LIBRARY_TAN.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_LIBRARY_TAN_STAIRS = register(
        "tiles_library_tan_stairs", () -> new LabStairBlock(() -> TILES_LIBRARY_TAN.get().defaultBlockState(), Properties.ofFullCopy(TILES_LIBRARY_TAN.get()))
    );
    public static final DeferredHolder<Block, LabBlock> TILES_TEAL = register(
        "tiles_teal", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, ConnectedFloorBlock> TILES_WHITE = register(
        "tiles_white", () -> new ConnectedFloorBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> TILES_WHITE_SLAB = register(
        "tiles_white_slab", () -> new LabSlabBlock(() -> TILES_WHITE.get().defaultBlockState(), Properties.ofFullCopy(TILES_WHITE.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> TILES_WHITE_STAIRS = register(
        "tiles_white_stairs", () -> new LabStairBlock(() -> TILES_WHITE.get().defaultBlockState(), Properties.ofFullCopy(TILES_WHITE.get()))
    );
    public static final DeferredHolder<Block, ConnectedFloorBlock> ORANGE_LAB_CARPETING = register(
        "orange_lab_carpeting", () -> new ConnectedFloorBlock(Properties.ofFullCopy(Blocks.ORANGE_WOOL))
    );
    public static final DeferredHolder<Block, VentFanBlock> VENT_FAN = register("vent_fan", VentFanBlock::new);
    public static final DeferredHolder<Block, LabBlock> WALL_WHITE_CRACKED = register(
        "wall_white_cracked", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.2F, 5.2F))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_BLUE_STRIPED = register(
        "wall_blue_striped", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_BLUE_TILED = register(
        "wall_blue_tiled", () -> new LabBlock(Properties.of().sound(SoundType.STONE).strength(1.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_CAUTION = register(
        "wall_caution", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_LIBRARY_UPPER = register(
        "wall_library_upper", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_LIBRARY_LOWER = register(
        "wall_library_lower", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_LIGHTRED = register(
        "wall_lightred", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_LIGHTRED_CRACKED = register(
        "wall_lightred_cracked", () -> new LabBlock(Properties.ofFullCopy(WALL_WHITE_CRACKED.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> WALL_LIGHTRED_SLAB = register(
        "wall_lightred_slab", () -> new LabSlabBlock(() -> WALL_LIGHTRED.get().defaultBlockState(), Properties.ofFullCopy(WALL_LIGHTRED.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> WALL_LIGHTRED_STAIRS = register(
        "wall_lightred_stairs", () -> new LabStairBlock(() -> WALL_LIGHTRED.get().defaultBlockState(), Properties.ofFullCopy(WALL_LIGHTRED.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_LIGHTRED_STRIPED = register(
        "wall_lightred_striped", () -> new LabBlock(Properties.ofFullCopy(WALL_LIGHTRED.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GRAY = register(
        "wall_gray", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GRAY_CRACKED = register(
        "wall_gray_cracked", () -> new LabBlock(Properties.ofFullCopy(WALL_WHITE_CRACKED.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> WALL_GRAY_SLAB = register(
        "wall_gray_slab", () -> new LabSlabBlock(() -> WALL_GRAY.get().defaultBlockState(), Properties.ofFullCopy(WALL_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> WALL_GRAY_STAIRS = register(
        "wall_gray_stairs", () -> new LabStairBlock(() -> WALL_GRAY.get().defaultBlockState(), Properties.ofFullCopy(WALL_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GRAY_STRIPED = register(
        "wall_gray_striped", () -> new LabBlock(Properties.ofFullCopy(WALL_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GREEN = register(
        "wall_green", () -> new LabBlock(Properties.ofFullCopy(TILES_CAUTION.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GREEN_CRACKED = register(
        "wall_green_cracked", () -> new LabBlock(Properties.ofFullCopy(WALL_WHITE_CRACKED.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> WALL_GREEN_SLAB = register(
        "wall_green_slab", () -> new LabSlabBlock(() -> WALL_GREEN.get().defaultBlockState(), Properties.ofFullCopy(WALL_GREEN.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> WALL_GREEN_STAIRS = register(
        "wall_green_stairs", () -> new LabStairBlock(() -> WALL_GREEN.get().defaultBlockState(), Properties.ofFullCopy(WALL_GREEN.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_GREEN_STRIPED = register(
        "wall_green_striped", () -> new LabBlock(Properties.ofFullCopy(WALL_GREEN.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_VENT = register(
        "wall_vent", () -> new LabBlock(Properties.of().sound(SoundType.METAL).strength(2.5F, 6.5F))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_WHITE = register(
        "wall_white", () -> new LabBlock(Properties.ofFullCopy(WALL_GRAY.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_WHITE_GREEN_STRIPED = register(
        "wall_white_green_striped", () -> new LabBlock(Properties.ofFullCopy(WALL_WHITE.get()))
    );
    public static final DeferredHolder<Block, LabBlock> WALL_WHITE_GREEN_TILED = register(
        "wall_white_green_tiled", () -> new LabBlock(Properties.ofFullCopy(WALL_WHITE.get()))
    );
    public static final DeferredHolder<Block, LabSlabBlock> WALL_WHITE_SLAB = register(
        "wall_white_slab", () -> new LabSlabBlock(() -> WALL_WHITE.get().defaultBlockState(), Properties.ofFullCopy(WALL_WHITE.get()))
    );
    public static final DeferredHolder<Block, LabStairBlock> WALL_WHITE_STAIRS = register(
        "wall_white_stairs", () -> new LabStairBlock(() -> WALL_WHITE.get().defaultBlockState(), Properties.ofFullCopy(WALL_WHITE.get()))
    );
    public static final DeferredHolder<Block, LabTable> WHITE_LAB_TABLE = register(
        "white_lab_table", () -> new LabTable(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(3.0F, 5.0F))
    );
    public static final DeferredHolder<Block, AbstractLatexIceBlock> DARK_LATEX_ICE = register(
        "dark_latex_ice", () -> new AbstractLatexIceBlock(Properties.of().friction(0.98F).sound(SoundType.GLASS).strength(1.5F, 1.0F))
    );
    public static final TreeGrower ORANGE_TREE_GROWER = new TreeGrower(
        Changed.modResourceStr("orange_tree"), Optional.empty(), Optional.of(ChangedFeatures.ORANGE_TREE), Optional.empty()
    );
    public static final DeferredHolder<Block, SaplingBlock> ORANGE_TREE_SAPLING = register(
        "orange_tree_sapling",
        () -> new SaplingBlock(ORANGE_TREE_GROWER, Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.GRASS))
    );
    public static final DeferredHolder<Block, FlowerPotBlock> POTTED_ORANGE_TREE_SAPLING = registerPottedPlant(
        "potted_orange_tree_sapling", ORANGE_TREE_SAPLING
    );
    public static final DeferredHolder<Block, LeavesBlock> ORANGE_TREE_LEAVES = register(
        "orange_tree_leaves",
        () -> new LeavesBlock(
            Properties.of()
                .strength(0.2F)
                .randomTicks()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .isValidSpawn(ChangedBlocks::ocelotOrParrot)
                .isSuffocating(ChangedBlocks::never)
                .isViewBlocking(ChangedBlocks::never)
        )
    );

    public static final DeferredHolder<Block, DroppedSyringe> DROPPED_SYRINGE = registerNoItem("dropped_syringe", DroppedSyringe::new);
    public static final DeferredHolder<Block, ErlenmeyerFlask> ERLENMEYER_FLASK = register("erlenmeyer_flask", ErlenmeyerFlask::new);
    public static final DeferredHolder<Block, FluidCanisterBlock> EMPTY_CANISTER = register(
        "empty_canister",
        () -> new FluidCanisterBlock(null),
        canister -> new net.ltxprogrammer.changed.item.FluidCanister(canister, new net.minecraft.world.item.Item.Properties(), null)
    );

    public static final DeferredHolder<Block, GluBlock> GLU_BLOCK = registerNoItem("glu", GluBlock::new);

    public static final DeferredHolder<Block, DarkLatexFluidBlock> DARK_LATEX_FLUID = registerNoItem("dark_latex_fluid", DarkLatexFluidBlock::new);
    public static final DeferredHolder<Block, WhiteLatexFluidBlock> WHITE_LATEX_FLUID = registerNoItem("white_latex_fluid", WhiteLatexFluidBlock::new);
    public static final DeferredHolder<Block, GasFluidBlock> SKUNK_GAS = registerNoItem("skunk_gas", () -> new GasFluidBlock(ChangedFluids.SKUNK_GAS));
    public static final DeferredHolder<Block, GasFluidBlock> TIGER_GAS = registerNoItem("tiger_gas", () -> new GasFluidBlock(ChangedFluids.TIGER_GAS));
    public static final DeferredHolder<Block, GasFluidBlock> WOLF_GAS = registerNoItem("wolf_gas", () -> new GasFluidBlock(ChangedFluids.WOLF_GAS));

    public static final DeferredHolder<Block, FreshAirBlock> FRESH_AIR = registerNoItem(
        "fresh_air", () -> new FreshAirBlock(Properties.of().replaceable().noCollission().noLootTable().air())
    );
    public static final DeferredHolder<Block, AirConditionerBlock> AIR_CONDITIONER = register(
        "air_conditioner", () -> new AirConditionerBlock(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(3.0F, 3.0F))
    );
    public static final DeferredHolder<Block, BarStool> BAR_STOOL = register("bar_stool", BarStool::new);
    public static final DeferredHolder<Block, Beaker> BEAKER = register("beaker", Beaker::new);
    public static final DeferredHolder<Block, BeehiveBed> BEEHIVE_BED = register("beehive_bed", BeehiveBed::new);
    public static final DeferredHolder<Block, CDStack> CD_STACK = registerNoItem(
        "cd_stack", () -> new CDStack(Properties.of().sound(SoundType.CANDLE).strength(0.2F))
    );
    public static final DeferredHolder<Block, ClipboardBlock> CLIPBOARD = register("clipboard", ClipboardBlock::new);
    public static final DeferredHolder<Block, Note> NOTE = register("note", Note::new);
    public static final DeferredHolder<Block, Computer> COMPUTER = register(
        "computer", () -> new Computer(Properties.of().sound(SoundType.METAL).strength(3.0F, 3.0F).lightLevel(state -> 4))
    );
    public static final DeferredHolder<Block, CardboardBoxSmall> CARDBOARD_BOX_SMALL = register("cardboard_box_small", CardboardBoxSmall::new);
    public static final DeferredHolder<Block, CardboardBoxTall> CARDBOARD_BOX_TALL = register("cardboard_box", CardboardBoxTall::new);
    public static final DeferredHolder<Block, CardboardBox> CARDBOARD_BOX = register("cardboard_container", CardboardBox::new);
    public static final DeferredHolder<Block, AlertingPuddle> DARK_LATEX_PUDDLE = register(
        "dark_latex_puddle", () -> new AlertingPuddle(ChangedLatexTypes.DARK_LATEX)
    );
    public static final DeferredHolder<Block, DuctBlock> DUCT = register(
        "duct", () -> new DuctBlock(Properties.of().sound(SoundType.METAL).strength(3.0F, 3.0F))
    );
    public static final DeferredHolder<Block, ExoskeletonCharger> EXOSKELETON_CHARGER = register("exoskeleton_charger", ExoskeletonCharger::new);
    public static final DeferredHolder<Block, KeypadBlock> KEYPAD = register("keypad", KeypadBlock::new);
    public static final DeferredHolder<Block, LatexCrystal> LATEX_CRYSTAL = register(
        "latex_crystal",
        () -> new LatexCrystal(
            new ImmutableList.Builder<Supplier<EntityType<? extends DarkLatexEntity>>>().add(ChangedEntities.DARK_LATEX_WOLF_PUP::get).build(),
            ChangedItems.DARK_LATEX_CRYSTAL_FRAGMENT,
            Properties.of().sound(SoundType.AMETHYST_CLUSTER).noOcclusion().noCollission().dynamicShape().strength(1.7F, 0.2F)
        )
    );
    public static final DeferredHolder<Block, LatexPupCrystal> LATEX_PUP_CRYSTAL = register(
        "latex_pup_crystal",
        () -> new LatexPupCrystal(
            ChangedTransfurVariants.DARK_LATEX_WOLF_PUP,
            6,
            ChangedItems.DARK_LATEX_CRYSTAL_FRAGMENT,
            Properties.ofFullCopy(LATEX_CRYSTAL.get())
        )
    );
    public static final DeferredHolder<Block, LatexContainerBlock> LATEX_CONTAINER = register("latex_container", LatexContainerBlock::new);
    public static final DeferredHolder<Block, LatexTrafficCone> LATEX_TRAFFIC_CONE = register("latex_traffic_cone", LatexTrafficCone::new);
    public static final DeferredHolder<Block, BeifengCrystal> BEIFENG_CRYSTAL = register(
        "beifeng_crystal", () -> new BeifengCrystal(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, BeifengCrystalSmall> BEIFENG_CRYSTAL_SMALL = register(
        "beifeng_crystal_small", () -> new BeifengCrystalSmall(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, DarkDragonCrystal> DARK_DRAGON_CRYSTAL = register(
        "dark_dragon_crystal", () -> new DarkDragonCrystal(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, WolfCrystal> WOLF_CRYSTAL = register(
        "wolf_crystal", () -> new WolfCrystal(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, SmallWolfCrystal> WOLF_CRYSTAL_SMALL = register(
        "wolf_crystal_small", () -> new SmallWolfCrystal(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, DarkTransfurCrystalLarge> DARK_LATEX_CRYSTAL_LARGE = register(
        "dark_latex_crystal_large", () -> new DarkTransfurCrystalLarge(Properties.ofFullCopy(LATEX_CRYSTAL.get()).strength(1.7F, 0.2F))
    );
    public static final DeferredHolder<Block, AbstractPuddle> WHITE_LATEX_PUDDLE_FEMALE = register(
        "white_latex_puddle_female",
        () -> new AbstractPuddle(Properties.of().sound(SoundType.SLIME_BLOCK).strength(0.1F), ChangedTransfurVariants.WHITE_LATEX_WOLF_FEMALE)
    );
    public static final DeferredHolder<Block, AbstractPuddle> WHITE_LATEX_PUDDLE_MALE = register(
        "white_latex_puddle_male",
        () -> new AbstractPuddle(Properties.ofFullCopy(WHITE_LATEX_PUDDLE_FEMALE.get()), ChangedTransfurVariants.WHITE_LATEX_WOLF_MALE)
    );
    public static final DeferredHolder<Block, RoombaCharger> ROOMBA_CHARGER = register(
        "roomba_charger", () -> new RoombaCharger(Properties.of().sound(SoundType.METAL).strength(3.0F, 3.0F))
    );
    public static final DeferredHolder<Block, OfficeChair> OFFICE_CHAIR = register("office_chair", OfficeChair::new);
    public static final DeferredHolder<Block, VentHatchBlock> VENT_HATCH = register(
        "vent_hatch", () -> new VentHatchBlock(Properties.ofFullCopy(Blocks.OAK_TRAPDOOR).sound(SoundType.METAL).requiresCorrectToolForDrops())
    );
    public static final DeferredHolder<Block, WhiteLatexPillar> WHITE_LATEX_PILLAR = register(
        "white_latex_pillar", () -> new WhiteLatexPillar(Properties.of().sound(SoundType.SLIME_BLOCK).strength(1.0F, 4.0F).noOcclusion())
    );
    public static final DeferredHolder<Block, AbstractLabDoor> BLUE_LAB_DOOR = register(
        "blue_lab_door", () -> new AbstractLabDoor(ChangedSounds.LAB_DOOR_OPEN, ChangedSounds.LAB_DOOR_CLOSE, ChangedSounds.LAB_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLabDoor> MAINTENANCE_DOOR = register(
        "maintenance_door",
        () -> new AbstractLabDoor(ChangedSounds.MAINTENANCE_DOOR_OPEN, ChangedSounds.MAINTENANCE_DOOR_CLOSE, ChangedSounds.MAINTENANCE_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLabDoor> LAB_DOOR = register(
        "lab_door", () -> new AbstractLabDoor(ChangedSounds.LAB_DOOR_OPEN, ChangedSounds.LAB_DOOR_CLOSE, ChangedSounds.LAB_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLabDoor> LIBRARY_DOOR = register(
        "library_door", () -> new AbstractLabDoor(ChangedSounds.LIBRARY_DOOR_OPEN, ChangedSounds.LIBRARY_DOOR_CLOSE, ChangedSounds.LIBRARY_DOOR_LOCKED, true)
    );
    public static final DeferredHolder<Block, AbstractLargeLabDoor> LARGE_BLUE_LAB_DOOR = register(
        "large_blue_lab_door", () -> new AbstractLargeLabDoor(ChangedSounds.LAB_DOOR_OPEN, ChangedSounds.LAB_DOOR_CLOSE, ChangedSounds.LAB_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLargeLabDoor> LARGE_MAINTENANCE_DOOR = register(
        "large_maintenance_door",
        () -> new AbstractLargeLabDoor(ChangedSounds.MAINTENANCE_DOOR_OPEN, ChangedSounds.MAINTENANCE_DOOR_CLOSE, ChangedSounds.MAINTENANCE_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLargeLabDoor> LARGE_LAB_DOOR = register(
        "large_lab_door", () -> new AbstractLargeLabDoor(ChangedSounds.LAB_DOOR_OPEN, ChangedSounds.LAB_DOOR_CLOSE, ChangedSounds.LAB_DOOR_LOCKED, false)
    );
    public static final DeferredHolder<Block, AbstractLargeLabDoor> LARGE_LIBRARY_DOOR = register(
        "large_library_door",
        () -> new AbstractLargeLabDoor(ChangedSounds.LIBRARY_DOOR_OPEN, ChangedSounds.LIBRARY_DOOR_CLOSE, ChangedSounds.LIBRARY_DOOR_LOCKED, true)
    );
    public static final DeferredHolder<Block, FluidCanisterBlock> OXYGENATED_WATER_CANISTER = register(
        "oxygenated_water_canister", () -> new FluidCanisterBlock(null), canister -> new FluidCanister(canister, new Item.Properties(), () -> Fluids.WATER)
    );
    public static final DeferredHolder<Block, FluidCanisterBlock> SKUNK_GAS_CANISTER = register(
        "skunk_gas_canister", () -> new FluidCanisterBlock(ChangedFluids.SKUNK_GAS), canister -> new GasCanister(canister, ChangedFluids.SKUNK_GAS)
    );
    public static final DeferredHolder<Block, FluidCanisterBlock> TIGER_GAS_CANISTER = register(
        "tiger_gas_canister", () -> new FluidCanisterBlock(ChangedFluids.TIGER_GAS), canister -> new GasCanister(canister, ChangedFluids.TIGER_GAS)
    );
    public static final DeferredHolder<Block, FluidCanisterBlock> WOLF_GAS_CANISTER = register(
        "wolf_gas_canister", () -> new FluidCanisterBlock(ChangedFluids.WOLF_GAS), canister -> new GasCanister(canister, ChangedFluids.WOLF_GAS)
    );
    public static final DeferredHolder<Block, StasisChamber> STASIS_CHAMBER = register(
        "stasis_chamber", () -> new StasisChamber(ChangedSounds.STASIS_CHAMBER_DOOR_OPEN, ChangedSounds.STASIS_CHAMBER_DOOR_CLOSE)
    );
    public static final List<DeferredHolder<Block, ? extends Block>> LAB_DOORS = Util.make(new ArrayList<>(), list -> {
        list.add(BLUE_LAB_DOOR);
        list.add(MAINTENANCE_DOOR);
        list.add(LAB_DOOR);
        list.add(LIBRARY_DOOR);
        list.add(LARGE_BLUE_LAB_DOOR);
        list.add(LARGE_MAINTENANCE_DOOR);
        list.add(LARGE_LAB_DOOR);
        list.add(LARGE_LIBRARY_DOOR);
    });
    public static final DeferredHolder<Block, Infuser> INFUSER = register(
        "infuser", () -> new Infuser(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(4.5F, 3.0F))
    );
    public static final DeferredHolder<Block, Purifier> PURIFIER = register(
        "purifier", () -> new Purifier(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(4.5F, 3.0F))
    );
    public static final DeferredHolder<Block, DarkLatexBlock> DARK_LATEX_BLOCK = register(
        "dark_latex_block", () -> new DarkLatexBlock(Properties.of().sound(SoundType.SLIME_BLOCK).strength(1.0F, 4.0F))
    );
    public static final DeferredHolder<Block, LatexWallSplotch> DARK_LATEX_WALL_SPLOTCH = registerNoItem(
        "dark_latex_wall_splotch", () -> new LatexWallSplotch(ChangedLatexTypes.DARK_LATEX, List.of())
    );
    public static final DeferredHolder<Block, WolfCrystalBlock> WOLF_CRYSTAL_BLOCK = register(
        "wolf_crystal_block", () -> new WolfCrystalBlock(Properties.of().friction(0.98F).sound(SoundType.AMETHYST).strength(2.0F, 2.0F))
    );
    public static final DeferredHolder<Block, WhiteLatexBlock> WHITE_LATEX_BLOCK = register(
        "white_latex_block",
        () -> new WhiteLatexBlock(
            Properties.ofFullCopy(DARK_LATEX_BLOCK.get()).noOcclusion().isViewBlocking(ChangedBlocks::never).isSuffocating(ChangedBlocks::never)
        )
    );
    public static final DeferredHolder<Block, LatexWallSplotch> WHITE_LATEX_WALL_SPLOTCH = registerNoItem(
        "white_latex_wall_splotch", () -> new LatexWallSplotch(ChangedLatexTypes.WHITE_LATEX, List.of(ChangedTransfurVariants.LATEX_HUMAN))
    );
    public static final EnumMap<DyeColor, DeferredHolder<Block, Pillow>> PILLOWS = Util.make(new EnumMap<>(DyeColor.class), map -> {
        Arrays.stream(DyeColor.values()).forEach(color -> {
            map.put(
                color,
                register(
                    color.getName() + "_pillow",
                    () -> Pillow.forColor(color),
                    block -> new BlockEntityRenderedBlockItem(block, new Item.Properties())
                )
            );
        });
    });

    public static boolean always(BlockState blockState, BlockGetter level, BlockPos blockPos) {
        return true;
    }

    public static boolean never(BlockState blockState, BlockGetter level, BlockPos blockPos) {
        return false;
    }

    private static Boolean ocelotOrParrot(BlockState state, BlockGetter level, BlockPos pos, EntityType<?> entityType) {
        return entityType == EntityType.OCELOT || entityType == EntityType.PARROT;
    }

    private static DeferredHolder<Block, FlowerPotBlock> registerPottedPlant(String name, DeferredHolder<Block, ? extends Block> plant) {
        return registerNoItem(name, () -> {
            FlowerPotBlock filledPot = new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, plant, Properties.of().instabreak().noOcclusion());
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(plant.getId(), () -> filledPot);
            return filledPot;
        });
    }

    public static final DeferredHolder<Block, LaserEmitterBlock> LASER_EMITTER = register("laser_emitter", LaserEmitterBlock::new);

    private static <T extends Block> DeferredHolder<Block, T> registerNoItem(String name, Supplier<T> block) {
        return REGISTRY.register(name, block);
    }

    private static <T extends Block> DeferredHolder<Block, T> register(String name, Supplier<T> blockConstructor) {
        return register(name, blockConstructor, block -> new BlockItem(block, new Item.Properties()));
    }

    private static <T extends Block, I extends Item> DeferredHolder<Block, T> register(
        String name, Supplier<T> blockConstructor, @Nullable Function<T, I> item
    ) {
        DeferredHolder<Block, T> block = REGISTRY.register(name, blockConstructor);
        if (item != null) {
            ChangedItems.REGISTRY.register(name, () -> item.apply(block.get()));
        }

        return block;
    }

    public static ResourceLocation textureOf(DeferredHolder<Block, ? extends Block> block) {
        return Changed.modResource("block/" + block.getId().getPath());
    }
}
