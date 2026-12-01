package net.ltxprogrammer.changed.init;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.EntityColorProvider;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.beast.AbstractAquaticEntity;
import net.ltxprogrammer.changed.entity.beast.AbstractCaveEntity;
import net.ltxprogrammer.changed.entity.beast.Beifeng;
import net.ltxprogrammer.changed.entity.beast.BuffLatexSharkFemale;
import net.ltxprogrammer.changed.entity.beast.BuffLatexSharkMale;
import net.ltxprogrammer.changed.entity.beast.CrystalWolf;
import net.ltxprogrammer.changed.entity.beast.CrystalWolfHorned;
import net.ltxprogrammer.changed.entity.beast.CustomLatexEntity;
import net.ltxprogrammer.changed.entity.beast.DarkDragon;
import net.ltxprogrammer.changed.entity.beast.DarkLatexDoubleYufeng;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfFemale;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfMale;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfPartial;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfPup;
import net.ltxprogrammer.changed.entity.beast.DarkLatexYufeng;
import net.ltxprogrammer.changed.entity.beast.FeralShark;
import net.ltxprogrammer.changed.entity.beast.GasSkunk;
import net.ltxprogrammer.changed.entity.beast.GasTiger;
import net.ltxprogrammer.changed.entity.beast.GasWolfFemale;
import net.ltxprogrammer.changed.entity.beast.GasWolfMale;
import net.ltxprogrammer.changed.entity.beast.GasWolfPup;
import net.ltxprogrammer.changed.entity.beast.GreenLizard;
import net.ltxprogrammer.changed.entity.beast.HeadlessKnight;
import net.ltxprogrammer.changed.entity.beast.LatexAlien;
import net.ltxprogrammer.changed.entity.beast.LatexBee;
import net.ltxprogrammer.changed.entity.beast.LatexBenignOrca;
import net.ltxprogrammer.changed.entity.beast.LatexBenignWolf;
import net.ltxprogrammer.changed.entity.beast.LatexBlueDragon;
import net.ltxprogrammer.changed.entity.beast.LatexBlueWolf;
import net.ltxprogrammer.changed.entity.beast.LatexCrocodile;
import net.ltxprogrammer.changed.entity.beast.LatexCrow;
import net.ltxprogrammer.changed.entity.beast.LatexDeer;
import net.ltxprogrammer.changed.entity.beast.LatexEel;
import net.ltxprogrammer.changed.entity.beast.LatexFennecFox;
import net.ltxprogrammer.changed.entity.beast.LatexGnollTaur;
import net.ltxprogrammer.changed.entity.beast.LatexGoldenDragon;
import net.ltxprogrammer.changed.entity.beast.LatexHuman;
import net.ltxprogrammer.changed.entity.beast.LatexHypnoCat;
import net.ltxprogrammer.changed.entity.beast.LatexKeonWolf;
import net.ltxprogrammer.changed.entity.beast.LatexKobold;
import net.ltxprogrammer.changed.entity.beast.LatexLeaf;
import net.ltxprogrammer.changed.entity.beast.LatexMantaRayFemale;
import net.ltxprogrammer.changed.entity.beast.LatexMantaRayMale;
import net.ltxprogrammer.changed.entity.beast.LatexMedusaCat;
import net.ltxprogrammer.changed.entity.beast.LatexMermaidShark;
import net.ltxprogrammer.changed.entity.beast.LatexMimicPlant;
import net.ltxprogrammer.changed.entity.beast.LatexMingCat;
import net.ltxprogrammer.changed.entity.beast.LatexMoth;
import net.ltxprogrammer.changed.entity.beast.LatexMutantBloodcellWolf;
import net.ltxprogrammer.changed.entity.beast.LatexOrca;
import net.ltxprogrammer.changed.entity.beast.LatexOtter;
import net.ltxprogrammer.changed.entity.beast.LatexPinkDeer;
import net.ltxprogrammer.changed.entity.beast.LatexPinkWyvern;
import net.ltxprogrammer.changed.entity.beast.LatexPinkYuinDragon;
import net.ltxprogrammer.changed.entity.beast.LatexPurpleFox;
import net.ltxprogrammer.changed.entity.beast.LatexRabbitFemale;
import net.ltxprogrammer.changed.entity.beast.LatexRabbitMale;
import net.ltxprogrammer.changed.entity.beast.LatexRaccoon;
import net.ltxprogrammer.changed.entity.beast.LatexRedDragon;
import net.ltxprogrammer.changed.entity.beast.LatexRedPanda;
import net.ltxprogrammer.changed.entity.beast.LatexShark;
import net.ltxprogrammer.changed.entity.beast.LatexSiameseCat;
import net.ltxprogrammer.changed.entity.beast.LatexSiren;
import net.ltxprogrammer.changed.entity.beast.LatexSnake;
import net.ltxprogrammer.changed.entity.beast.LatexSnowLeopardFemale;
import net.ltxprogrammer.changed.entity.beast.LatexSnowLeopardMale;
import net.ltxprogrammer.changed.entity.beast.LatexSquidDogFemale;
import net.ltxprogrammer.changed.entity.beast.LatexSquidDogMale;
import net.ltxprogrammer.changed.entity.beast.LatexSquirrel;
import net.ltxprogrammer.changed.entity.beast.LatexStiger;
import net.ltxprogrammer.changed.entity.beast.LatexTigerShark;
import net.ltxprogrammer.changed.entity.beast.LatexTrafficConeDragon;
import net.ltxprogrammer.changed.entity.beast.LatexTranslucentLizard;
import net.ltxprogrammer.changed.entity.beast.LatexWatermelonCat;
import net.ltxprogrammer.changed.entity.beast.LatexWhiteTiger;
import net.ltxprogrammer.changed.entity.beast.LatexYuin;
import net.ltxprogrammer.changed.entity.beast.MilkPudding;
import net.ltxprogrammer.changed.entity.beast.PhageLatexWolfFemale;
import net.ltxprogrammer.changed.entity.beast.PhageLatexWolfMale;
import net.ltxprogrammer.changed.entity.beast.PooltoyWolf;
import net.ltxprogrammer.changed.entity.beast.PureWhiteLatexCerberus;
import net.ltxprogrammer.changed.entity.beast.PureWhiteLatexWolf;
import net.ltxprogrammer.changed.entity.beast.PureWhiteLatexWolfPup;
import net.ltxprogrammer.changed.entity.beast.SniperDog;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexCentaur;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexKnight;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexKnightFusion;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexWolfFemale;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexWolfMale;
import net.ltxprogrammer.changed.entity.beast.WhiteWolfFemale;
import net.ltxprogrammer.changed.entity.beast.WhiteWolfMale;
import net.ltxprogrammer.changed.entity.beast.boss.BehemothHandLeft;
import net.ltxprogrammer.changed.entity.beast.boss.BehemothHandRight;
import net.ltxprogrammer.changed.entity.beast.boss.BehemothHead;
import net.ltxprogrammer.changed.entity.decoration.BipedArmorStand;
import net.ltxprogrammer.changed.entity.decoration.CentaurArmorStand;
import net.ltxprogrammer.changed.entity.decoration.EmittedLaser;
import net.ltxprogrammer.changed.entity.decoration.LeglessArmorStand;
import net.ltxprogrammer.changed.entity.decoration.WallSign;
import net.ltxprogrammer.changed.entity.projectile.GasParticle;
import net.ltxprogrammer.changed.entity.projectile.LatexInkball;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.ltxprogrammer.changed.entity.robot.Roomba;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;



import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.neoforged.neoforge.registries.DeferredHolder;

public class ChangedEntities {
   private static final Map<ResourceLocation, Pair<Integer, Integer>> ENTITY_COLOR_MAP = new HashMap<>();
   private static final List<Pair<Supplier<EntityType<? extends ChangedEntity>>, Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder>>> ATTR_FUNC_REGISTRY = new ArrayList<>();
   private static final List<ChangedEntities.VoidConsumer> INIT_FUNC_REGISTRY = new ArrayList<>();
   private static final List<Consumer<RegisterSpawnPlacementsEvent>> SPAWN_PLACEMENT_REGISTRY = new ArrayList<>();
   private static final Map<Level, Map<EntityType<?>, Entity>> CACHED_ENTITIES = new HashMap<>();
   public static final Map<Supplier<? extends EntityType<?>>, Predicate<Level>> DIMENSION_RESTRICTIONS = new HashMap<>();
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "changed");
   public static final Map<DeferredHolder<EntityType<?>, ? extends EntityType<?>>, DeferredHolder<Item, DeferredSpawnEggItem>> SPAWN_EGGS = new HashMap<>();
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteLatexWolfFemale>> WHITE_LATEX_WOLF_FEMALE = registerSpawning(
      "white_latex_wolf_female",
      16777215,
      16749183,
      Builder.of(WhiteLatexWolfFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteLatexWolfMale>> WHITE_LATEX_WOLF_MALE = registerSpawning(
      "white_latex_wolf_male",
      16777215,
      16749183,
      Builder.of(WhiteLatexWolfMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteWolfMale>> WHITE_WOLF_MALE = registerSpawning(
      "white_wolf_male",
      16777215,
      16443876,
      Builder.of(WhiteWolfMale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteWolfFemale>> WHITE_WOLF_FEMALE = registerSpawning(
      "white_wolf_female",
      16777215,
      16443876,
      Builder.of(WhiteWolfFemale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteLatexKnight>> WHITE_LATEX_KNIGHT = registerSpawning(
      "white_latex_knight",
      16777215,
      1973790,
      Builder.of(WhiteLatexKnight::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteLatexCentaur>> WHITE_LATEX_CENTAUR = registerSpawning(
      "white_latex_centaur",
      16777215,
      1973790,
      Builder.of(WhiteLatexCentaur::new, MobCategory.MONSTER).clientTrackingRange(10).sized(1.25F, 2.0F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexGnollTaur>> LATEX_GNOLL_TAUR = registerSpawning(
      "latex_gnoll_taur",
      16760693,
      12607565,
      Builder.of(LatexGnollTaur::new, MobCategory.MONSTER).clientTrackingRange(10).sized(1.25F, 2.0F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HeadlessKnight>> HEADLESS_KNIGHT = registerSpawning(
      "headless_knight",
      16777215,
      1973790,
      Builder.of(HeadlessKnight::new, MobCategory.MONSTER).clientTrackingRange(10).sized(1.1F, 1.1F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WhiteLatexKnightFusion>> WHITE_LATEX_KNIGHT_FUSION = registerSpawning(
      "white_latex_knight_fusion",
      16777215,
      29439,
      Builder.of(WhiteLatexKnightFusion::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CrystalWolf>> CRYSTAL_WOLF = registerSpawning(
      "crystal_wolf",
      3750201,
      13566014,
      Builder.of(CrystalWolf::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CrystalWolfHorned>> CRYSTAL_WOLF_HORNED = registerSpawning(
      "crystal_wolf_horned",
      3750201,
      16712014,
      Builder.of(CrystalWolfHorned::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexDeer>> LATEX_DEER = registerSpawning(
      "latex_deer",
      14204057,
      16508348,
      Builder.of(LatexDeer::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexBee>> LATEX_BEE = registerSpawning(
      "latex_bee",
      16760693,
      16752216,
      Builder.of(LatexBee::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexPinkDeer>> LATEX_PINK_DEER = registerSpawning(
      "latex_pink_deer",
      15904700,
      13263722,
      Builder.of(LatexPinkDeer::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexKeonWolf>> LATEX_KEON_WOLF = registerSpawning(
      "latex_keon_wolf",
      9804965,
      2565927,
      Builder.of(LatexKeonWolf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasSkunk>> GAS_SKUNK = registerSpawning(
      "gas_skunk",
      3360594,
      16645629,
      Builder.of(GasSkunk::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasTiger>> GAS_TIGER = registerSpawning(
      "gas_tiger",
      16777215,
      2171169,
      Builder.of(GasTiger::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasWolfFemale>> GAS_WOLF_FEMALE = registerSpawning(
      "gas_wolf_female",
      6113091,
      16777215,
      Builder.of(GasWolfFemale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasWolfMale>> GAS_WOLF_MALE = registerSpawning(
      "gas_wolf_male",
      6113091,
      16777215,
      Builder.of(GasWolfMale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasWolfPup>> GAS_WOLF_PUP = registerSpawning(
      "gas_wolf_pup",
      6638921,
      16777215,
      Builder.of(GasWolfPup::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.6F, 0.85F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PooltoyWolf>> POOLTOY_WOLF = registerSpawning(
      "pooltoy_wolf",
      5293055,
      5745132,
      Builder.of(PooltoyWolf::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.90999997F, 2.5089998F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkDragon>> DARK_DRAGON = registerSpawning(
      "dark_dragon",
      3750201,
      9474192,
      Builder.of(DarkDragon::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexWolfMale>> DARK_LATEX_WOLF_MALE = registerSpawning(
      "dark_latex_wolf_male",
      3750201,
      3158064,
      Builder.of(DarkLatexWolfMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexWolfFemale>> DARK_LATEX_WOLF_FEMALE = registerSpawning(
      "dark_latex_wolf_female",
      3750201,
      3158064,
      Builder.of(DarkLatexWolfFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexWolfPup>> DARK_LATEX_WOLF_PUP = registerSpawning(
      "dark_latex_wolf_pup",
      4539717,
      3158064,
      Builder.of(DarkLatexWolfPup::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.6F, 0.85F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexYufeng>> DARK_LATEX_YUFENG = registerSpawning(
      "dark_latex_yufeng",
      3750201,
      0,
      Builder.of(DarkLatexYufeng::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexDoubleYufeng>> DARK_LATEX_DOUBLE_YUFENG = registerSpawning(
      "dark_latex_double_yufeng",
      3750201,
      0,
      Builder.of(DarkLatexDoubleYufeng::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhageLatexWolfMale>> PHAGE_LATEX_WOLF_MALE = registerSpawning(
      "phage_latex_wolf_male",
      3750201,
      3447295,
      Builder.of(PhageLatexWolfMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhageLatexWolfFemale>> PHAGE_LATEX_WOLF_FEMALE = registerSpawning(
      "phage_latex_wolf_female",
      3750201,
      3447295,
      Builder.of(PhageLatexWolfFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Beifeng>> BEIFENG = registerSpawning(
      "beifeng",
      5334429,
      16771154,
      Builder.of(Beifeng::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      AbstractCaveEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexBenignOrca>> BENIGN_LATEX_ORCA = registerSpawning(
      "latex_benign_orca",
      2631720,
      14671839,
      Builder.of(LatexBenignOrca::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexBenignWolf>> BENIGN_LATEX_WOLF = registerSpawning(
      "latex_benign_wolf",
      2631720,
      2697513,
      Builder.of(LatexBenignWolf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexBlueDragon>> BLUE_LATEX_DRAGON = registerSpawning(
      "latex_blue_dragon",
      13500159,
      6058667,
      Builder.of(LatexBlueDragon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexBlueWolf>> BLUE_LATEX_WOLF = registerSpawning(
      "latex_blue_wolf",
      9098983,
      7574976,
      Builder.of(LatexBlueWolf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexCrocodile>> LATEX_CROCODILE = registerSpawning(
      "latex_crocodile",
      2190672,
      4436056,
      Builder.of(LatexCrocodile::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.8F, 2.3F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexCrow>> LATEX_CROW = registerSpawning(
      "latex_crow",
      921102,
      16777215,
      Builder.of(LatexCrow::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexEel>> LATEX_EEL = registerSpawning(
      "latex_eel",
      16767823,
      -1,
      Builder.of(LatexEel::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexFennecFox>> LATEX_FENNEC_FOX = registerSpawning(
      "latex_fennec_fox",
      16769429,
      8669259,
      Builder.of(LatexFennecFox::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GreenLizard>> GREEN_LIZARD = registerSpawning(
      "green_lizard",
      11789626,
      16508348,
      Builder.of(GreenLizard::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexGoldenDragon>> LATEX_GOLDEN_DRAGON = registerSpawning(
      "latex_golden_dragon",
      16767823,
      16364618,
      Builder.of(LatexGoldenDragon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexHypnoCat>> LATEX_HYPNO_CAT = registerSpawning(
      "latex_hypno_cat",
      5396845,
      14155590,
      Builder.of(LatexHypnoCat::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexKobold>> LATEX_KOBOLD = registerSpawning(
      "latex_kobold",
      7903943,
      6121617,
      Builder.of(LatexKobold::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      AbstractCaveEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexLeaf>> LATEX_LEAF = registerSpawning(
      "latex_leaf",
      12579480,
      7783044,
      Builder.of(LatexLeaf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSquirrel>> LATEX_SQUIRREL = registerSpawning(
      "latex_squirrel",
      16771237,
      11308900,
      Builder.of(LatexSquirrel::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMantaRayFemale>> LATEX_MANTA_RAY_FEMALE = registerSpawning(
      "latex_manta_ray_female",
      7304854,
      13818337,
      Builder.of(LatexMantaRayFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.58625F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMantaRayMale>> LATEX_MANTA_RAY_MALE = registerSpawning(
      "latex_manta_ray_male",
      7304854,
      13818337,
      Builder.of(LatexMantaRayMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMedusaCat>> LATEX_MEDUSA_CAT = registerSpawning(
      "latex_medusa_cat",
      16767823,
      15964343,
      Builder.of(LatexMedusaCat::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMingCat>> LATEX_MING_CAT = registerSpawning(
      "latex_ming_cat",
      13805695,
      7686207,
      Builder.of(LatexMingCat::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMermaidShark>> LATEX_MERMAID_SHARK = registerSpawning(
      "latex_mermaid_shark",
      9868950,
      16777215,
      Builder.of(LatexMermaidShark::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.58625F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMoth>> LATEX_MOTH = registerSpawning(
      "latex_moth",
      16508348,
      14204057,
      Builder.of(LatexMoth::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMutantBloodcellWolf>> LATEX_MUTANT_BLOODCELL_WOLF = registerSpawning(
      "latex_mutant_bloodcell_wolf",
      14145495,
      9079434,
      Builder.of(LatexMutantBloodcellWolf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSiren>> LATEX_SIREN = registerSpawning(
      "latex_siren",
      9868950,
      16777215,
      Builder.of(LatexSiren::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.58625F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSnake>> LATEX_SNAKE = registerSpawning(
      "latex_snake",
      16777215,
      8289918,
      Builder.of(LatexSnake::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.64F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexMimicPlant>> LATEX_MIMIC_PLANT = registerSpawning(
      "latex_mimic_plant",
      4484445,
      7511146,
      Builder.of(LatexMimicPlant::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexPinkWyvern>> LATEX_PINK_WYVERN = registerSpawning(
      "latex_pink_wyvern",
      15903418,
      13722221,
      Builder.of(LatexPinkWyvern::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexPinkYuinDragon>> LATEX_PINK_YUIN_DRAGON = registerSpawning(
      "latex_pink_yuin_dragon",
      16777215,
      15903418,
      Builder.of(LatexPinkYuinDragon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexPurpleFox>> LATEX_PURPLE_FOX = registerSpawning(
      "latex_purple_fox",
      13548520,
      15852529,
      Builder.of(LatexPurpleFox::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexRabbitFemale>> LATEX_RABBIT_FEMALE = registerSpawning(
      "latex_rabbit_female",
      16707813,
      16762052,
      Builder.of(LatexRabbitFemale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexRabbitMale>> LATEX_RABBIT_MALE = registerSpawning(
      "latex_rabbit_male",
      16707813,
      16762052,
      Builder.of(LatexRabbitMale::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexRaccoon>> LATEX_RACCOON = registerSpawning(
      "latex_raccoon",
      9737364,
      5460819,
      Builder.of(LatexRaccoon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexRedDragon>> LATEX_RED_DRAGON = registerSpawning(
      "latex_red_dragon",
      10833752,
      16579146,
      Builder.of(LatexRedDragon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexRedPanda>> LATEX_RED_PANDA = registerSpawning(
      "latex_red_panda",
      12402752,
      6700371,
      Builder.of(LatexRedPanda::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexShark>> LATEX_SHARK = registerSpawning(
      "latex_shark",
      9868950,
      16777215,
      Builder.of(LatexShark::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BuffLatexSharkMale>> LATEX_SHARK_MALE = registerSpawning(
      "latex_shark_male",
      9868950,
      16777215,
      Builder.of(BuffLatexSharkMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.8F, 2.2F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BuffLatexSharkFemale>> LATEX_SHARK_FEMALE = registerSpawning(
      "latex_shark_female",
      9868950,
      16777215,
      Builder.of(BuffLatexSharkFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.8F, 2.25F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SniperDog>> SNIPER_DOG = registerSpawning(
      "sniper_dog",
      15699780,
      8996403,
      Builder.of(SniperDog::new, MobCategory.CREATURE).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexAlien>> LATEX_ALIEN = registerSpawning(
      "latex_alien",
      1672105,
      2992825,
      Builder.of(LatexAlien::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSiameseCat>> LATEX_SIAMESE_CAT = registerSpawning(
      "latex_siamese_cat",
      16640736,
      6311521,
      Builder.of(LatexSiameseCat::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSnowLeopardMale>> LATEX_SNOW_LEOPARD_MALE = registerSpawning(
      "latex_snow_leopard_male",
      10263708,
      2565927,
      Builder.of(LatexSnowLeopardMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSnowLeopardFemale>> LATEX_SNOW_LEOPARD_FEMALE = registerSpawning(
      "latex_snow_leopard_female",
      10263708,
      2565927,
      Builder.of(LatexSnowLeopardFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSquidDogFemale>> LATEX_SQUID_DOG_FEMALE = registerSpawning(
      "latex_squid_dog_female",
      16777215,
      0,
      Builder.of(LatexSquidDogFemale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.8F, 2.1F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexSquidDogMale>> LATEX_SQUID_DOG_MALE = registerSpawning(
      "latex_squid_dog_male",
      16777215,
      0,
      Builder.of(LatexSquidDogMale::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.8F, 2.1F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexStiger>> LATEX_STIGER = registerSpawning(
      "latex_stiger",
      8077905,
      14733273,
      Builder.of(LatexStiger::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      AbstractCaveEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexTigerShark>> LATEX_TIGER_SHARK = registerSpawning(
      "latex_tiger_shark",
      9868950,
      0,
      Builder.of(LatexTigerShark::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexTrafficConeDragon>> LATEX_TRAFFIC_CONE_DRAGON = registerSpawning(
      "latex_traffic_cone_dragon",
      16765441,
      0,
      Builder.of(LatexTrafficConeDragon::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      AbstractCaveEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexTranslucentLizard>> LATEX_TRANSLUCENT_LIZARD = registerSpawning(
      "latex_translucent_lizard",
      16758859,
      16748620,
      Builder.of(LatexTranslucentLizard::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      AbstractCaveEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexOrca>> LATEX_ORCA = registerSpawning(
      "latex_orca",
      3750201,
      16777215,
      Builder.of(LatexOrca::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexOtter>> LATEX_OTTER = registerSpawning(
      "latex_otter",
      6113091,
      11965820,
      Builder.of(LatexOtter::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexWatermelonCat>> LATEX_WATERMELON_CAT = registerSpawning(
      "latex_watermelon_cat",
      5526612,
      13107034,
      Builder.of(LatexWatermelonCat::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexWhiteTiger>> LATEX_WHITE_TIGER = registerSpawning(
      "latex_white_tiger",
      16777215,
      11316396,
      Builder.of(LatexWhiteTiger::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexYuin>> LATEX_YUIN = registerSpawning(
      "latex_yuin",
      16777215,
      7619276,
      Builder.of(LatexYuin::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MilkPudding>> MILK_PUDDING = registerSpawning(
      "milk_pudding",
      16777215,
      15790320,
      Builder.of(MilkPudding::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.6F, 0.5F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FeralShark>> FERAL_LATEX_SHARK = registerSpawning(
      "latex_shark_feral",
      9868950,
      16777215,
      Builder.of(FeralShark::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.9F, 0.6F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.IN_WATER,
      AbstractAquaticEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PureWhiteLatexCerberus>> PURE_WHITE_LATEX_CERBERUS = registerSpawning(
      "pure_white_latex_cerberus",
      16777215,
      16448250,
      Builder.of(PureWhiteLatexCerberus::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.84000003F, 2.316F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PureWhiteLatexWolf>> PURE_WHITE_LATEX_WOLF = registerSpawning(
      "pure_white_latex_wolf",
      16777215,
      16448250,
      Builder.of(PureWhiteLatexWolf::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PureWhiteLatexWolfPup>> PURE_WHITE_LATEX_WOLF_PUP = registerSpawning(
      "pure_white_latex_wolf_pup",
      16777215,
      16448250,
      Builder.of(PureWhiteLatexWolfPup::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.6F, 0.85F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CustomLatexEntity>> CUSTOM_LATEX = registerSpawning(
      "custom_latex",
      16777215,
      16448250,
      Builder.of(CustomLatexEntity::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F),
      ChangedEntities::overworldOnly,
      SpawnPlacementTypes.ON_GROUND,
      ChangedEntity::checkEntitySpawnRules
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT_ENTITY = REGISTRY.register(
      "seat_entity", () -> Builder.of(SeatEntity::new, MobCategory.MISC).sized(0.01F, 0.01F).build("seat_entity")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DarkLatexWolfPartial>> DARK_LATEX_WOLF_PARTIAL = registerNoEgg(
      "dark_latex_wolf_partial", 3750201, 3158064, Builder.of(DarkLatexWolfPartial::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.7F, 1.93F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexHuman>> LATEX_HUMAN = registerNoEgg(
      "latex_human", 9145227, 13027014, Builder.of(LatexHuman::new, MobCategory.MONSTER).clientTrackingRange(10).sized(0.6F, 1.8F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BehemothHead>> BEHEMOTH_HEAD = registerNoEgg(
      "behemoth_head", Builder.of(BehemothHead::new, MobCategory.MONSTER).clientTrackingRange(10).sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BehemothHandLeft>> BEHEMOTH_HAND_LEFT = registerNoEgg(
      "behemoth_hand_left", Builder.of(BehemothHandLeft::new, MobCategory.MONSTER).clientTrackingRange(10).sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BehemothHandRight>> BEHEMOTH_HAND_RIGHT = registerNoEgg(
      "behemoth_hand_right", Builder.of(BehemothHandRight::new, MobCategory.MONSTER).clientTrackingRange(10).sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Roomba>> ROOMBA = REGISTRY.register(
      "roomba", () -> Builder.of(Roomba::new, MobCategory.MISC).clientTrackingRange(10).sized(0.6F, 0.125F).build("roomba")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Exoskeleton>> EXOSKELETON = REGISTRY.register(
      "exoskeleton", () -> Builder.of(Exoskeleton::new, MobCategory.MISC).clientTrackingRange(10).sized(0.7F, 1.93F).build("exoskeleton")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LatexInkball>> LATEX_INKBALL = REGISTRY.register(
      "latex_inkball", () -> Builder.<LatexInkball>of(LatexInkball::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("latex_inkball")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GasParticle>> GAS_PARTICLE = REGISTRY.register(
      "gas_particle", () -> Builder.<GasParticle>of(GasParticle::new, MobCategory.MISC).sized(0.75F, 0.75F).clientTrackingRange(4).updateInterval(10).build("gas_particle")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WallSign>> WALL_SIGN = REGISTRY.register(
      "wall_sign", () -> Builder.<WallSign>of(WallSign::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build("wall_sign")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmittedLaser>> EMITTED_LASER = REGISTRY.register(
      "emitted_laser",
      () -> Builder.<EmittedLaser>of(EmittedLaser::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build("emitted_laser")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BipedArmorStand>> BIPED_ARMOR_STAND = REGISTRY.register(
      "biped_armor_stand", () -> Builder.<BipedArmorStand>of(BipedArmorStand::new, MobCategory.MISC).sized(0.7F, 1.93F).clientTrackingRange(10).build("biped_armor_stand")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CentaurArmorStand>> CENTAUR_ARMOR_STAND = REGISTRY.register(
      "centaur_armor_stand",
      () -> Builder.<CentaurArmorStand>of(CentaurArmorStand::new, MobCategory.MISC).sized(1.25F, 2.0F).clientTrackingRange(10).build("centaur_armor_stand")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LeglessArmorStand>> LEGLESS_ARMOR_STAND = REGISTRY.register(
      "legless_armor_stand",
      () -> Builder.<LeglessArmorStand>of(LeglessArmorStand::new, MobCategory.MISC).sized(0.7F, 1.93F).clientTrackingRange(10).build("legless_armor_stand")
   );

   public static Pair<Integer, Integer> getEntityColor(ResourceLocation location) {
      return ENTITY_COLOR_MAP.computeIfAbsent(
         location,
         loc -> {
            try {
               return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), loc.getPath() + "_spawn_egg")) instanceof DeferredSpawnEggItem item
                  ? new Pair(item.getColor(0), item.getColor(1))
                  : new Pair(15790320, 15790320);
            } catch (Exception var3) {
               return new Pair(15790320, 15790320);
            }
         }
      );
   }

   public static Pair<Color3, Color3> getEntityColor(LivingEntity entity) {
      entity = EntityUtil.maybeGetOverlaying(entity);
      return entity instanceof EntityColorProvider colorProvider
         ? Pair.of(colorProvider.getFrontColor(), colorProvider.getBackColor())
         : getEntityColor(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())).mapFirst(Color3::fromInt).mapSecond(Color3::fromInt);
   }

   public static void registerEntityColor(ResourceLocation location, int background, int highlight) {
      ENTITY_COLOR_MAP.put(location, Pair.of(background, highlight));
   }

   public static int getEntityColorBack(ResourceLocation location) {
      return (Integer)getEntityColor(location).getFirst();
   }

   public static int getEntityColorFront(ResourceLocation location) {
      return (Integer)getEntityColor(location).getSecond();
   }

   public static <T extends Entity> T getCachedEntity(Level level, EntityType<T> type) {
      return (T)CACHED_ENTITIES.computeIfAbsent(level, ignored -> new HashMap<>()).computeIfAbsent(type, entityType -> {
         Entity entity = entityType.create(level);
         entity.setId(TransfurVariant.getNextEntId());
         entity.setSilent(true);
         return entity;
      });
   }

   public static void clearAllCachedEntities() {
      CACHED_ENTITIES.clear();
   }

   public static boolean overworldOnly(Level level) {
      return level.dimension().equals(Level.OVERWORLD);
   }

   public static boolean anyDimension(DimensionType dimensionType) {
      return true;
   }

   private static <T extends ChangedEntity> DeferredHolder<EntityType<?>, EntityType<T>> registerNoEgg(String name, int eggBack, int eggHighlight, Builder<T> builder) {
      String regName = Changed.modResource(name).toString();
      registerEntityColor(Changed.modResource(name), eggBack, eggHighlight);
      DeferredHolder<EntityType<?>, EntityType<T>> entityType = REGISTRY.register(name, () -> builder.build(regName));
      ATTR_FUNC_REGISTRY.add(new Pair<>(() -> entityType.get(), ChangedEntity::createLatexAttributes));
      return entityType;
   }

   private static <T extends ChangedEntity> DeferredHolder<EntityType<?>, EntityType<T>> registerNoEgg(String name, Builder<T> builder) {
      String regName = Changed.modResource(name).toString();
      DeferredHolder<EntityType<?>, EntityType<T>> entityType = REGISTRY.register(name, () -> builder.build(regName));
      ATTR_FUNC_REGISTRY.add(new Pair<>(() -> entityType.get(), ChangedEntity::createLatexAttributes));
      return entityType;
   }

   private static <T extends ChangedEntity> DeferredHolder<EntityType<?>, EntityType<T>> registerSpawning(
      String name, int eggBack, int eggHighlight, Builder<T> builder, Predicate<Level> dimension, SpawnPlacementType spawnType, SpawnPredicate<T> spawnPredicate
   ) {
      return registerSpawning(name, eggBack, eggHighlight, builder, dimension, spawnType, spawnPredicate, ChangedEntity::createLatexAttributes);
   }

   private static <T extends ChangedEntity> DeferredHolder<EntityType<?>, EntityType<T>> registerSpawning(
      String name,
      int eggBack,
      int eggHighlight,
      Builder<T> builder,
      Predicate<Level> dimension,
      SpawnPlacementType spawnType,
      SpawnPredicate<T> spawnPredicate,
      Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> attributes
   ) {
      registerEntityColor(Changed.modResource(name), eggBack, eggHighlight);
      String regName = Changed.modResource(name).toString();
      DeferredHolder<EntityType<?>, EntityType<T>> entityType = REGISTRY.register(name, () -> builder.build(regName));
      SPAWN_PLACEMENT_REGISTRY.add(
         event -> event.register(
            entityType.get(),
            spawnType,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            spawnPredicate,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
         )
      );
      ATTR_FUNC_REGISTRY.add(new Pair<>(() -> entityType.get(), attributes));
      DeferredHolder<Item, DeferredSpawnEggItem> spawnEggItem = ChangedItems.REGISTRY
         .register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(entityType, eggBack, eggHighlight, new Properties()));
      SPAWN_EGGS.put(entityType, spawnEggItem);
      DIMENSION_RESTRICTIONS.put(entityType, dimension);
      return entityType;
   }

   
   public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
      SPAWN_PLACEMENT_REGISTRY.forEach(consumer -> consumer.accept(event));
   }

   public static void init(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> INIT_FUNC_REGISTRY.forEach(ChangedEntities.VoidConsumer::accept));
   }

   
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      ATTR_FUNC_REGISTRY.forEach(
         pair -> event.put(
               (EntityType)((Supplier)pair.getFirst()).get(),
               ((net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder)((Supplier)pair.getSecond()).get()).build()
            )
      );
      event.put((EntityType)ROOMBA.get(), Roomba.createAttributes().build());
      event.put((EntityType)EXOSKELETON.get(), Exoskeleton.createAttributes().build());
      event.put((EntityType)BIPED_ARMOR_STAND.get(), LivingEntity.createLivingAttributes().build());
      event.put((EntityType)CENTAUR_ARMOR_STAND.get(), LivingEntity.createLivingAttributes().build());
      event.put((EntityType)LEGLESS_ARMOR_STAND.get(), LivingEntity.createLivingAttributes().build());
   }

   public interface VoidConsumer {
      void accept();
   }
}
