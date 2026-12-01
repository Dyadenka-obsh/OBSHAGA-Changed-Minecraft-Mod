package net.ltxprogrammer.changed.mixin.compatibility;

import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Set;
import net.ltxprogrammer.changed.extension.MixinDependencies;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class ChangedMixinPlugin implements IMixinConfigPlugin {
   private static boolean isModPresent(String modId) {
      return FMLLoader.getLoadingModList().getModFileById(modId) != null;
   }

   private static boolean conditionSatisfied(String modIdCondition) {
      return modIdCondition.startsWith("!") ? !isModPresent(modIdCondition.substring(1)) : isModPresent(modIdCondition);
   }

   @Override
   public void onLoad(String mixinPackage) {
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      Multimap<String, String> dependencies = MixinDependencies.MULTIMAP;
      return dependencies.get(mixinClassName).stream().allMatch(ChangedMixinPlugin::conditionSatisfied);
   }

   @Override
   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   @Override
   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
