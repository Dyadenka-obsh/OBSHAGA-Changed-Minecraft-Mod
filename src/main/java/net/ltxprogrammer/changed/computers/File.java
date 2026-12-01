package net.ltxprogrammer.changed.computers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;

public class File {
   public static final Codec<File> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(File.Type.CODEC.fieldOf("t").forGetter(f -> f.type), Codec.STRING.fieldOf("c").forGetter(f -> f.content))
            .apply(instance, File::new)
   );
   public final File.Type type;
   public final String content;

   public File(File.Type type, String content) {
      this.type = type;
      this.content = content;
   }

   public File(CompoundTag tag) {
      this.type = File.Type.valueOf(tag.getString("t"));
      this.content = tag.getString("c");
   }

   public void saveTo(CompoundTag tag) {
      tag.putString("t", this.type.name());
      tag.putString("c", this.content);
   }

   public CompoundTag save() {
      CompoundTag t = new CompoundTag();
      this.saveTo(t);
      return t;
   }

   public static enum Type {
      DATA("dat"),
      TEXT("txt"),
      PICTURE("png"),
      RECIPE("rcp");

      public final String extension;
      public static Codec<File.Type> CODEC = Codec.STRING.xmap(File.Type::valueOf, Enum::name);

      private Type(String extension) {
         this.extension = extension;
      }
   }
}
