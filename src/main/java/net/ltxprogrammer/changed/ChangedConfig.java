package net.ltxprogrammer.changed;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class ChangedConfig {
    private static final Logger LOGGER = LogManager.getLogger();
    static final Marker CONFIG = MarkerManager.getMarker("CONFIG");
    private final Pair<ChangedConfig.Common, ModConfigSpec> commonPair;
    private final Pair<ChangedConfig.Client, ModConfigSpec> clientPair;
    private final Pair<ChangedConfig.Server, ModConfigSpec> serverPair;
    private final List<ChangedConfig.AdditionalData> additionalDataList = new ArrayList<>();
    public final ChangedConfig.Common common;
    public final ChangedConfig.Client client;
    public final ChangedConfig.Server server;

    public void saveAdditionalData() {
        this.additionalDataList.forEach(data -> {
            Path path = FMLPaths.CONFIGDIR.get().resolve("changed").resolve(data.getName() + ".nbt");

            try {
                CompoundTag tag = new CompoundTag();
                data.save(tag);
                Files.createDirectories(path.getParent());
                NbtIo.writeCompressed(tag, path);
            } catch (IOException e) {
                Changed.LOGGER.error("Failed to write data for \"{}\"", data.getName(), e);
            }
        });
    }

    public void updateAdditionalData() {
        this.additionalDataList.forEach(data -> {
            Path path = FMLPaths.CONFIGDIR.get().resolve("changed").resolve(data.getName() + ".nbt");

            try {
                CompoundTag tag = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
                data.load(tag);
            } catch (IOException e) {
                Changed.LOGGER.warn("Data file missing or corrupted for \"{}\", initializing on defaults", data.getName());

                try {
                    CompoundTag tagx = new CompoundTag();
                    data.save(tagx);
                    Files.createDirectories(path.getParent());
                    NbtIo.writeCompressed(tagx, path);
                } catch (IOException ex) {
                    Changed.LOGGER.error("Failed to write defaults for \"{}\"", data.getName(), ex);
                }
            }
        });
    }

    public ChangedConfig(ModContainer container) {
        this.commonPair = new Builder().configure(ChangedConfig.Common::new);
        this.clientPair = new Builder().configure(ChangedConfig.Client::new);
        this.serverPair = new Builder().configure(ChangedConfig.Server::new);
        this.additionalDataList.add(this.clientPair.getLeft());
        container.registerConfig(ModConfig.Type.COMMON, this.commonPair.getRight());
        container.registerConfig(ModConfig.Type.CLIENT, this.clientPair.getRight());
        container.registerConfig(ModConfig.Type.SERVER, this.serverPair.getRight());
        this.common = this.commonPair.getLeft();
        this.client = this.clientPair.getLeft();
        this.server = this.serverPair.getLeft();
        this.updateAdditionalData();
    }

    private interface AdditionalData {
        String getName();

        void load(CompoundTag tag);

        void save(CompoundTag tag);
    }

    public enum TransfurMeterPosition {
        BOTTOM_LEFT(0.0F, 10, 1.0F, -40, 0, 0),
        HOTBAR_LEFT(0.5F, -110, 1.0F, -40, -29, 0),
        HOTBAR_RIGHT(0.5F, 100, 1.0F, -40, 0, 29);

        private final float xScale;
        private final int xOffset;
        private final float yScale;
        private final int yOffset;
        private final int offhandOffsetLeft;
        private final int offhandOffsetRight;

        TransfurMeterPosition(float xScale, int xOffset, float yScale, int yOffset, int offhandOffsetLeft, int offhandOffsetRight) {
            this.xScale = xScale;
            this.xOffset = xOffset;
            this.yScale = yScale;
            this.yOffset = yOffset;
            this.offhandOffsetLeft = offhandOffsetLeft;
            this.offhandOffsetRight = offhandOffsetRight;
        }

        public int getX(float screenWidth, LivingEntity livingEntity) {
            int offset;
            if (livingEntity.getOffhandItem().isEmpty()) {
                offset = 0;
            } else if (livingEntity.getMainArm().getOpposite() == HumanoidArm.LEFT) {
                offset = this.offhandOffsetLeft;
            } else {
                offset = this.offhandOffsetRight;
            }

            return Mth.floor(screenWidth * this.xScale) + this.xOffset + offset;
        }

        public int getY(float screenHeight) {
            return Mth.floor(screenHeight * this.yScale) + this.yOffset;
        }
    }

    public static class Client implements ChangedConfig.AdditionalData {
        public final ConfigValue<Boolean> showContentWarning;
        public final ConfigValue<Boolean> useGoopyInventory;
        public final ConfigValue<Boolean> useGoopyHearts;
        public final ConfigValue<Boolean> useBlinkingEyes;
        public final ConfigValue<Boolean> cacheGeneratedTextures;
        public final ConfigValue<Boolean> memCacheBaseImages;
        public final ConfigValue<Boolean> generateUniqueTexturesForAllBlocks;
        public final ConfigValue<Boolean> fastAndCheapLatexBlocks;
        public final ConfigValue<TransfurMeterPosition> transfurMeterPosition;
        public final ConfigValue<Boolean> renderDripParticlesWithNormal;
        public final ConfigValue<Boolean> latexBlocksDrip;
        public final BasicPlayerInfo basicPlayerInfo = new BasicPlayerInfo();

        public Client(Builder builder) {
            builder.comment("Show content warning on launch (Disables automatically)");
            this.showContentWarning = builder.define("showContentWarning", true);
            builder.comment("Enable/disable the gooey inventory");
            this.useGoopyInventory = builder.define("useGooeyInventory", true);
            builder.comment("Enable/disable the gooey hearts");
            this.useGoopyHearts = builder.define("useGoopyHearts", true);
            builder.comment("Enable/disable compatible models to blink intermittently");
            this.useBlinkingEyes = builder.define("useBlinkingEyes", false);
            builder.comment(
                "Caching generated latex covering textures will decrease load time, but will disable recreating the cache if you change resource packs. This cache is stored on your disk. It's recommended to enable this while loading large modpacks"
            );
            this.cacheGeneratedTextures = builder.define("cacheGeneratedTextures", true);
            builder.comment(
                "While generating textures, the generator will store all used block textures in memory until all textures are generated. It's recommended to disable this while loading large modpacks"
            );
            this.memCacheBaseImages = builder.define("memCacheBaseImages", true);
            builder.comment(
                "Large modpacks will eat up all your memory if unique textures are generated for every block, this will apply a generic texture for all cube like models"
            );
            this.generateUniqueTexturesForAllBlocks = builder.define("generateUniqueTexturesForAllBlocks", true);
            builder.comment("Got a lot of mods? Unique model generation will be limited to minecraft and changed");
            this.fastAndCheapLatexBlocks = builder.define("fastAndCheapLatexBlocks", false);
            builder.comment("Specify the location of the transfur meter");
            this.transfurMeterPosition = builder.defineEnum("transfurMeterPosition", TransfurMeterPosition.BOTTOM_LEFT);
            builder.comment("Disable this to test fix for black drip particles (https://github.com/LtxProgrammer/Changed-Minecraft-Mod/issues/1291)");
            this.renderDripParticlesWithNormal = builder.define("renderDripParticlesWithNormal", true);
            builder.comment("Should latex blocks and latex covered blocks drip latex");
            this.latexBlocksDrip = builder.define("latexBlocksDrip", true);
        }

        @Override
        public String getName() {
            return "client";
        }

        @Override
        public void load(CompoundTag tag) {
            this.basicPlayerInfo.load(tag.getCompound("basicPlayerInfo"));
        }

        @Override
        public void save(CompoundTag tag) {
            CompoundTag bpi = new CompoundTag();
            this.basicPlayerInfo.save(bpi);
            tag.put("basicPlayerInfo", bpi);
        }
    }

    public static class Common {
        public final ConfigValue<Boolean> downloadPatreonContent;
        public final ConfigValue<String> githubDomain;
        public final ConfigValue<Boolean> displayPatronage;

        public Common(Builder builder) {
            builder.comment(
                "Choose whether this instance will download patreon content. If disabled: this instance will not recognize patrons' rank or special form."
            );
            this.downloadPatreonContent = builder.define("downloadPatreonContent", true);
            builder.comment("Choose your domain. Let's you specify a mirror domain if your ISP blocks github (for whatever reason).");
            this.githubDomain = builder.define("githubDomain", "raw.githubusercontent.com");
            builder.comment("Compatibility is weird, you can disable displaying player's patronage to Changed:MC here.");
            this.displayPatronage = builder.define("displayPatronage", true);
        }
    }

    public static class Server {
        public final ConfigValue<Boolean> showTFNametags;
        public final ConfigValue<List<? extends String>> blacklistCoverBlocks;
        public final ConfigValue<List<? extends String>> whitelistCoverBlocks;
        public final ConfigValue<Boolean> playerControllingAbilities;
        public final ConfigValue<Boolean> isGrabEnabled;
        public final ConfigValue<Double> bpiSizeMinimum;
        public final ConfigValue<Double> bpiSizeMaximum;
        public final ConfigValue<Double> bpiSizeMinimumNPC;
        public final ConfigValue<Double> bpiSizeMaximumNPC;
        public final ConfigValue<Boolean> debugFacilitiesEnabled;
        public final ConfigValue<Boolean> unlimitedLatexSpread;
        public final ConfigValue<Boolean> doMobAssimilation;
        public final ConfigValue<Integer> facilityGenerateDepth;
        public final ConfigValue<Integer> facilityRollForSizeAttempts;
        public final ConfigValue<Integer> facilityPlacementAttemptsPerPieceType;

        public Server(Builder builder) {
            builder.comment("Should transfurred players have a nametag");
            this.showTFNametags = builder.define("showTFNametags", true);
            builder.comment("Blacklist any blocks from being covered. Acceptable formats: \"@modid\", \"#tag\", \"modid:block_id\"");
            this.blacklistCoverBlocks = builder.defineList("blacklistCoverBlocks", List::of, () -> "", RegistryElementPredicate::isValidSyntax);
            builder.comment("Overrides any matches found in blacklistCoverBlocks. If the blacklist is empty, any blocks not in this list will not cover");
            this.whitelistCoverBlocks = builder.defineList("whitelistCoverBlocks", List::of, () -> "", RegistryElementPredicate::isValidSyntax);
            builder.comment("Can latex abilities (hypno, siren) affect players.");
            this.playerControllingAbilities = builder.define("playerControllingAbilities", true);
            builder.comment("Can latexes use the grab ability on players.");
            this.isGrabEnabled = builder.define("isGrabEnabled", true);
            builder.comment("Acceptable model scaling through BPI, minimum value (Default: -5%)");
            this.bpiSizeMinimum = builder.defineInRange("bpiSizeMinimum", 0.95, 0.05, 1024.0);
            builder.comment("Acceptable model scaling through BPI, maximum value (Default: +5%)");
            this.bpiSizeMaximum = builder.defineInRange("bpiSizeMaximum", 1.05, 0.05, 1024.0);
            builder.comment("Acceptable model scaling through BPI when an NPC is spawned, minimum value (Default: -5%)");
            this.bpiSizeMinimumNPC = builder.defineInRange("bpiSizeMinimumNPC", 0.95, 0.05, 1024.0);
            builder.comment("Acceptable model scaling through BPI when an NPC is spawned, maximum value (Default: +5%)");
            this.bpiSizeMaximumNPC = builder.defineInRange("bpiSizeMaximumNPC", 1.05, 0.05, 1024.0);
            builder.comment("Should the server broadcast facility debug info.");
            this.debugFacilitiesEnabled = builder.define("debugFacilitiesEnabled", false);
            builder.comment("Should latex spread not be limited around a source.");
            this.unlimitedLatexSpread = builder.define("unlimitedLatexSpread", false);
            builder.comment("Should latexes be able to assimilate certain mobs to become a transfur source.");
            this.doMobAssimilation = builder.define("doMobAssimilation", true);
            builder.comment("How many pieces deep should the facility generator generate for (Higher = larger, takes way longer to generate).");
            this.facilityGenerateDepth = builder.defineInRange("facility.generateDepth", 20, 1, 64);
            builder.comment("How many times should the facility generator generate the same facility to maximize size (Lower = faster).");
            this.facilityRollForSizeAttempts = builder.defineInRange("facility.rollForSizeAttempts", 1, 1, 256);
            builder.comment("How many attempts should the facility generator try to place pieces before giving up (Lower = faster).");
            this.facilityPlacementAttemptsPerPieceType = builder.defineInRange("facility.placementAttemptsPerPieceType", 8, 1, 256);
        }

        public Stream<RegistryElementPredicate<Block>> getBlacklistedCoverBlocks() {
            return this.blacklistCoverBlocks.get().stream().map(s -> RegistryElementPredicate.parseString(BuiltInRegistries.BLOCK, s));
        }

        public Stream<RegistryElementPredicate<Block>> getWhitelistedCoverBlocks() {
            return this.whitelistCoverBlocks.get().stream().map(s -> RegistryElementPredicate.parseString(BuiltInRegistries.BLOCK, s));
        }

        public boolean canBlockBeCovered(Block block) {
            if (!this.whitelistCoverBlocks.get().isEmpty() && this.getWhitelistedCoverBlocks().anyMatch(pred -> pred.test(block))) {
                return true;
            } else {
                return !this.blacklistCoverBlocks.get().isEmpty() && this.getBlacklistedCoverBlocks().anyMatch(pred -> pred.test(block))
                    ? false
                    : !this.blacklistCoverBlocks.get().isEmpty() || this.whitelistCoverBlocks.get().isEmpty();
            }
        }
    }
}
