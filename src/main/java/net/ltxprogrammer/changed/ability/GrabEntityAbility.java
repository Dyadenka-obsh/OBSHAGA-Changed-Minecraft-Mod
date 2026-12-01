package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class GrabEntityAbility extends AbstractAbility<GrabEntityAbilityInstance> {
    private static final Collection<Component> DESCRIPTION = Collections.singleton(Component.translatable("ability.changed.grab_entity.desc"));

    public GrabEntityAbility() {
        super(GrabEntityAbilityInstance::new);
    }

    public static boolean isEntityNoControl(Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(livingEntity, ChangedAbilities.GRAB_ENTITY_ABILITY.get());
            if (ability != null && ability.grabbedHasControl) {
                return false;
            }
        }

        if (entity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
            GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(ext.getGrabbedBy(), ChangedAbilities.GRAB_ENTITY_ABILITY.get());
            return ability != null && !ability.grabbedHasControl;
        }

        return false;
    }

    @Nullable
    public static IAbstractChangedEntity getGrabber(LivingEntity grabbed) {
        return grabbed instanceof LivingEntityDataExtension ext ? IAbstractChangedEntity.forEither(ext.getGrabbedBy()) : null;
    }

    public static Optional<IAbstractChangedEntity> getGrabberSafe(LivingEntity grabbed) {
        return grabbed instanceof LivingEntityDataExtension ext ? Optional.ofNullable(IAbstractChangedEntity.forEither(ext.getGrabbedBy())) : Optional.empty();
    }

    @NotNull
    public static LivingEntity getControllingEntity(LivingEntity livingEntity) {
        Optional<LivingEntity> grabbedByEntity = getGrabberSafe(livingEntity)
            .flatMap(changedEntity -> changedEntity.getAbilityInstanceSafe(ChangedAbilities.GRAB_ENTITY_ABILITY.get()))
            .map(ability -> ability.grabbedHasControl ? livingEntity : ability.entity.getEntity());
        return grabbedByEntity.orElseGet(() -> AbstractAbility.getAbilityInstanceSafe(livingEntity, ChangedAbilities.GRAB_ENTITY_ABILITY.get())
            .map(ability -> ability.grabbedHasControl ? ability.grabbedEntity : livingEntity)
            .orElse(livingEntity));
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return DESCRIPTION;
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        return 160;
    }

    @Override
    public boolean shouldApplyCoolDown(IAbstractChangedEntity entity) {
        return false;
    }
}
