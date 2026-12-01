package net.ltxprogrammer.changed.mixin.network;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Optional;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.LatexCoverHitResult;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({FriendlyByteBuf.class})
public abstract class FriendlyByteBufMixin {
   @Unique
   private static final ResourceLocation EXTENDED_HIT_RESULT = Changed.modResource("latex_cover_hit_result");

   @Shadow
   public abstract <T> void writeOptional(Optional<T> var1, StreamEncoder<? super FriendlyByteBuf, T> var2);

   @Shadow
   public abstract <T> Optional<T> readOptional(StreamDecoder<? super FriendlyByteBuf, T> var1);

   @WrapMethod(
      method = {"writeBlockHitResult"}
   )
   public void writeExtendedHitResult(BlockHitResult hitResult, Operation<Void> original) {
      original.call(new Object[]{hitResult});
      this.writeOptional(
         hitResult instanceof LatexCoverHitResult coverHitResult ? Optional.of(coverHitResult) : Optional.empty(),
         (buffer, coverHitResultx) -> buffer.writeResourceLocation(EXTENDED_HIT_RESULT)
      );
   }

   @WrapMethod(
      method = {"readBlockHitResult"}
   )
   public BlockHitResult readExtendedHitResult(Operation<BlockHitResult> original) {
      BlockHitResult hitResult = (BlockHitResult)original.call(new Object[0]);
      return this.<BlockHitResult>readOptional(buffer -> buffer.readResourceLocation().equals(EXTENDED_HIT_RESULT) ? LatexCoverHitResult.wrap(hitResult) : hitResult)
         .orElse(hitResult);
   }
}
