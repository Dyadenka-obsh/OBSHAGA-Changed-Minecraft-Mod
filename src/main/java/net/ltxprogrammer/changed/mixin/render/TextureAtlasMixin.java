package net.ltxprogrammer.changed.mixin.render;

import java.util.Map;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.client.TextureAtlasExtender;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({TextureAtlas.class})
public abstract class TextureAtlasMixin implements TextureAtlasExtender {
   @Shadow
   @Final
   private Map<ResourceLocation, TextureAtlasSprite> texturesByName;
   @Shadow
   private int width;
   @Shadow
   private int height;

   @Override
   public Stream<TextureAtlasSprite> getSprites() {
      return this.texturesByName.values().stream();
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }
}
