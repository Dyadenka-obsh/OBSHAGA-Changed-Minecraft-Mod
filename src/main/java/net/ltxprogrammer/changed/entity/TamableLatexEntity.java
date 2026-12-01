package net.ltxprogrammer.changed.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;

public interface TamableLatexEntity extends OwnableEntity {
    boolean isFollowingOwner();

    void setFollowOwner(boolean var1);

    default boolean isTame() {
        return this.getOwner() != null;
    }

    default boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast) {
            return false;
        }
        if (target instanceof TamableLatexEntity tamable) {
            return !tamable.isTame() || tamable.getOwner() != owner;
        }
        if (target instanceof Player && owner instanceof Player ownerPlayer && !ownerPlayer.canHarmPlayer((Player) target)) {
            return false;
        }
        if (target instanceof AbstractHorse horse && horse.isTamed()) {
            return false;
        }
        return !(target instanceof TamableAnimal tamableAnimal) || !tamableAnimal.isTame();
    }
}
