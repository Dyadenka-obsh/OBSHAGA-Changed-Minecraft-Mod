package net.ltxprogrammer.changed.item;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface SpecializedAnimations {
    Map<Item, SpecializedAnimations.AnimationHandler> ANIMATION_CACHE = new HashMap<>();

    @Nullable
    SpecializedAnimations.AnimationHandler getAnimationHandler();

    default boolean triggerItemUseEffects(LivingEntity entity, ItemStack itemStack, int particleCount) {
        return false;
    }

    abstract class AnimationHandler {
        public final Item item;

        public AnimationHandler(Item item) {
            this.item = item;
        }

        public void setupIdleAnimation(
            ItemStack itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext entity, SpecializedAnimations.AnimationHandler.UpperModelContext model
        ) {
        }

        public void setupUsingAnimation(
            ItemStack itemStack,
            SpecializedAnimations.AnimationHandler.EntityStateContext entity,
            SpecializedAnimations.AnimationHandler.UpperModelContext model,
            HumanoidArm arm,
            float progress
        ) {
        }

        public boolean changesFirstPersonAnimation() {
            return false;
        }

        public void setupFirstPersonUseAnimation(
            ItemStack itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext entity, HumanoidArm arm, PoseStack pose, float progress
        ) {
        }

        public void setupAttackAnimation(
            ItemStack itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext entity, SpecializedAnimations.AnimationHandler.UpperModelContext model
        ) {
            ModelPart modelPart = model.getArm(entity.getAttackArm());
            model.setupBasicBodyTwitch(entity);
            float f = 1.0F - entity.attackTime;
            f *= f;
            f *= f;
            f = 1.0F - f;
            float f1 = Mth.sin(f * (float) Math.PI);
            float f2 = Mth.sin(entity.attackTime * (float) Math.PI) * -(model.head.xRot - 0.7F) * 0.75F;
            modelPart.xRot -= f1 * 1.2F + f2;
            modelPart.yRot += model.body.yRot * 2.0F;
            modelPart.zRot += Mth.sin(entity.attackTime * (float) Math.PI) * -0.4F;
        }

        public final boolean setupAnimation(
            ItemStack itemStack,
            SpecializedAnimations.AnimationHandler.EntityStateContext entity,
            SpecializedAnimations.AnimationHandler.UpperModelContext model,
            InteractionHand hand
        ) {
            if (this.wantBothHands(itemStack) && !entity.fullEquippedItem(this.item)) {
                return false;
            } else {
                if (entity.attackTime > 0.0F) {
                    this.setupAttackAnimation(itemStack, entity, model);
                } else if (entity.livingEntity.isUsingItem() && entity.livingEntity.getUsedItemHand() == hand) {
                    this.setupUsingAnimation(
                        itemStack,
                        entity,
                        model,
                        hand == InteractionHand.MAIN_HAND ? entity.livingEntity.getMainArm() : entity.livingEntity.getMainArm().getOpposite(),
                        1.0F - (entity.livingEntity.getUseItemRemainingTicks() - entity.partialTicks + 1.0F)
                            / (float) entity.livingEntity.getUseItem().getUseDuration(entity.livingEntity)
                    );
                } else {
                    this.setupIdleAnimation(itemStack, entity, model);
                }

                return true;
            }
        }

        public final void adjustGrip(ItemStack itemStack, LivingEntity entity, ItemDisplayContext type, PoseStack pose) {
            this.adjustGrip(itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext.simpleOf(entity), type, pose);
        }

        public void adjustGrip(ItemStack itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext entity, ItemDisplayContext type, PoseStack pose) {
        }

        public boolean wantBothHands(ItemStack itemStack) {
            return false;
        }

        public abstract static class EntityStateContext {
            public final LivingEntity livingEntity;
            public final float attackTime;
            public final float partialTicks;

            protected EntityStateContext(LivingEntity livingEntity, float attackTime, float partialTicks) {
                this.livingEntity = livingEntity;
                this.attackTime = attackTime;
                this.partialTicks = partialTicks;
            }

            public abstract HumanoidArm getAttackArm();

            public boolean fullEquippedItem(Item item) {
                return this.livingEntity.getItemInHand(InteractionHand.MAIN_HAND).is(item)
                    && this.livingEntity.getItemInHand(InteractionHand.OFF_HAND).isEmpty();
            }

            public boolean isUsing(ItemStack itemStack) {
                return this.livingEntity.isUsingItem() && this.livingEntity.getUseItem() == itemStack;
            }

            public static SpecializedAnimations.AnimationHandler.EntityStateContext simpleOf(LivingEntity livingEntity) {
                return new SpecializedAnimations.AnimationHandler.EntityStateContext.SimpleEntityState(livingEntity);
            }

            public static SpecializedAnimations.AnimationHandler.EntityStateContext simpleOf(LivingEntity livingEntity, float partialTicks) {
                return new SpecializedAnimations.AnimationHandler.EntityStateContext.SimpleEntityState(livingEntity, partialTicks);
            }

            public static class SimpleEntityState extends SpecializedAnimations.AnimationHandler.EntityStateContext {
                protected SimpleEntityState(LivingEntity livingEntity) {
                    super(livingEntity, livingEntity.getAttackAnim(0.5F), 0.5F);
                }

                protected SimpleEntityState(LivingEntity livingEntity, float partialTicks) {
                    super(livingEntity, livingEntity.getAttackAnim(partialTicks), partialTicks);
                }

                @Override
                public HumanoidArm getAttackArm() {
                    return HumanoidArm.RIGHT;
                }
            }
        }

        public abstract static class UpperModelContext {
            public final ModelPart leftArm;
            public final ModelPart rightArm;
            public final ModelPart body;
            public final ModelPart head;

            protected UpperModelContext(ModelPart leftArm, ModelPart rightArm, ModelPart body, ModelPart head) {
                this.leftArm = leftArm;
                this.rightArm = rightArm;
                this.body = body;
                this.head = head;
            }

            public abstract ModelPart getArm(HumanoidArm arm);

            public ModelPart getMainArm(SpecializedAnimations.AnimationHandler.EntityStateContext entity) {
                return this.getArm(entity.livingEntity.getMainArm());
            }

            public ModelPart getOffhandArm(SpecializedAnimations.AnimationHandler.EntityStateContext entity) {
                return this.getArm(entity.livingEntity.getMainArm().getOpposite());
            }

            public final void setupBasicBodyTwitch(SpecializedAnimations.AnimationHandler.EntityStateContext entity) {
                this.body.yRot = Mth.sin(Mth.sqrt(entity.attackTime) * (float) (Math.PI * 2)) * 0.2F;
                if (entity.getAttackArm() == HumanoidArm.LEFT) {
                    this.body.yRot *= -1.0F;
                }

                this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F;
                this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F;
                this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F;
                this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F;
                this.rightArm.yRot += this.body.yRot;
                this.leftArm.yRot += this.body.yRot;
                this.leftArm.xRot += this.body.yRot;
            }

            public final void pointArmAt(HumanoidArm humanoidArm, Vec3 facing, float lerp) {
                ModelPart arm = this.getArm(humanoidArm);
                facing = facing.normalize();
                float altitude = (float) Math.asin(-facing.y);
                float azimuth = (float) Math.asin(facing.x / Math.cos(altitude));
                arm.xRot = Mth.lerp(lerp, arm.xRot, altitude - (float) (Math.PI / 2));
                arm.yRot = Mth.lerp(lerp, arm.yRot, azimuth);
            }
        }
    }
}
