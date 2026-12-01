package net.ltxprogrammer.changed.client.renderer.accessory;

import java.util.Optional;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public interface TransitionalAccessory {
   Optional<HumanoidModel<?>> getBeforeModel(AccessorySlotContext<?> var1, RenderLayerParent<?, ?> var2);

   Stream<AdvancedHumanoidModel<?>> getAfterModels(AccessorySlotContext<?> var1, RenderLayerParent<?, ?> var2);

   Optional<ResourceLocation> getModelTexture(AccessorySlotContext<?> var1);
}
