package net.ltxprogrammer.changed.world.data;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.debugger.FacilityAddPiecesPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;

public class ChangedGameData {
   private final ServerLevel attachedLevel;
   private final Set<File> badFiles = new HashSet<>();
   public final List<ActiveFacilityInstance> facilities = new ObjectArrayList(2);
   boolean debugFacilitiesEnabledO = false;

   public ChangedGameData(ServerLevel attachedLevel) {
      this.attachedLevel = attachedLevel;
   }

   private static boolean isGzip(PushbackInputStream stream) throws IOException {
      byte[] abyte = new byte[2];
      boolean flag = false;
      int i = stream.read(abyte, 0, 2);
      if (i == 2) {
         int j = (abyte[1] & 255) << 8 | abyte[0] & 255;
         if (j == 35615) {
            flag = true;
         }
      }

      if (i != 0) {
         stream.unread(abyte, 0, i);
      }

      return flag;
   }

   public static CompoundTag loadTagFromDisk(File file) {
      try {
         CompoundTag compoundtag;
         try (
            FileInputStream fileinputstream = new FileInputStream(file);
            PushbackInputStream pushbackinputstream = new PushbackInputStream(fileinputstream, 2);
         ) {
            if (isGzip(pushbackinputstream)) {
               compoundtag = NbtIo.readCompressed(pushbackinputstream, NbtAccounter.unlimitedHeap());
            } else {
               try (DataInputStream datainputstream = new DataInputStream(pushbackinputstream)) {
                  compoundtag = NbtIo.read(datainputstream);
               }
            }

            int i = NbtUtils.getDataVersion(compoundtag, 1343);
            // TODO(stage-7/8): apply Changed.dataFixer.updateCompoundTag(DataFixTypes.SAVED_DATA, compoundtag) once ChangedDataFixer is wired.
         }

         return compoundtag;
      } catch (IOException var13) {
         throw new RuntimeException(var13);
      }
   }

   public static void saveTagToDisk(File file, Tag tag) {
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.put("data", tag);
      file.getParentFile().mkdirs();

      try {
         NbtIo.writeCompressed(compoundTag, file.toPath());
      } catch (IOException var4) {
         Changed.LOGGER.error("Could not save data", var4);
      }
   }

   public void saveOrUnloadFeatures() {
      for (int i = 0; i < this.facilities.size(); i++) {
         ActiveFacilityInstance facility = this.facilities.get(i);
         ActiveFacilityInstance.Header header = facility.getHeader();
         if (!header.shouldBeLoaded(this.attachedLevel.getChunkSource())) {
            facility.saveToFile(this.attachedLevel.getDataStorage(), ChangedGameData::saveTagToDisk);
            this.facilities.remove(facility);
            i--;
         } else if (facility.isDirty()) {
            facility.saveToFile(this.attachedLevel.getDataStorage(), ChangedGameData::saveTagToDisk);
         }
      }
   }

   protected void trackFacility(ActiveFacilityInstance facilityInstance) {
      this.facilities.add(facilityInstance);
      if ((Boolean)Changed.config.server.debugFacilitiesEnabled.get()) {
         this.broadcastFacilityDebug(facilityInstance);
      }
   }

   private void broadcastFacilityDebug(ActiveFacilityInstance facilityInstance) {
      ChangedPackets.sendToAllPlayers(new FacilityAddPiecesPayload(this.attachedLevel, facilityInstance.getPieceGenerationInfos()).wrap());
   }

   public void trackNewFacility(ActiveFacilityInstance facilityInstance) {
      this.trackFacility(facilityInstance);
      facilityInstance.saveToFile(this.attachedLevel.getDataStorage(), ChangedGameData::saveTagToDisk);
   }

   public void loadFeatures() {
      ActiveFacilityInstance.discoverInstances(this.attachedLevel.getDataStorage())
         .filter(
            file -> {
               String resourceName = file.getName().replace(".dat", "");
               return this.facilities
                  .stream()
                  .map(ActiveFacilityInstance::getHeader)
                  .map(ActiveFacilityInstance.Header::getResourceName)
                  .noneMatch(resourceName::equals);
            }
         )
         .filter(file -> !this.badFiles.contains(file))
         .map(file -> {
            ActiveFacilityInstance.Header header = new ActiveFacilityInstance.Header();
            if (!header.readInfoFromName(file.getName())) {
               return null;
            } else {
               return !header.shouldBeLoaded(this.attachedLevel.getChunkSource()) ? null : Pair.of(file, header);
            }
         })
         .filter(Objects::nonNull)
         .map(
            pair -> {
               try {
                  ActiveFacilityInstance facility = ActiveFacilityInstance.CODEC
                     .parse(NbtOps.INSTANCE, loadTagFromDisk(pair.getFirst()).get("data"))
                     .getOrThrow();
                  facility.setHeader((ActiveFacilityInstance.Header)pair.getSecond());
                  return facility;
               } catch (Exception var3) {
                  Changed.LOGGER.error("Failed to load facility from disk", var3);
                  this.badFiles.add((File)pair.getFirst());
                  return null;
               }
            }
         )
         .filter(Objects::nonNull)
         .forEach(this::trackFacility);
   }

   public void tick(BooleanSupplier hasTimeSupplier) {
      if (!this.debugFacilitiesEnabledO && (Boolean)Changed.config.server.debugFacilitiesEnabled.get()) {
         this.facilities.forEach(this::broadcastFacilityDebug);
      }

      this.debugFacilitiesEnabledO = (Boolean)Changed.config.server.debugFacilitiesEnabled.get();
      this.saveOrUnloadFeatures();
      this.loadFeatures();
      this.facilities.forEach(facility -> facility.tick(this.attachedLevel));
   }
}
