package net.ltxprogrammer.changed.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.block.Pillow;
import net.ltxprogrammer.changed.block.entity.PillowBlockEntity;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChangedBlockEntityWithoutLevelRenderer extends BlockEntityWithoutLevelRenderer {
   private final Cacheable<PillowBlockEntity> pillow = Cacheable.of(
      () -> new PillowBlockEntity(BlockPos.ZERO, ChangedBlocks.PILLOWS.get(DyeColor.WHITE).get().defaultBlockState())
   );
   private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;

   public ChangedBlockEntityWithoutLevelRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
      super(dispatcher, modelSet);
      this.blockEntityRenderDispatcher = dispatcher;
   }

   public void renderByItem(
      ItemStack itemStack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      super.renderByItem(itemStack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
      Item item = itemStack.getItem();
      if (item instanceof BlockItem) {
         Block block = ((BlockItem)item).getBlock();
         BlockState blockstate = block.defaultBlockState();
         if (!(block instanceof Pillow pillowBlock)) {
            return;
         }

         this.pillow.get().setColor(pillowBlock.getColor());
         BlockEntity blockentity = this.pillow.get();
         this.blockEntityRenderDispatcher.renderItem(blockentity, poseStack, bufferSource, packedLight, packedOverlay);
      }
   }
}
