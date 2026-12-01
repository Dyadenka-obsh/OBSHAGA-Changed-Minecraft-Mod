package net.ltxprogrammer.changed.client;

import java.util.stream.Stream;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface TextureAtlasExtender {
   Stream<TextureAtlasSprite> getSprites();

   int getWidth();

   int getHeight();
}
