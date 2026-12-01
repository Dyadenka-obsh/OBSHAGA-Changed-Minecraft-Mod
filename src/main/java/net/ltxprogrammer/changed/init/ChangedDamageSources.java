package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ChangedDamageSources {
    public static final ChangedDamageSources.DamageTypeHolder TRANSFUR = holder("transfur");
    public static final ChangedDamageSources.DamageTypeHolder ABSORB = holder("absorb");
    public static final ChangedDamageSources.DamageTypeHolder BLOODLOSS = holder("bloodloss");
    public static final ChangedDamageSources.DamageTypeHolder ELECTROCUTION = holder("electrocution");
    public static final ChangedDamageSources.DamageTypeHolder WHITE_LATEX = holder("white_latex");
    public static final ChangedDamageSources.DamageTypeHolder LATEX_FLUID = holder("latex_fluid");
    public static final ChangedDamageSources.DamageTypeHolder PALE = holder("pale");
    public static final ChangedDamageSources.DamageTypeHolder FAN = holder("fan");
    public static final ChangedDamageSources.DamageTypeHolder HEART_ATTACK = holder("heart_attack");
    public static final ChangedDamageSources.DamageTypeHolder GRAB_ESCAPE = holder("grab_escape");

    private static ChangedDamageSources.DamageTypeHolder holder(String name) {
        return new ChangedDamageSources.DamageTypeHolder(ResourceKey.create(Registries.DAMAGE_TYPE, Changed.modResource(name)));
    }

    public static DamageSource entityTransfur(RegistryAccess access, LivingEntity source) {
        return TRANSFUR.source(access, source);
    }

    public static DamageSource entityAbsorb(RegistryAccess access, LivingEntity source) {
        return ABSORB.source(access, source);
    }

    public static DamageSource entityTransfur(RegistryAccess access, IAbstractChangedEntity source) {
        return TRANSFUR.source(access, source.getEntity());
    }

    public static DamageSource entityAbsorb(RegistryAccess access, IAbstractChangedEntity source) {
        return ABSORB.source(access, source.getEntity());
    }

    public record DamageTypeHolder(ResourceKey<DamageType> key) {
        public DamageSource source(RegistryAccess access) {
            Holder<DamageType> type = access.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(this.key);
            return new DamageSource(type);
        }

        public DamageSource source(RegistryAccess access, Entity sourceEntity) {
            Holder<DamageType> type = access.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(this.key);
            return new DamageSource(type, sourceEntity);
        }
    }
}
