package net.ltxprogrammer.changed.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModelLayerLocation;
import net.ltxprogrammer.changed.data.DeferredModelLayerLocation;
import net.ltxprogrammer.changed.data.DelayLoadedModel;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Vector3f;

public class PatreonBenefits {
   private static final int COMPATIBLE_VERSION = 3;
   private static String REPO_BASE = "https://raw.githubusercontent.com/LtxProgrammer/patreon-benefits/main/";
   private static String LINKS_DOCUMENT = REPO_BASE + "listing.json";
   private static String VERSION_DOCUMENT = REPO_BASE + "version.txt";
   private static String FORMS_DOCUMENT = REPO_BASE + "forms/index.json";
   private static String FORMS_BASE = REPO_BASE + "forms/";
   private static final Map<UUID, PatreonBenefits.Tier> CACHED_LEVELS = new HashMap<>();
   public static int currentVersion;
   private static final Logger LOGGER = LogManager.getLogger(Changed.class);

   private static void updatePathStrings() {
      REPO_BASE = "https://" + (String)Changed.config.common.githubDomain.get() + "/LtxProgrammer/patreon-benefits/main/";
      LINKS_DOCUMENT = REPO_BASE + "listing.json";
      VERSION_DOCUMENT = REPO_BASE + "version.txt";
      FORMS_DOCUMENT = REPO_BASE + "forms/index.json";
      FORMS_BASE = REPO_BASE + "forms/";
   }

   public static void loadBenefits() throws IOException, InterruptedException {
      if ((Boolean)Changed.config.common.downloadPatreonContent.get()) {
         updatePathStrings();
         HttpClient client = HttpClient.newHttpClient();
         HttpRequest request = HttpRequest.newBuilder(URI.create(LINKS_DOCUMENT)).GET().build();

         try {
            JsonElement json = JsonParser.parseString(client.send(request, BodyHandlers.ofString()).body());
            JsonArray links = json.getAsJsonObject().get("players").getAsJsonArray();
            links.forEach(element -> {
               JsonObject object = element.getAsJsonObject();
               CACHED_LEVELS.put(UUID.fromString(object.get("uuid").getAsString()), PatreonBenefits.Tier.ofValue(object.get("tier").getAsInt()));
            });
         } catch (Exception var5) {
            LOGGER.error("Encountered error while fetching patronage levels");
            throw var5;
         }

         try {
            request = HttpRequest.newBuilder(URI.create(VERSION_DOCUMENT)).GET().build();
            currentVersion = Integer.parseInt(client.send(request, BodyHandlers.ofString()).body().replace("\n", ""));
         } catch (Exception var4) {
            LOGGER.error("Encountered error while fetching patron data version");
            throw var4;
         }
      }
   }

   public static PatreonBenefits.Tier getPlayerTier(Player player) {
      return CACHED_LEVELS.getOrDefault(player.getUUID(), PatreonBenefits.Tier.NONE);
   }

   public static Component getPlayerName(Player player, Component username) {
      if (!(Boolean)Changed.config.common.displayPatronage.get()) {
         return username;
      } else {
         Component copy = username.copy();
         switch (getPlayerTier(player)) {
            case LEVEL0:
               copy.getSiblings().add(Component.literal(" | "));
               copy.getSiblings().add(Component.translatable("changed.patreon.level0").withStyle(ChatFormatting.GRAY));
               break;
            case LEVEL1:
               copy.getSiblings().add(Component.literal(" | "));
               copy.getSiblings().add(Component.translatable("changed.patreon.level1").withStyle(ChatFormatting.GREEN));
               break;
            case LEVEL2:
               copy.getSiblings().add(Component.literal(" | "));
               copy.getSiblings().add(Component.translatable("changed.patreon.level2").withStyle(ChatFormatting.AQUA));
               break;
            case LEVEL3:
               copy.getSiblings().add(Component.literal(" | "));
               copy.getSiblings().add(Component.translatable("changed.patreon.level3").withStyle(ChatFormatting.LIGHT_PURPLE));
               break;
            case LEVEL4:
               copy.getSiblings().add(Component.literal(" | "));
               copy.getSiblings().add(Component.translatable("changed.patreon.level4").withStyle(ChatFormatting.GOLD));
         }

         return copy;
      }
   }

   public static Component getPlayerName(Player player) {
      return getPlayerName(player, player.getDisplayName());
   }

   public static record AnimationData(boolean hasTail, boolean swimTail, boolean hasWings, boolean hasWingsV2) {
      public static final PatreonBenefits.AnimationData DEFAULT = new PatreonBenefits.AnimationData(true, false, false, false);

      public static PatreonBenefits.AnimationData fromJSON(JsonElement object) {
         if (object != null && !object.isJsonNull() && object.isJsonObject()) {
            JsonObject json = (JsonObject)object;
            return new PatreonBenefits.AnimationData(
               GsonHelper.getAsBoolean(json, "hasTail", GsonHelper.getAsBoolean(json, "hastail", true)),
               GsonHelper.getAsBoolean(json, "swimTail", GsonHelper.getAsBoolean(json, "swimtail", false)),
               GsonHelper.getAsBoolean(json, "hasWings", GsonHelper.getAsBoolean(json, "haswings", false)),
               GsonHelper.getAsBoolean(json, "hasWingsV2", GsonHelper.getAsBoolean(json, "haswingsv2", false))
            );
         } else {
            return DEFAULT;
         }
      }
   }

   public static record EntityData(
      Color3 primaryColor,
      Color3 secondaryColor,
      List<Color3> dripColors,
      List<Color3> hairColors,
      List<HairStyle> hairStyles,
      EntityDimensions dimensions,
      boolean organic
   ) {
      public static PatreonBenefits.EntityData fromJSON(UUID uuid, JsonObject object) {
         List<Color3> dripColors = new ArrayList<>();

         try {
            object.get("particles").getAsJsonArray().forEach(color -> dripColors.add(Color3.getColor(color.getAsString())));
         } catch (Exception var8) {
         }

         List<Color3> hairColors = new ArrayList<>();

         try {
            object.get("hairColor").getAsJsonArray().forEach(color -> hairColors.add(Color3.getColor(color.getAsString())));
         } catch (Exception var7) {
         }

         if (hairColors.isEmpty()) {
            hairColors.add(Color3.WHITE);
         }

         List<HairStyle> styles = new ArrayList<>();
         if (object.has("hairStyles")) {
            if (object.get("hairStyles").isJsonArray()) {
               object.get("hairColor").getAsJsonArray().forEach(style -> {
                  try {
                     styles.add((HairStyle)ChangedRegistry.HAIR_STYLE.get().get(ResourceLocation.tryParse(style.getAsString())));
                  } catch (Exception var3x) {
                     PatreonBenefits.LOGGER.warn("Bad hairStyle {}", style);
                  }
               });
            } else {
               try {
                  styles.addAll(Objects.requireNonNull(HairStyle.Collection.byName(object.get("hairStyles").getAsString())).getStyles());
               } catch (Exception var6) {
                  PatreonBenefits.LOGGER.warn("Bad type {}", object.get("hairStyles"));
               }
            }
         }

         if (styles.isEmpty()) {
            styles.add((HairStyle)HairStyle.BALD.get());
         }

         return new PatreonBenefits.EntityData(
            Color3.getColor(GsonHelper.getAsString(object, "primaryColor", "WHITE")),
            Color3.getColor(GsonHelper.getAsString(object, "secondaryColor", "WHITE")),
            dripColors,
            hairColors,
            styles,
            EntityDimensions.scalable(object.get("width").getAsFloat(), object.get("height").getAsFloat()),
            GsonHelper.getAsBoolean(object, "organic", false)
         );
      }
   }

   public static record ModelData(
      DeferredModelLayerLocation modelLayerLocation,
      Map<ArmorModel, DeferredModelLayerLocation> armorModelLayerLocation,
      ResourceLocation texture,
      Optional<ResourceLocation> emissive,
      PatreonBenefits.AnimationData animationData,
      boolean oldModelRig,
      Cacheable<DelayLoadedModel> model,
      Cacheable<DelayLoadedModel> armorModelInner,
      Cacheable<DelayLoadedModel> armorModelOuter,
      float shadowSize,
      float hipOffset,
      float torsoWidth,
      float forwardOffset,
      float torsoLength,
      float armLength,
      float legLength
   ) {
      public static PatreonBenefits.ModelData fromJSON(Function<String, JsonObject> jsonGetter, String fullId, JsonObject object) {
         ResourceLocation textureLocation = Changed.modResource(fullId + "/texture.png");
         ResourceLocation modelLocation = Changed.modResource(fullId + "/model");
         DeferredModelLayerLocation layerLocation = new DeferredModelLayerLocation(modelLocation, "main");
         Map<ArmorModel, DeferredModelLayerLocation> armorLocations = Arrays.stream(ArmorModel.values())
            .collect(Collectors.toMap(Function.identity(), layer -> ArmorModelLayerLocation.createArmorLocation(layer, modelLocation)));
         return new PatreonBenefits.ModelData(
            layerLocation,
            armorLocations,
            textureLocation,
            GsonHelper.getAsBoolean(object, "emissive", false) ? Optional.of(Changed.modResource(fullId + "/emissive.png")) : Optional.empty(),
            PatreonBenefits.AnimationData.fromJSON(object.get("animation")),
            GsonHelper.getAsBoolean(object, "oldModelRig", true),
            Cacheable.of(() -> DelayLoadedModel.parse(jsonGetter.apply(fullId + "/model.json"))),
            Cacheable.of(() -> DelayLoadedModel.parse(jsonGetter.apply(fullId + "/armor_inner.json"))),
            Cacheable.of(() -> DelayLoadedModel.parse(jsonGetter.apply(fullId + "/armor_outer.json"))),
            GsonHelper.getAsFloat(object, "shadowsize", 0.5F),
            GsonHelper.getAsFloat(object, "hipOffset", -2.0F),
            GsonHelper.getAsFloat(object, "torsoWidth", 5.0F),
            GsonHelper.getAsFloat(object, "forwardOffset", 0.0F),
            GsonHelper.getAsFloat(object, "torsoLength", 12.0F),
            GsonHelper.getAsFloat(object, "armLength", 12.0F),
            GsonHelper.getAsFloat(object, "legLength", 12.0F)
         );
      }

      public void registerLayerDefinitions(BiConsumer<DeferredModelLayerLocation, Supplier<LayerDefinition>> registrar) {
         BiFunction<Function<UUID, DelayLoadedModel.Outline>, Pair<DelayLoadedModel.Part, DelayLoadedModel.Outline>, Vector3f> partFixer = this.oldModelRig
            ? DelayLoadedModel.HUMANOID_PART_FIXER
            : DelayLoadedModel.PART_NO_FIX;
         BiFunction<Function<UUID, DelayLoadedModel.Outline>, DelayLoadedModel.Outline, Vector3f> groupFixer = this.oldModelRig
            ? DelayLoadedModel.HUMANOID_GROUP_FIXER
            : DelayLoadedModel.GROUP_NO_FIX;
         registrar.accept(this.modelLayerLocation, () -> this.model.get().createBodyLayer(partFixer, groupFixer));
         registrar.accept(this.armorModelLayerLocation.get(ArmorModel.ARMOR_INNER), () -> this.armorModelInner.get().createBodyLayer(partFixer, groupFixer));
         registrar.accept(this.armorModelLayerLocation.get(ArmorModel.ARMOR_OUTER), () -> this.armorModelOuter.get().createBodyLayer(partFixer, groupFixer));
         registrar.accept(
            this.armorModelLayerLocation.get(ArmorModel.CLOTHING_INNER), () -> this.armorModelInner.get().createBodyLayer(partFixer, groupFixer, -0.25F)
         );
         registrar.accept(
            this.armorModelLayerLocation.get(ArmorModel.CLOTHING_MIDDLE), () -> this.armorModelInner.get().createBodyLayer(partFixer, groupFixer, -0.2F)
         );
         registrar.accept(
            this.armorModelLayerLocation.get(ArmorModel.CLOTHING_OUTER), () -> this.armorModelOuter.get().createBodyLayer(partFixer, groupFixer, -0.75F)
         );
      }

      public void registerTextures(Consumer<ResourceLocation> registrar) {
         registrar.accept(this.texture);
         this.emissive.ifPresent(registrar);
      }
   }

   public static enum Tier {
      NONE(-1),
      LEVEL0(0),
      LEVEL1(1),
      LEVEL2(2),
      LEVEL3(3),
      LEVEL4(4);

      final int value;

      private Tier(int value) {
         this.value = value;
      }

      public static PatreonBenefits.Tier ofValue(int v) {
         for (PatreonBenefits.Tier l : values()) {
            if (l.value == v) {
               return l;
            }
         }

         return null;
      }
   }
}
