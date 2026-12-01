package net.ltxprogrammer.changed.item;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.IRobotCharger;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.robot.AbstractRobot;
import net.ltxprogrammer.changed.entity.robot.ChargerType;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.network.chat.HoverEvent.ItemStackInfo;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ExoskeletonItem<T extends AbstractRobot> extends PlaceableEntity<T> implements AccessoryItem, ExtendedItemProperties {
    public static final int CHARGE_IN_SECONDS = 720;
    public static final int CHARGE_LOW_WARNING = 540;
    public static final int CHARGE_CRITICAL_WARNING = 660;
    public static final int EXOSKELETON_EQUIP_DELAY = 30;
    protected static final Component EXOSKELETON_BATTERY_LOW = Component.translatable("changed.exoskeleton.battery_low");
    protected static final Component EXOSKELETON_BATTERY_CRITICAL = Component.translatable("changed.exoskeleton.battery_critical");
    private static final double ATTACK_RANGE = 1.0;

    public static ItemAttributeModifiers createDefaultModifiers() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Changed.modResource("mech_attack_damage"), 2.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Changed.modResource("mech_attack_speed"), -1.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
            .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(Changed.modResource("mech_movement_speed"), 0.2, Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
            .add(Attributes.ARMOR, new AttributeModifier(Changed.modResource("mech_armor"), 20.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
            .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(Changed.modResource("mech_knockback"), 2.0, Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.CHEST)
            .add(ChangedAttributes.JUMP_STRENGTH, new AttributeModifier(Changed.modResource("mech_jump"), 0.25, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
            .add(ChangedAttributes.FALL_RESISTANCE, new AttributeModifier(Changed.modResource("mech_fall"), 2.5, Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
            .build();
    }

    public ExoskeletonItem(Properties builder, Supplier<EntityType<T>> entityType) {
        super(builder.durability(720).attributes(createDefaultModifiers()), entityType);
        DispenserBlock.registerBehavior(this, AccessoryItem.DISPENSE_ITEM_BEHAVIOR);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.THORNS) || enchantment.is(Enchantments.PROTECTION) || enchantment.is(Enchantments.FEATHER_FALLING)) {
            return true;
        }
        return !enchantment.is(Enchantments.MENDING) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean allowedInSlot(ItemStack itemStack, LivingEntity wearer, AccessorySlotType slot) {
        if (!this.canUse(itemStack)) {
            return false;
        } else {
            boolean isTransfurring = ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(wearer))
                .map(variant -> variant.transfurProgression)
                .map(progress -> progress < 1.0F)
                .orElse(false);
            return !isTransfurring && EntityUtil.maybeGetOverlaying(wearer).getType().is(ChangedTags.EntityTypes.CAN_WEAR_EXOSKELETON);
        }
    }

    @Override
    public boolean shouldDisableSlot(AccessorySlotContext<?> slotContext, AccessorySlotType otherSlot) {
        return AccessoryItem.super.shouldDisableSlot(slotContext, otherSlot) || otherSlot == ChangedAccessorySlots.HANDS.get();
    }

    @Override
    public boolean isConsideredByEnchantment(AccessorySlotContext<?> slotContext, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.THORNS)
            || enchantment.is(Enchantments.PROTECTION)
            || enchantment.is(Enchantments.FEATHER_FALLING)
            || AccessoryItem.super.isConsideredByEnchantment(slotContext, enchantment);
    }

    @Override
    protected void finalizeEntity(T entity, ItemStack itemStack) {
        super.finalizeEntity(entity, itemStack);
        entity.loadFromItemStack(itemStack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        BlockState blockState = level.getBlockState(context.getClickedPos());
        if (blockState.getBlock() instanceof IRobotCharger charger && charger.getChargerType() == ChargerType.EXOSKELETON) {
            T robot = this.placeAndShrink(placeContext);
            if (robot != null) {
                charger.acceptRobot(blockState, level, context.getClickedPos(), robot);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useOn(context);
    }

    protected boolean canUse(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    private static Component makePrompt(ItemStack itemStack, Component text) {
        MutableComponent hoverName = Component.literal("")
            .append(itemStack.getHoverName())
            .withStyle(style -> style.withHoverEvent(new HoverEvent(Action.SHOW_ITEM, new ItemStackInfo(itemStack))));
        return Component.translatable("changed.exoskeleton.prompt", hoverName, text).withStyle(ChatFormatting.AQUA);
    }

    protected void tellWearer(LivingEntity entity, ItemStack itemStack, Component message) {
        if (entity instanceof ServerPlayer wearer) {
            wearer.displayClientMessage(makePrompt(itemStack, message), false);
            ChangedSounds.sendLocalSound(wearer, ChangedSounds.EXOSKELETON_CHIME, 0.6F, 1.0F);
        }
    }

    protected boolean hurtItem(ItemStack stack, int damage, RandomSource random, @Nullable ServerPlayer wearer) {
        if (!stack.isDamageableItem()) {
            return false;
        } else {
            if (wearer != null && damage != 0) {
                CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(wearer, stack, stack.getDamageValue() + damage);
            }
            int l = stack.getDamageValue() + damage;
            stack.setDamageValue(l);
            return l >= stack.getMaxDamage();
        }
    }

    protected void degradeCharge(AccessorySlotContext<?> slotContext, int amount) {
        if (!slotContext.wearer().level().isClientSide) {
            ServerPlayer player = slotContext.wearer() instanceof ServerPlayer sp ? sp : null;
            int before = slotContext.stack().getDamageValue();
            this.hurtItem(slotContext.stack(), amount, slotContext.wearer().getRandom(), player);
            int after = slotContext.stack().getDamageValue();
            if (after >= 540 && before < 540) {
                this.tellWearer(slotContext.wearer(), slotContext.stack(), EXOSKELETON_BATTERY_LOW);
            } else if (after >= 660 && before < 660) {
                this.tellWearer(slotContext.wearer(), slotContext.stack(), EXOSKELETON_BATTERY_CRITICAL);
            }
            if (after >= 720) {
                slotContext.stack().setDamageValue(719);
                AccessorySlots.tryReplaceSlot(slotContext.wearer(), slotContext.slotType(), ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void accessoryTick(AccessorySlotContext<?> slotContext) {
        if (!slotContext.wearer().level().isClientSide) {
            boolean ignoreDamage = slotContext.wearer() instanceof Player player && player.getAbilities().invulnerable;
            if (!this.canUse(slotContext.stack())) {
                if (!ignoreDamage) {
                    AccessorySlots.tryReplaceSlot(slotContext.wearer(), slotContext.slotType(), ItemStack.EMPTY);
                }
            } else if (slotContext.wearer().tickCount % 20 == 0 && !ignoreDamage) {
                this.degradeCharge(slotContext, 1);
            }

            if (slotContext.wearer().isInWaterOrRain() && !ignoreDamage) {
                int rate = slotContext.wearer().isInWater() ? 20 : 40;
                if (slotContext.wearer().tickCount % rate == 0) {
                    slotContext.wearer().hurt(ChangedDamageSources.ELECTROCUTION.source(slotContext.wearer().level().registryAccess()), 3.0F);
                    TscWeapon.applyShock(slotContext.wearer(), 3);
                    this.degradeCharge(slotContext, 30);
                }
            }
        }
    }

    @Override
    public void accessorySwing(AccessorySlotContext<?> slotContext, InteractionHand hand) {
        if (AccessoryItem.isEmptyHanded(slotContext, hand)) {
            TscWeapon.sweepWeapon(slotContext.wearer(), ATTACK_RANGE);
        }
    }

    @Override
    public void accessoryAttack(AccessorySlotContext<?> slotContext, InteractionHand hand, Entity target) {
        if (AccessoryItem.isEmptyHanded(slotContext, hand)) {
            TscWeapon.sweepWeapon(slotContext.wearer(), ATTACK_RANGE);
            if (target instanceof LivingEntity livingTarget) {
                TscWeapon.applyShock(livingTarget, 5);
                this.degradeCharge(slotContext, 5);
            }
        }
    }

    @Override
    public float accessoryHurt(AccessorySlotContext<?> slotContext, DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            this.degradeCharge(slotContext, (int) (4.0F * amount));
        }
        return amount;
    }

    @Override
    public void accessoryEquipped(AccessorySlotContext<?> slotContext) {
        if (slotContext.wearer() instanceof Player wearer) {
            ChangedSounds.sendLocalSound(wearer, ChangedSounds.EXOSKELETON_LOCK, 0.7F, 1.5F);
        }
        slotContext.wearer().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 5, false, false, false));
    }
}
