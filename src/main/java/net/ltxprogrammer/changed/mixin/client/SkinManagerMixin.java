package net.ltxprogrammer.changed.mixin.client;

import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.client.SkinManagerExtender;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SkinManager.class})
public abstract class SkinManagerMixin implements SkinManagerExtender {
   @Unique
   private File changed$skinsDirectory;

   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void captureSkinsDirectory(
      TextureManager textureManager, Path skinsDirectory, MinecraftSessionService sessionService, Executor executor, CallbackInfo ci
   ) {
      this.changed$skinsDirectory = skinsDirectory.toFile();
   }

   @Override
   public Optional<NativeImage> getSkinImage(ResourceLocation name) {
      if (!name.getNamespace().equals("minecraft")) {
         return Optional.empty();
      } else if (!name.getPath().startsWith("skins/") || this.changed$skinsDirectory == null) {
         return Optional.empty();
      } else {
         String hashString = name.getPath().substring(6);
         File parentDir = new File(this.changed$skinsDirectory, hashString.length() > 2 ? hashString.substring(0, 2) : "xx");
         File imageFile = new File(parentDir, hashString);
         FileInputStream content = null;
         NativeImage image = null;

         try {
            content = new FileInputStream(imageFile);
            image = NativeImage.read(content);
         } catch (Exception var16) {
         } finally {
            try {
               if (content != null) {
                  content.close();
               }
            } catch (Exception var15) {
            }
         }

         return Optional.ofNullable(image);
      }
   }
}
