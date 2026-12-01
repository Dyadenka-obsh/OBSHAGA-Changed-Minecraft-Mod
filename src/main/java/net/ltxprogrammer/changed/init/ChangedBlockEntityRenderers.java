package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.client.renderer.blockentity.LatexContainerRenderer;
import net.ltxprogrammer.changed.client.renderer.blockentity.PillowRenderer;
import net.ltxprogrammer.changed.client.renderer.blockentity.StasisChamberRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public class ChangedBlockEntityRenderers {
   @SubscribeEvent
   public static void registerBlockEntityRenderers(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         BlockEntityRenderers.register((BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get(), StasisChamberRenderer::new);
         BlockEntityRenderers.register((BlockEntityType)ChangedBlockEntities.LATEX_CONTAINER.get(), LatexContainerRenderer::new);
         BlockEntityRenderers.register((BlockEntityType)ChangedBlockEntities.PILLOW.get(), PillowRenderer::new);
      });
   }
}
