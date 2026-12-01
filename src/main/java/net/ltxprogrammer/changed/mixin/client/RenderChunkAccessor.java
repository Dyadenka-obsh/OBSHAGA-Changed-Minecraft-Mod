package net.ltxprogrammer.changed.mixin.client;

import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderChunk.class)
public interface RenderChunkAccessor {
   @Accessor("wrapped")
   LevelChunk getWrapped();
}
