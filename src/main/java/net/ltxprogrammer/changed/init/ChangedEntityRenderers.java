package net.ltxprogrammer.changed.init;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.client.RegisterComplexRenderersEvent;
import net.ltxprogrammer.changed.client.renderer.BehemothHandLeftRenderer;
import net.ltxprogrammer.changed.client.renderer.BehemothHandRightRenderer;
import net.ltxprogrammer.changed.client.renderer.BehemothHeadRenderer;
import net.ltxprogrammer.changed.client.renderer.BipedArmorStandRenderer;
import net.ltxprogrammer.changed.client.renderer.BuffLatexSharkFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.BuffLatexSharkMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.CentaurArmorStandRenderer;
import net.ltxprogrammer.changed.client.renderer.CustomLatexRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexDoubleYufengRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexWolfMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexWolfPartialRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexWolfPupRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexYufengRenderer;
import net.ltxprogrammer.changed.client.renderer.EmittedLaserRenderer;
import net.ltxprogrammer.changed.client.renderer.ExoskeletonRenderer;
import net.ltxprogrammer.changed.client.renderer.GasSkunkRenderer;
import net.ltxprogrammer.changed.client.renderer.GasTigerRenderer;
import net.ltxprogrammer.changed.client.renderer.GasWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.GasWolfMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.GasWolfPupRenderer;
import net.ltxprogrammer.changed.client.renderer.GreenLizardRenderer;
import net.ltxprogrammer.changed.client.renderer.HeadlessKnightRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexAlienRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBeeRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBeifengRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBenignOrcaRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBenignWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBlueDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexBlueWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexCrocodileRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexCrowRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexCrystalWolfHornedRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexCrystalWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexDeerRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexEelRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexFennecFoxRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexGnollTaurRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexGoldenDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexHumanRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexHypnoCatRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexKeonWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexKoboldRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexLeafRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMantaRayFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMantaRayMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMedusaCatRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMermaidSharkRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMimicPlantRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMingCatRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMothRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexMutantBloodcellWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexOrcaRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexOtterRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexPinkDeerRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexPinkWyvernRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexPinkYuinDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexPurpleFoxRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexRabbitFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexRabbitMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexRaccoonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexRedDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexRedPandaRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSharkRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSiameseCatRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSirenRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSnakeRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSniperDogRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSnowLeopardFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSnowLeopardMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSquidDogFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSquidDogMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexSquirrelRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexStigerRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexTigerSharkRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexTrafficConeDragonRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexTranslucentLizardRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexWatermelonCatRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexWhiteTigerRenderer;
import net.ltxprogrammer.changed.client.renderer.LatexYuinRenderer;
import net.ltxprogrammer.changed.client.renderer.LeglessArmorStandRenderer;
import net.ltxprogrammer.changed.client.renderer.MilkPuddingRenderer;
import net.ltxprogrammer.changed.client.renderer.PhageLatexWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.PhageLatexWolfMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.PooltoyWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.PureWhiteLatexCerberusRenderer;
import net.ltxprogrammer.changed.client.renderer.PureWhiteLatexWolfPupRenderer;
import net.ltxprogrammer.changed.client.renderer.PureWhiteLatexWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.RoombaRenderer;
import net.ltxprogrammer.changed.client.renderer.SeatEntityRenderer;
import net.ltxprogrammer.changed.client.renderer.SharkRenderer;
import net.ltxprogrammer.changed.client.renderer.WallSignRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexCentaurRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexKnightFusionRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexKnightRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexWolfMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.WhiteWolfMaleRenderer;
import net.ltxprogrammer.changed.client.renderer.particle.GasParticleRenderer;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.ComplexRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public class ChangedEntityRenderers {
   private static final List<EntityType<? extends ChangedEntity>> copyPlayerLayers = new ArrayList<>();
   private static Map<EntityType<? extends ComplexRenderer>, Map<String, EntityRenderer<? extends ComplexRenderer>>> complexRenderers = ImmutableMap.of();

   public static <T extends Entity> Optional<EntityRenderer<? super T>> getComplexRenderer(T entity) {
      if (entity instanceof ComplexRenderer complexRenderer) {
         Optional<Map<String, EntityRenderer<? extends ComplexRenderer>>> renderers = Optional.ofNullable(complexRenderers.get(entity.getType()));
         return renderers.map(map -> (EntityRenderer<? super T>)map.getOrDefault(complexRenderer.getModelName(), map.get("default")));
      } else {
         return Optional.empty();
      }
   }

   public static List<EntityType<? extends ChangedEntity>> getCopyPlayerLayers() {
      return copyPlayerLayers;
   }

   public static Stream<EntityRenderer<? extends ComplexRenderer>> getComplexRenderers(String name) {
      return complexRenderers.values().stream().map(entityRenderers -> entityRenderers.get(name));
   }

   public static void registerComplexRenderers(Context context) {
      RegisterComplexRenderersEvent event = new RegisterComplexRenderersEvent();
      ModLoader.postEvent(event);
      complexRenderers = event.build(context);
   }

   @SubscribeEvent
   public static void registerComplexEntityRenderers(RegisterComplexRenderersEvent event) {
      event.registerEntityRenderer((EntityType)ChangedEntities.DARK_LATEX_WOLF_PARTIAL.get(), "default", DarkLatexWolfPartialRenderer.forModelSize(false));
      event.registerEntityRenderer((EntityType)ChangedEntities.DARK_LATEX_WOLF_PARTIAL.get(), "slim", DarkLatexWolfPartialRenderer.forModelSize(true));
      event.registerEntityRenderer((EntityType)ChangedEntities.LATEX_HUMAN.get(), "default", LatexHumanRenderer.forModelSize(false));
      event.registerEntityRenderer((EntityType)ChangedEntities.LATEX_HUMAN.get(), "slim", LatexHumanRenderer.forModelSize(true));
   }

   public static <T extends ChangedEntity> void registerHumanoid(
      RegisterRenderers event, EntityType<? extends T> entityType, EntityRendererProvider<T> entityRendererProvider
   ) {
      copyPlayerLayers.add(entityType);
      event.registerEntityRenderer(entityType, entityRendererProvider);
   }

   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      copyPlayerLayers.clear();
      event.registerEntityRenderer((EntityType)ChangedEntities.BEHEMOTH_HEAD.get(), BehemothHeadRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.BEHEMOTH_HAND_LEFT.get(), BehemothHandLeftRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.BEHEMOTH_HAND_RIGHT.get(), BehemothHandRightRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GAS_SKUNK.get(), GasSkunkRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GAS_TIGER.get(), GasTigerRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GAS_WOLF_FEMALE.get(), GasWolfFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GAS_WOLF_MALE.get(), GasWolfMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GAS_WOLF_PUP.get(), GasWolfPupRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.POOLTOY_WOLF.get(), PooltoyWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_DRAGON.get(), DarkLatexDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_LATEX_WOLF_FEMALE.get(), DarkLatexWolfFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_LATEX_WOLF_MALE.get(), DarkLatexWolfMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_LATEX_WOLF_PUP.get(), DarkLatexWolfPupRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_LATEX_YUFENG.get(), DarkLatexYufengRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.DARK_LATEX_DOUBLE_YUFENG.get(), DarkLatexDoubleYufengRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.PHAGE_LATEX_WOLF_FEMALE.get(), PhageLatexWolfFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.PHAGE_LATEX_WOLF_MALE.get(), PhageLatexWolfMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.HEADLESS_KNIGHT.get(), HeadlessKnightRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_ALIEN.get(), LatexAlienRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_BEE.get(), LatexBeeRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.BEIFENG.get(), LatexBeifengRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.BENIGN_LATEX_ORCA.get(), LatexBenignOrcaRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.BENIGN_LATEX_WOLF.get(), LatexBenignWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.BLUE_LATEX_DRAGON.get(), LatexBlueDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.BLUE_LATEX_WOLF.get(), LatexBlueWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_CROCODILE.get(), LatexCrocodileRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_CROW.get(), LatexCrowRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.CRYSTAL_WOLF.get(), LatexCrystalWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.CRYSTAL_WOLF_HORNED.get(), LatexCrystalWolfHornedRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_DEER.get(), LatexDeerRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_EEL.get(), LatexEelRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_FENNEC_FOX.get(), LatexFennecFoxRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_GOLDEN_DRAGON.get(), LatexGoldenDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.GREEN_LIZARD.get(), GreenLizardRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_HYPNO_CAT.get(), LatexHypnoCatRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_KEON_WOLF.get(), LatexKeonWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_KOBOLD.get(), LatexKoboldRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_LEAF.get(), LatexLeafRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MANTA_RAY_FEMALE.get(), LatexMantaRayFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MANTA_RAY_MALE.get(), LatexMantaRayMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MEDUSA_CAT.get(), LatexMedusaCatRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MIMIC_PLANT.get(), LatexMimicPlantRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MING_CAT.get(), LatexMingCatRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MERMAID_SHARK.get(), LatexMermaidSharkRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MOTH.get(), LatexMothRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_MUTANT_BLOODCELL_WOLF.get(), LatexMutantBloodcellWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_ORCA.get(), LatexOrcaRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_OTTER.get(), LatexOtterRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_PINK_DEER.get(), LatexPinkDeerRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_PINK_WYVERN.get(), LatexPinkWyvernRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_PINK_YUIN_DRAGON.get(), LatexPinkYuinDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_PURPLE_FOX.get(), LatexPurpleFoxRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_RABBIT_FEMALE.get(), LatexRabbitFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_RABBIT_MALE.get(), LatexRabbitMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_RACCOON.get(), LatexRaccoonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_RED_DRAGON.get(), LatexRedDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_RED_PANDA.get(), LatexRedPandaRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SHARK.get(), LatexSharkRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SHARK_FEMALE.get(), BuffLatexSharkFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SHARK_MALE.get(), BuffLatexSharkMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SIAMESE_CAT.get(), LatexSiameseCatRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SIREN.get(), LatexSirenRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SNAKE.get(), LatexSnakeRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.SNIPER_DOG.get(), LatexSniperDogRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SNOW_LEOPARD_FEMALE.get(), LatexSnowLeopardFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SNOW_LEOPARD_MALE.get(), LatexSnowLeopardMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SQUID_DOG_FEMALE.get(), LatexSquidDogFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SQUID_DOG_MALE.get(), LatexSquidDogMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_SQUIRREL.get(), LatexSquirrelRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_STIGER.get(), LatexStigerRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_TIGER_SHARK.get(), LatexTigerSharkRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_TRAFFIC_CONE_DRAGON.get(), LatexTrafficConeDragonRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_TRANSLUCENT_LIZARD.get(), LatexTranslucentLizardRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_WATERMELON_CAT.get(), LatexWatermelonCatRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_WHITE_TIGER.get(), LatexWhiteTigerRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_YUIN.get(), LatexYuinRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_LATEX_CENTAUR.get(), WhiteLatexCentaurRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.LATEX_GNOLL_TAUR.get(), LatexGnollTaurRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_LATEX_KNIGHT.get(), WhiteLatexKnightRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_LATEX_KNIGHT_FUSION.get(), WhiteLatexKnightFusionRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_LATEX_WOLF_FEMALE.get(), WhiteLatexWolfFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_LATEX_WOLF_MALE.get(), WhiteLatexWolfMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_WOLF_MALE.get(), WhiteWolfMaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.WHITE_WOLF_FEMALE.get(), WhiteWolfFemaleRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.PURE_WHITE_LATEX_CERBERUS.get(), PureWhiteLatexCerberusRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.PURE_WHITE_LATEX_WOLF.get(), PureWhiteLatexWolfRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.PURE_WHITE_LATEX_WOLF_PUP.get(), PureWhiteLatexWolfPupRenderer::new);
      registerHumanoid(event, (EntityType)ChangedEntities.CUSTOM_LATEX.get(), CustomLatexRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.MILK_PUDDING.get(), MilkPuddingRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.FERAL_LATEX_SHARK.get(), SharkRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.ROOMBA.get(), RoombaRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.EXOSKELETON.get(), ExoskeletonRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.SEAT_ENTITY.get(), SeatEntityRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.LATEX_INKBALL.get(), ThrownItemRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.GAS_PARTICLE.get(), GasParticleRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.WALL_SIGN.get(), WallSignRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.EMITTED_LASER.get(), EmittedLaserRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.BIPED_ARMOR_STAND.get(), BipedArmorStandRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.CENTAUR_ARMOR_STAND.get(), CentaurArmorStandRenderer::new);
      event.registerEntityRenderer((EntityType)ChangedEntities.LEGLESS_ARMOR_STAND.get(), LeglessArmorStandRenderer::new);
   }
}
