package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public interface SkinManagerExtender {
   Optional<NativeImage> getSkinImage(ResourceLocation var1);
}
