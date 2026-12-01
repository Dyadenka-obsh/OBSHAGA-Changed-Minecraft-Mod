package net.ltxprogrammer.changed.computers;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;

public class Folder {
   public Map<String, Folder> folders = new HashMap<>();
   public Map<String, File> files = new HashMap<>();

   public Folder() {
   }

   public Folder(Map<String, Folder> folders, Map<String, File> files) {
      this.folders.putAll(folders);
      this.files.putAll(files);
   }

   public Folder(CompoundTag tag) {
      tag.getAllKeys().forEach(key -> {
         CompoundTag instance = tag.getCompound(key);
         if (instance.contains("//folders")) {
            this.folders.put(key, new Folder(instance.getCompound("//folders")));
         } else {
            this.files.put(key, new File(instance));
         }
      });
   }

   @Nullable
   public File getFile(Path path) {
      Iterator<Path> it = path.iterator();
      if (!it.hasNext()) {
         return null;
      } else {
         Path p = it.next();
         String rep = p.toString();
         if (this.files.containsKey(rep)) {
            return this.files.get(rep);
         } else {
            return this.folders.containsKey(rep) ? this.folders.get(rep).getFile(path.relativize(p)) : null;
         }
      }
   }

   @Nullable
   public Folder getFolder(Path path) {
      Iterator<Path> it = path.iterator();
      if (!it.hasNext()) {
         return this;
      } else {
         Path p = it.next();
         String rep = p.toString();
         return this.folders.containsKey(rep) ? this.folders.get(rep).getFolder(path.relativize(p)) : null;
      }
   }
}
