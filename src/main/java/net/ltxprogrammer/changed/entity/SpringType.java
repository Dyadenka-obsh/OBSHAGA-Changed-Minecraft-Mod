package net.ltxprogrammer.changed.entity;

import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;

public enum SpringType implements IExtensibleEnum {
    LIGHT_WEAK(0.8F, 0.6F),
    LIGHT_NORMAL(0.8F, 0.8F),
    LIGHT_STRONG(0.8F, 0.95F),
    MODERATE_WEAK(0.5F, 0.6F),
    MODERATE_NORMAL(0.5F, 0.8F),
    MODERATE_STRONG(0.5F, 0.95F),
    HEAVY_WEAK(0.2F, 0.6F),
    HEAVY_NORMAL(0.2F, 0.8F),
    HEAVY_STRONG(0.2F, 0.95F);

    private final float weight;
    private final float strength;
    private final float dampening;
    private static final float VELOCITY_DAMPENING = 0.95F;
    private static final float SPRING_DAMPENING = 0.85F;

    SpringType(float weight, float strength) {
        this(weight, strength, 0.85F);
    }

    SpringType(float weight, float strength, float dampening) {
        this.weight = weight;
        this.strength = strength;
        this.dampening = dampening;
    }

    public float simulateVelocity(float velocity, float deltaVelocity, float spring) {
        velocity *= VELOCITY_DAMPENING;
        velocity += deltaVelocity;
        velocity = Mth.clamp(velocity, -1.0F, 1.0F);
        return velocity - spring * this.strength;
    }

    public float simulateSpring(float velocity, float spring) {
        spring += velocity * this.weight;
        return spring * this.dampening;
    }

    public enum Direction implements Function<LivingEntity, Float>, IExtensibleEnum {
        VERTICAL(entity -> {
            float vertVelocity = entity.onGround() ? 0.0F : (float) entity.getDeltaMovement().y;
            if (entity instanceof ChangedEntity changedEntity) {
                vertVelocity += changedEntity.getVerticalSpringOffset();
            }
            return vertVelocity;
        }),
        FORWARDS(entity -> {
            float f1 = -entity.yBodyRot * (float) (Math.PI / 180.0);
            Vec3 facingForwards = new Vec3(Mth.sin(f1), 0.0, Mth.cos(f1));
            float horiVelocity = (float) facingForwards.dot(entity.getDeltaMovement());
            if (entity instanceof ChangedEntity changedEntity) {
                horiVelocity += changedEntity.getHorizontalSpringOffset();
            }
            return horiVelocity;
        });

        private final Function<LivingEntity, Float> fn;

        Direction(Function<LivingEntity, Float> fn) {
            this.fn = fn;
        }

        @Override
        public Float apply(LivingEntity livingEntity) {
            return this.fn.apply(livingEntity);
        }
    }

    public static class Simulator {
        private float velocity = 0.0F;
        private float springO = 0.0F;
        private float spring = 0.0F;
        private final SpringType springType;

        public Simulator(SpringType springType) {
            this.springType = springType;
        }

        public float getSpring(float partialTicks) {
            return Mth.lerp(partialTicks, this.springO, this.spring);
        }

        public void tick(float deltaVelocity) {
            this.springO = this.spring;
            this.velocity = this.springType.simulateVelocity(this.velocity, deltaVelocity, this.spring);
            this.spring = this.springType.simulateSpring(this.velocity, this.spring);
        }
    }
}
