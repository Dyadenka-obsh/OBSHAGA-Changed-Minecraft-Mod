package net.ltxprogrammer.changed.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.fluid.Gas;
import net.minecraft.world.entity.LivingEntity;

public interface LivingEntityDataExtension {
    int getNoControlTicks();

    void setNoControlTicks(int ticks);

    int getInvertControlTicks();

    void setInvertControlTicks(int ticks);

    @Nullable
    LivingEntity getGrabbedBy();

    void setGrabbedBy(@Nullable LivingEntity grabber);

    <T extends Gas> Optional<T> isEyeInGas(Class<T> gasClass);

    void do_hurtCurrentlyUsedShield(float damage);

    void do_blockUsingShield(LivingEntity attacker);

    Optional<AccessorySlots> getAccessorySlots();
}
