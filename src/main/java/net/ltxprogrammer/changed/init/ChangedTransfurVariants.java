package net.ltxprogrammer.changed.init;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.VisionType;
import net.ltxprogrammer.changed.entity.ai.EntityAssimilationBehavior;
import net.ltxprogrammer.changed.entity.ai.TransfurDecider;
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
import net.ltxprogrammer.changed.entity.variant.GenderedPair;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ChangedTransfurVariants {
   public static final DeferredRegister<TransfurVariant<?>> REGISTRY = ChangedRegistry.TRANSFUR_VARIANT.createDeferred("changed");
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<FeralShark>> FERAL_LATEX_SHARK = register(
      "form_latex_shark_feral",
      TransfurVariant.Builder.<FeralShark>of(ChangedEntities.FERAL_LATEX_SHARK).holdItemsInMouth().breatheMode(TransfurVariant.BreatheMode.WATER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GasSkunk>> GAS_SKUNK = register(
      "form_gas_skunk", TransfurVariant.Builder.<GasSkunk>of(ChangedEntities.GAS_SKUNK).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GasTiger>> GAS_TIGER = register(
      "form_gas_tiger",
      TransfurVariant.Builder.<GasTiger>of(ChangedEntities.GAS_TIGER)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GasWolfFemale>> GAS_WOLF_FEMALE = register(
      "form_gas_wolf/female",
      TransfurVariant.Builder.<GasWolfFemale>of(ChangedEntities.GAS_WOLF_FEMALE)
         .scares(AbstractSkeleton.class)
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GasWolfMale>> GAS_WOLF_MALE = register(
      "form_gas_wolf/male",
      TransfurVariant.Builder.<GasWolfMale>of(ChangedEntities.GAS_WOLF_MALE).scares(AbstractSkeleton.class).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GasWolfPup>> GAS_WOLF_PUP = register(
      "form_gas_wolf_pup",
      TransfurVariant.Builder.<GasWolfPup>of(ChangedEntities.GAS_WOLF_PUP)
         .scares(AbstractSkeleton.class)
         .weakMining()
         .holdItemsInMouth()
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PooltoyWolf>> POOLTOY_WOLF = register(
      "form_pooltoy_wolf",
      TransfurVariant.Builder.<PooltoyWolf>of(ChangedEntities.POOLTOY_WOLF)
         .scares(AbstractSkeleton.class)
         .breatheMode(TransfurVariant.BreatheMode.NONE)
         .weakMining()
         .transfurMode(TransfurMode.NONE)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<Beifeng>> BEIFENG = register(
      "form_beifeng", TransfurVariant.Builder.<Beifeng>of(ChangedEntities.BEIFENG).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteLatexWolfFemale>> WHITE_LATEX_WOLF_FEMALE = register(
      "form_white_latex_wolf/female",
      TransfurVariant.Builder.<WhiteLatexWolfFemale>of(ChangedEntities.WHITE_LATEX_WOLF_FEMALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.SWITCH_GENDER)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteLatexWolfMale>> WHITE_LATEX_WOLF_MALE = register(
      "form_white_latex_wolf/male",
      TransfurVariant.Builder.<WhiteLatexWolfMale>of(ChangedEntities.WHITE_LATEX_WOLF_MALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.SWITCH_GENDER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkDragon>> DARK_DRAGON = register(
      "form_dark_dragon", TransfurVariant.Builder.<DarkDragon>of(ChangedEntities.DARK_DRAGON).glide().sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexWolfFemale>> DARK_LATEX_WOLF_FEMALE = register(
      "form_dark_latex_wolf/female",
      TransfurVariant.Builder.<DarkLatexWolfFemale>of(ChangedEntities.DARK_LATEX_WOLF_FEMALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexWolfMale>> DARK_LATEX_WOLF_MALE = register(
      "form_dark_latex_wolf/male",
      TransfurVariant.Builder.<DarkLatexWolfMale>of(ChangedEntities.DARK_LATEX_WOLF_MALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PhageLatexWolfFemale>> PHAGE_LATEX_WOLF_FEMALE = register(
      "form_phage_latex_wolf/female",
      TransfurVariant.Builder.<PhageLatexWolfFemale>of(ChangedEntities.PHAGE_LATEX_WOLF_FEMALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PhageLatexWolfMale>> PHAGE_LATEX_WOLF_MALE = register(
      "form_phage_latex_wolf/male",
      TransfurVariant.Builder.<PhageLatexWolfMale>of(ChangedEntities.PHAGE_LATEX_WOLF_MALE)
         .scares(AbstractSkeleton.class)
         .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexWolfPup>> DARK_LATEX_WOLF_PUP = register(
      "form_dark_latex_wolf_pup",
      TransfurVariant.Builder.<DarkLatexWolfPup>of(ChangedEntities.DARK_LATEX_WOLF_PUP)
         .scares(AbstractSkeleton.class)
         .weakMining()
         .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
         .transfurMode(TransfurMode.NONE)
         .holdItemsInMouth()
         .addAbility(ChangedAbilities.PUDDLE)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexWolfPartial>> DARK_LATEX_WOLF_PARTIAL = register(
      "form_dark_latex_wolf_partial",
      TransfurVariant.Builder.<DarkLatexWolfPartial>of(ChangedEntities.DARK_LATEX_WOLF_PARTIAL).scares(AbstractSkeleton.class).transfurMode(TransfurMode.NONE)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexYufeng>> DARK_LATEX_YUFENG = register(
      "form_dark_latex_yufeng",
      TransfurVariant.Builder.<DarkLatexYufeng>of(ChangedEntities.DARK_LATEX_YUFENG).glide().addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<DarkLatexDoubleYufeng>> DARK_LATEX_DOUBLE_YUFENG = register(
      "form_dark_latex_double_yufeng",
      TransfurVariant.Builder.<DarkLatexDoubleYufeng>of(ChangedEntities.DARK_LATEX_DOUBLE_YUFENG).glide().addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexAlien>> LATEX_ALIEN = register(
      "form_latex_alien",
      TransfurVariant.Builder.<LatexAlien>of(ChangedEntities.LATEX_ALIEN).nightVision().addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexBee>> LATEX_BEE = register(
      "form_latex_bee",
      TransfurVariant.Builder.<LatexBee>of(ChangedEntities.LATEX_BEE).extraJumps(4).extraHands().addAbility(ChangedAbilities.CREATE_HONEYCOMB).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexBenignOrca>> LATEX_BENIGN_ORCA = register(
      "form_latex_benign_orca",
      TransfurVariant.Builder.<LatexBenignOrca>of(ChangedEntities.BENIGN_LATEX_ORCA).gills().noVision().absorbing().disableItems().weakMining()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexBenignWolf>> LATEX_BENIGN_WOLF = register(
      "form_latex_benign_wolf",
      TransfurVariant.Builder.<LatexBenignWolf>of(ChangedEntities.BENIGN_LATEX_WOLF)
         .scares(AbstractSkeleton.class)
         .noVision()
         .absorbing()
         .disableItems()
         .weakMining()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexBlueDragon>> LATEX_BLUE_DRAGON = register(
      "form_latex_blue_dragon", TransfurVariant.Builder.of(ChangedEntities.BLUE_LATEX_DRAGON)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexBlueWolf>> LATEX_BLUE_WOLF = register(
      "form_latex_blue_wolf", TransfurVariant.Builder.<LatexBlueWolf>of(ChangedEntities.BLUE_LATEX_WOLF).scares(AbstractSkeleton.class).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexCrocodile>> LATEX_CROCODILE = register(
      "form_latex_crocodile", TransfurVariant.Builder.of(ChangedEntities.LATEX_CROCODILE)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexCrow>> LATEX_CROW = register(
      "form_latex_crow", TransfurVariant.Builder.<LatexCrow>of(ChangedEntities.LATEX_CROW).extraJumps(4).glide()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<CrystalWolf>> CRYSTAL_WOLF = register(
      "form_crystal_wolf",
      TransfurVariant.Builder.<CrystalWolf>of(ChangedEntities.CRYSTAL_WOLF).scares(AbstractSkeleton.class).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<CrystalWolfHorned>> CRYSTAL_WOLF_HORNED = register(
      "form_crystal_wolf_horned",
      TransfurVariant.Builder.<CrystalWolfHorned>of(ChangedEntities.CRYSTAL_WOLF_HORNED)
         .scares(AbstractSkeleton.class)
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexDeer>> LATEX_DEER = register(
      "form_latex_deer", TransfurVariant.Builder.of(ChangedEntities.LATEX_DEER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<GreenLizard>> GREEN_LIZARD = register(
      "form_green_lizard", TransfurVariant.Builder.<GreenLizard>of(ChangedEntities.GREEN_LIZARD).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexHuman>> LATEX_HUMAN = register(
      "form_latex_human", TransfurVariant.Builder.of(ChangedEntities.LATEX_HUMAN)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexEel>> LATEX_EEL = register(
      "form_latex_eel", TransfurVariant.Builder.<LatexEel>of(ChangedEntities.LATEX_EEL).gills().absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexFennecFox>> LATEX_FENNEC_FOX = register(
      "form_latex_fennec_fox", TransfurVariant.Builder.of(ChangedEntities.LATEX_FENNEC_FOX)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexGoldenDragon>> LATEX_GOLDEN_DRAGON = register(
      "form_latex_golden_dragon", TransfurVariant.Builder.<LatexGoldenDragon>of(ChangedEntities.LATEX_GOLDEN_DRAGON).glide()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexHypnoCat>> LATEX_HYPNO_CAT = register(
      "form_latex_hypno_cat",
      TransfurVariant.Builder.<LatexHypnoCat>of(ChangedEntities.LATEX_HYPNO_CAT)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .addAbility(ChangedAbilities.HYPNOSIS)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexKeonWolf>> LATEX_KEON_WOLF = register(
      "form_latex_keon_wolf", TransfurVariant.Builder.<LatexKeonWolf>of(ChangedEntities.LATEX_KEON_WOLF).scares(AbstractSkeleton.class)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexKobold>> LATEX_KOBOLD = register(
      "form_latex_kobold", TransfurVariant.Builder.<LatexKobold>of(ChangedEntities.LATEX_KOBOLD).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexLeaf>> LATEX_LEAF = register(
      "form_latex_leaf", TransfurVariant.Builder.<LatexLeaf>of(ChangedEntities.LATEX_LEAF).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMedusaCat>> LATEX_MEDUSA_CAT = register(
      "form_latex_medusa_cat",
      TransfurVariant.Builder.<LatexMedusaCat>of(ChangedEntities.LATEX_MEDUSA_CAT)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMimicPlant>> LATEX_MIMIC_PLANT = register(
      "form_latex_mimic_plant", TransfurVariant.Builder.<LatexMimicPlant>of(ChangedEntities.LATEX_MIMIC_PLANT).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMingCat>> LATEX_MING_CAT = register(
      "form_latex_ming_cat",
      TransfurVariant.Builder.<LatexMingCat>of(ChangedEntities.LATEX_MING_CAT)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMoth>> LATEX_MOTH = register(
      "form_latex_moth", TransfurVariant.Builder.<LatexMoth>of(ChangedEntities.LATEX_MOTH).extraJumps(6)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMutantBloodcellWolf>> LATEX_MUTANT_BLOODCELL_WOLF = register(
      "form_latex_mutant_bloodcell_wolf",
      TransfurVariant.Builder.<LatexMutantBloodcellWolf>of(ChangedEntities.LATEX_MUTANT_BLOODCELL_WOLF)
         .scares(AbstractSkeleton.class)
         .visionType(VisionType.REDUCED)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexOrca>> LATEX_ORCA = register(
      "form_latex_orca", TransfurVariant.Builder.<LatexOrca>of(ChangedEntities.LATEX_ORCA).gills()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexOtter>> LATEX_OTTER = register(
      "form_latex_otter", TransfurVariant.Builder.of(ChangedEntities.LATEX_OTTER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexPinkDeer>> LATEX_PINK_DEER = register(
      "form_latex_pink_deer", TransfurVariant.Builder.of(ChangedEntities.LATEX_PINK_DEER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexPinkWyvern>> LATEX_PINK_WYVERN = register(
      "form_latex_pink_wyvern", TransfurVariant.Builder.of(ChangedEntities.LATEX_PINK_WYVERN)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexPinkYuinDragon>> LATEX_PINK_YUIN_DRAGON = register(
      "form_latex_pink_yuin_dragon", TransfurVariant.Builder.<LatexPinkYuinDragon>of(ChangedEntities.LATEX_PINK_YUIN_DRAGON).glide()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexPurpleFox>> LATEX_PURPLE_FOX = register(
      "form_latex_purple_fox", TransfurVariant.Builder.of(ChangedEntities.LATEX_PURPLE_FOX)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexRabbitFemale>> LATEX_RABBIT_FEMALE = register(
      "form_latex_rabbit/female", TransfurVariant.Builder.<LatexRabbitFemale>of(ChangedEntities.LATEX_RABBIT_FEMALE).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexRabbitMale>> LATEX_RABBIT_MALE = register(
      "form_latex_rabbit/male", TransfurVariant.Builder.of(ChangedEntities.LATEX_RABBIT_MALE)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexRaccoon>> LATEX_RACCOON = register(
      "form_latex_raccoon", TransfurVariant.Builder.<LatexRaccoon>of(ChangedEntities.LATEX_RACCOON).visionType(VisionType.REDUCED)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexRedDragon>> LATEX_RED_DRAGON = register(
      "form_latex_red_dragon", TransfurVariant.Builder.<LatexRedDragon>of(ChangedEntities.LATEX_RED_DRAGON).glide()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexRedPanda>> LATEX_RED_PANDA = register(
      "form_latex_red_panda", TransfurVariant.Builder.of(ChangedEntities.LATEX_RED_PANDA)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexShark>> LATEX_SHARK = register(
      "form_latex_shark", TransfurVariant.Builder.<LatexShark>of(ChangedEntities.LATEX_SHARK).gills().absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSnake>> LATEX_SNAKE = register(
      "form_latex_snake", TransfurVariant.Builder.<LatexSnake>of(ChangedEntities.LATEX_SNAKE).absorbing().noLegs().addAbility(ChangedAbilities.SLITHER)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<SniperDog>> SNIPER_DOG = register(
      "form_sniper_dog",
      TransfurVariant.Builder.<SniperDog>of(ChangedEntities.SNIPER_DOG).scares(AbstractSkeleton.class).sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSiameseCat>> LATEX_SIAMESE_CAT = register(
      "form_latex_siamese_cat",
      TransfurVariant.Builder.<LatexSiameseCat>of(ChangedEntities.LATEX_SIAMESE_CAT)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSquirrel>> LATEX_SQUIRREL = register(
      "form_latex_squirrel", TransfurVariant.Builder.of(ChangedEntities.LATEX_SQUIRREL)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexStiger>> LATEX_STIGER = register(
      "form_latex_stiger",
      TransfurVariant.Builder.<LatexStiger>of(ChangedEntities.LATEX_STIGER)
         .canClimb()
         .extraHands()
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .addAbility(ChangedAbilities.CREATE_COBWEB)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexTigerShark>> LATEX_TIGER_SHARK = register(
      "form_latex_tiger_shark",
      TransfurVariant.Builder.<LatexTigerShark>of(ChangedEntities.LATEX_TIGER_SHARK).gills().addAbility(ChangedAbilities.SUMMON_SHARKS)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexTrafficConeDragon>> LATEX_TRAFFIC_CONE_DRAGON = register(
      "form_latex_traffic_cone_dragon", TransfurVariant.Builder.<LatexTrafficConeDragon>of(ChangedEntities.LATEX_TRAFFIC_CONE_DRAGON).replicating()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexTranslucentLizard>> LATEX_TRANSLUCENT_LIZARD = register(
      "form_latex_translucent_lizard", TransfurVariant.Builder.<LatexTranslucentLizard>of(ChangedEntities.LATEX_TRANSLUCENT_LIZARD).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexWatermelonCat>> LATEX_WATERMELON_CAT = register(
      "form_latex_watermelon_cat",
      TransfurVariant.Builder.<LatexWatermelonCat>of(ChangedEntities.LATEX_WATERMELON_CAT)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexWhiteTiger>> LATEX_WHITE_TIGER = register(
      "form_latex_white_tiger",
      TransfurVariant.Builder.<LatexWhiteTiger>of(ChangedEntities.LATEX_WHITE_TIGER)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexYuin>> LATEX_YUIN = register(
      "form_latex_yuin", TransfurVariant.Builder.<LatexYuin>of(ChangedEntities.LATEX_YUIN).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteLatexCentaur>> WHITE_LATEX_CENTAUR = register(
      "form_white_latex_centaur",
      TransfurVariant.Builder.<WhiteLatexCentaur>of(ChangedEntities.WHITE_LATEX_CENTAUR).quadrupedal().cameraZOffset(0.4375F).rideable()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexGnollTaur>> LATEX_GNOLL_TAUR = register(
      "form_latex_gnoll_taur",
      TransfurVariant.Builder.<LatexGnollTaur>of(ChangedEntities.LATEX_GNOLL_TAUR).quadrupedal().cameraZOffset(0.4375F).absorbing().rideable()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteLatexKnight>> WHITE_LATEX_KNIGHT = register(
      "form_white_latex_knight", TransfurVariant.Builder.<WhiteLatexKnight>of(ChangedEntities.WHITE_LATEX_KNIGHT).absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteLatexKnightFusion>> WHITE_LATEX_KNIGHT_FUSION = register(
      "form_white_latex_knight_fusion", TransfurVariant.Builder.<WhiteLatexKnightFusion>of(ChangedEntities.WHITE_LATEX_KNIGHT_FUSION).replicating()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMantaRayFemale>> LATEX_MANTA_RAY_FEMALE = register(
      "form_latex_manta_ray/female", TransfurVariant.Builder.<LatexMantaRayFemale>of(ChangedEntities.LATEX_MANTA_RAY_FEMALE).gills().absorbing().noLegs()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMantaRayMale>> LATEX_MANTA_RAY_MALE = register(
      "form_latex_manta_ray/male", TransfurVariant.Builder.<LatexMantaRayMale>of(ChangedEntities.LATEX_MANTA_RAY_MALE).gills().replicating()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSiren>> LATEX_SIREN = register(
      "form_latex_mermaid_shark/female",
      TransfurVariant.Builder.<LatexSiren>of(ChangedEntities.LATEX_SIREN).gills().noLegs().absorbing().addAbility(ChangedAbilities.SIREN_SING)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexMermaidShark>> LATEX_MERMAID_SHARK = register(
      "form_latex_mermaid_shark/male", TransfurVariant.Builder.<LatexMermaidShark>of(ChangedEntities.LATEX_MERMAID_SHARK).gills().replicating().noLegs()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<BuffLatexSharkFemale>> LATEX_SHARK_FUSION_FEMALE = register(
      "form_latex_shark/female", TransfurVariant.Builder.<BuffLatexSharkFemale>of(ChangedEntities.LATEX_SHARK_FEMALE).gills().absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<BuffLatexSharkMale>> LATEX_SHARK_FUSION_MALE = register(
      "form_latex_shark/male", TransfurVariant.Builder.<BuffLatexSharkMale>of(ChangedEntities.LATEX_SHARK_MALE).gills().replicating()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSnowLeopardFemale>> LATEX_SNOW_LEOPARD_FEMALE = register(
      "form_latex_snow_leopard/female",
      TransfurVariant.Builder.<LatexSnowLeopardFemale>of(ChangedEntities.LATEX_SNOW_LEOPARD_FEMALE)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSnowLeopardMale>> LATEX_SNOW_LEOPARD_MALE = register(
      "form_latex_snow_leopard/male",
      TransfurVariant.Builder.<LatexSnowLeopardMale>of(ChangedEntities.LATEX_SNOW_LEOPARD_MALE)
         .scares(Creeper.class)
         .nightVision()
         .addAbility(ChangedAbilities.TOGGLE_NIGHT_VISION)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSquidDogFemale>> LATEX_SQUID_DOG_FEMALE = register(
      "form_latex_squid_dog/female",
      TransfurVariant.Builder.<LatexSquidDogFemale>of(ChangedEntities.LATEX_SQUID_DOG_FEMALE)
         .gills()
         .extraHands()
         .addAbility(ChangedAbilities.CREATE_INKBALL)
         .absorbing()
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<LatexSquidDogMale>> LATEX_SQUID_DOG_MALE = register(
      "form_latex_squid_dog/male",
      TransfurVariant.Builder.<LatexSquidDogMale>of(ChangedEntities.LATEX_SQUID_DOG_MALE).gills().extraHands().addAbility(ChangedAbilities.CREATE_INKBALL)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteWolfFemale>> WHITE_WOLF_FEMALE = register(
      "form_white_wolf/female",
      TransfurVariant.Builder.<WhiteWolfFemale>of(ChangedEntities.WHITE_WOLF_FEMALE)
         .scares(AbstractSkeleton.class)
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<WhiteWolfMale>> WHITE_WOLF_MALE = register(
      "form_white_wolf/male",
      TransfurVariant.Builder.<WhiteWolfMale>of(ChangedEntities.WHITE_WOLF_MALE)
         .scares(AbstractSkeleton.class)
         .sound(ChangedSounds.TRANSFUR_BY_NOT_LATEX.getId())
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PureWhiteLatexCerberus>> PURE_WHITE_LATEX_CERBERUS = register(
      "form_pure_white_latex_cerberus",
      TransfurVariant.Builder.<PureWhiteLatexCerberus>of(ChangedEntities.PURE_WHITE_LATEX_CERBERUS)
         .extraHands()
         .scares(AbstractSkeleton.class)
         .visionType(VisionType.REDUCED)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PureWhiteLatexWolf>> PURE_WHITE_LATEX_WOLF = register(
      "form_pure_white_latex_wolf",
      TransfurVariant.Builder.<PureWhiteLatexWolf>of(ChangedEntities.PURE_WHITE_LATEX_WOLF).scares(AbstractSkeleton.class).visionType(VisionType.REDUCED)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<PureWhiteLatexWolfPup>> PURE_WHITE_LATEX_WOLF_PUP = register(
      "form_pure_white_latex_wolf_pup",
      TransfurVariant.Builder.<PureWhiteLatexWolfPup>of(ChangedEntities.PURE_WHITE_LATEX_WOLF_PUP)
         .scares(AbstractSkeleton.class)
         .weakMining()
         .transfurMode(TransfurMode.ABSORPTION)
         .holdItemsInMouth()
         .visionType(VisionType.REDUCED)
   );
   public static final DeferredHolder<TransfurVariant<?>, TransfurVariant<CustomLatexEntity>> CUSTOM_LATEX = register(
      "form_custom_latex", TransfurVariant.Builder.of(ChangedEntities.CUSTOM_LATEX)
   );
   public static final Supplier<? extends TransfurVariant<?>> FALLBACK_VARIANT = WHITE_LATEX_WOLF_MALE;

   private static <T extends ChangedEntity> DeferredHolder<TransfurVariant<?>, TransfurVariant<T>> register(String name, TransfurVariant.Builder<T> builder) {
      return REGISTRY.register(name, builder::build);
   }

   public static void addChangedMobAssimilations(ProcessTransfur.GatherMobAssimilationsEvent event) {
      event.register(EntityType.BEE, EntityAssimilationBehavior.latexAssimilation(1.4, true, TransfurDecider.simpleMobDecider(LATEX_BEE, 3.0F)));
      event.register(
         EntityType.RABBIT,
         EntityAssimilationBehavior.latexAssimilation(2.0, true, TransfurDecider.simpleMobDecider(ChangedTransfurVariants.Gendered.LATEX_RABBITS, 3.0F))
      );
   }

   public static class Gendered {
      private static final List<GenderedPair<?, ?>> PAIRS = new ArrayList<>();
      public static final GenderedPair<WhiteLatexWolfMale, WhiteLatexWolfFemale> WHITE_LATEX_WOLVES = registerPair(
         ChangedTransfurVariants.WHITE_LATEX_WOLF_MALE, ChangedTransfurVariants.WHITE_LATEX_WOLF_FEMALE
      );
      public static final GenderedPair<DarkLatexWolfMale, DarkLatexWolfFemale> DARK_LATEX_WOLVES = registerPair(
         ChangedTransfurVariants.DARK_LATEX_WOLF_MALE, ChangedTransfurVariants.DARK_LATEX_WOLF_FEMALE
      );
      public static final GenderedPair<PhageLatexWolfMale, PhageLatexWolfFemale> PHAGE_LATEX_WOLVES = registerPair(
         ChangedTransfurVariants.PHAGE_LATEX_WOLF_MALE, ChangedTransfurVariants.PHAGE_LATEX_WOLF_FEMALE
      );
      public static final GenderedPair<LatexMantaRayMale, LatexMantaRayFemale> LATEX_MANTA_RAYS = registerPair(
         ChangedTransfurVariants.LATEX_MANTA_RAY_MALE, ChangedTransfurVariants.LATEX_MANTA_RAY_FEMALE
      );
      public static final GenderedPair<LatexRabbitMale, LatexRabbitFemale> LATEX_RABBITS = registerPair(
         ChangedTransfurVariants.LATEX_RABBIT_MALE, ChangedTransfurVariants.LATEX_RABBIT_FEMALE
      );
      public static final GenderedPair<LatexMermaidShark, LatexSiren> LATEX_MERMAID_SHARKS = registerPair(
         ChangedTransfurVariants.LATEX_MERMAID_SHARK, ChangedTransfurVariants.LATEX_SIREN
      );
      public static final GenderedPair<BuffLatexSharkMale, BuffLatexSharkFemale> LATEX_SHARK_FUSIONS = registerPair(
         ChangedTransfurVariants.LATEX_SHARK_FUSION_MALE, ChangedTransfurVariants.LATEX_SHARK_FUSION_FEMALE
      );
      public static final GenderedPair<LatexSquidDogMale, LatexSquidDogFemale> LATEX_SQUID_DOGS = registerPair(
         ChangedTransfurVariants.LATEX_SQUID_DOG_MALE, ChangedTransfurVariants.LATEX_SQUID_DOG_FEMALE
      );
      public static final GenderedPair<LatexSnowLeopardMale, LatexSnowLeopardFemale> LATEX_SNOW_LEOPARDS = registerPair(
         ChangedTransfurVariants.LATEX_SNOW_LEOPARD_MALE, ChangedTransfurVariants.LATEX_SNOW_LEOPARD_FEMALE
      );
      public static final GenderedPair<WhiteWolfMale, WhiteWolfFemale> WHITE_WOLVES = registerPair(
         ChangedTransfurVariants.WHITE_WOLF_MALE, ChangedTransfurVariants.WHITE_WOLF_FEMALE
      );
      public static final GenderedPair<GasWolfMale, GasWolfFemale> GAS_WOLVES = registerPair(
         ChangedTransfurVariants.GAS_WOLF_MALE, ChangedTransfurVariants.GAS_WOLF_FEMALE
      );

      public static <M extends ChangedEntity, F extends ChangedEntity> GenderedPair<M, F> registerPair(
         Supplier<? extends TransfurVariant<M>> maleVariant, Supplier<? extends TransfurVariant<F>> femaleVariant
      ) {
         GenderedPair<M, F> pair = new GenderedPair<>(maleVariant, femaleVariant);
         PAIRS.add(pair);
         return pair;
      }

      public static Stream<GenderedPair<?, ?>> getPairs() {
         return PAIRS.stream();
      }

      public static Optional<TransfurVariant<?>> getOpposite(TransfurVariant<?> variant) {
         return getPairs().<TransfurVariant<?>>mapMulti((pair, consumer) -> {
            if (pair.getMaleVariant() == variant) {
               consumer.accept(pair.getFemaleVariant());
            } else if (pair.getFemaleVariant() == variant) {
               consumer.accept(pair.getMaleVariant());
            }
         }).findAny();
      }

      public static boolean hasOpposite(TransfurVariant<?> variant) {
         return getPairs().anyMatch(pair -> pair.contains(variant));
      }
   }
}
