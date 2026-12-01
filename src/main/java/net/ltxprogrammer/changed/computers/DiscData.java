package net.ltxprogrammer.changed.computers;

import java.nio.file.Path;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

public class DiscData {
   protected String name;
   protected Folder rootFolder;

   public DiscData() {
      this.name = "New Disk";
      this.rootFolder = new Folder();
   }

   public DiscData(CompoundTag tag) {
      this.name = tag.getString("n");
      this.rootFolder = new Folder(tag.getCompound("r"));
   }

   @NotNull
   public static String getName(@Nullable CompoundTag tag) {
      return tag != null ? tag.getString("n") : "";
   }

   @Nullable
   public File getFile(Path path) {
      return this.rootFolder.getFile(path);
   }

   public Optional<File> getFileSafe(Path path) {
      return Optional.ofNullable(this.rootFolder.getFile(path));
   }

   @Nullable
   public Folder getFolder(Path path) {
      return this.rootFolder.getFolder(path);
   }

   public Optional<Folder> getFolderSafe(Path path) {
      return Optional.ofNullable(this.rootFolder.getFolder(path));
   }
}
