package net.ltxprogrammer.changed.data;

import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class DeferredModelLayerLocation implements Supplier<ModelLayerLocation> {
   public final ResourceLocation model;
   public final String layer;

   public DeferredModelLayerLocation(ResourceLocation p_171121_, String p_171122_) {
      this.model = p_171121_;
      this.layer = p_171122_;
   }

   public static DeferredModelLayerLocation main(ResourceLocation model) {
      return new DeferredModelLayerLocation(model, "main");
   }

   public ResourceLocation getModel() {
      return this.model;
   }

   public String getLayer() {
      return this.layer;
   }

   @Override
   public boolean equals(Object p_171126_) {
      if (this == p_171126_) {
         return true;
      } else {
         return !(p_171126_ instanceof DeferredModelLayerLocation modellayerlocation)
            ? false
            : this.model.equals(modellayerlocation.model) && this.layer.equals(modellayerlocation.layer);
      }
   }

   @Override
   public int hashCode() {
      int i = this.model.hashCode();
      return 31 * i + this.layer.hashCode();
   }

   @Override
   public String toString() {
      return this.model + "#" + this.layer;
   }

   public ModelLayerLocation get() {
      return new ModelLayerLocation(this.model, this.layer);
   }
}
