package net.ltxprogrammer.changed.mixin.gui;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SplashManager.class})
public abstract class SplashManagerMixin extends SimplePreparableReloadListener<List<String>> {
   @Unique
   private static final ResourceLocation CHANGED_SPLASHES_LOCATION = Changed.modResource("texts/splashes.txt");

   @Inject(
      method = {"prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/List;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   protected void prepare(ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfoReturnable<List<String>> callback) {
      List<String> newList = new ArrayList<>((Collection<? extends String>)callback.getReturnValue());

      try (BufferedReader bufferedreader = Minecraft.getInstance().getResourceManager().openAsReader(CHANGED_SPLASHES_LOCATION)) {
         bufferedreader.lines().map(String::trim).forEach(newList::add);
      } catch (IOException var10) {
      }

      callback.setReturnValue(newList);
   }
}
