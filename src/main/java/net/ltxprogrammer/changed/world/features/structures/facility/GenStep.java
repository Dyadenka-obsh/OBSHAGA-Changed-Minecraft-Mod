package net.ltxprogrammer.changed.world.features.structures.facility;

import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public record GenStep(StructureBlockInfo blockInfo, WeightedRandomList<WeightedPieceNeighborSupplier> validTypes) {
   public Zone getZone() {
      return this.blockInfo.nbt() != null && this.blockInfo.nbt().contains("zone")
         ? ChangedRegistry.FACILITY_ZONES.getValue(TagUtil.getResourceLocation(this.blockInfo.nbt(), "zone"))
         : null;
   }
}
