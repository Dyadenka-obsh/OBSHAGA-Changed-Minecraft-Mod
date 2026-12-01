package net.ltxprogrammer.changed.block.entity;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.minecraft.world.entity.LivingEntity;

public interface SeatableBlockEntity {
    @Nullable
    SeatEntity getEntityHolder();

    void setEntityHolder(@Nullable SeatEntity seat);

    @Nullable
    default LivingEntity getSeatedEntity() {
        SeatEntity holder = this.getEntityHolder();
        if (holder != null && holder.getFirstPassenger() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }
}
