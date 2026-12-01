package net.ltxprogrammer.changed.ability;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.EyeStyle;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.entity.TamableLatexEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.ai.DarkLatexInventory;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public interface IAbstractChangedEntity {
    @NotNull
    LivingEntity getEntity();

    @NotNull
    ChangedEntity getChangedEntity();

    @NotNull
    BlockPos getBlockPosition();

    @Nullable
    TransfurVariant<?> getSelfVariant();

    @Deprecated
    @Nullable
    default TransfurVariant<?> getTransfurVariant() {
        return null;
    }

    @Nullable
    LatexAssimilationDecision<?> makeLatexAssimilationDecision(TransfurCause cause, LivingEntity target);

    @Nullable
    TransfurVariantInstance<?> getTransfurVariantInstance();

    @NotNull
    Level getLevel();

    @Deprecated
    @NotNull
    UUID getUUID();

    int getId();

    @NotNull
    TransfurMode getTransfurMode();

    @Nullable
    <T extends AbstractAbilityInstance> T getAbilityInstance(AbstractAbility<T> ability);

    @Nullable
    AbstractContainerMenu getContainerMenu();

    @NotNull
    CompoundTag getPersistentData();

    @Nullable
    List<HairStyle> getValidHairStyles();

    @NotNull
    HairStyle getHairStyle();

    void replaceVariant(TransfurVariant<?> otherVariant);

    boolean isPlayer();

    boolean isStillLatex();

    boolean isDeadOrDying();

    boolean isCreative();

    boolean isCrouching();

    boolean isSleeping();

    boolean isInWaterOrBubble();

    boolean addItem(ItemStack stack);

    float getFoodLevel();

    void setTransfurMode(TransfurMode mode);

    void displayClientMessage(Component message, boolean overlayMessage);

    default void drop(ItemStack stack, boolean includeName) {
        this.drop(stack, false, includeName);
    }

    void drop(ItemStack stack, boolean randomDirection, boolean includeName);

    void openMenu(MenuProvider menuProvider);

    void closeContainer();

    void setHairStyle(HairStyle style);

    void setEyeStyle(EyeStyle style);

    void causeFoodExhaustion(float exhaustion);

    IAbstractChangedEntity copyAbstraction();

    default boolean hasTransfurMode() {
        return this.getTransfurMode() != TransfurMode.NONE;
    }

    default boolean wantAbsorption() {
        if (this.getEntity() instanceof TamableLatexEntity tamableLatex && tamableLatex.isTame()) {
            return true;
        }
        if (this.getEntity() instanceof ChangedEntity changedEntity) {
            return changedEntity.getTransfurMode() == TransfurMode.ABSORPTION;
        }
        if (this.getTransfurVariantInstance() != null) {
            return this.getTransfurVariantInstance().transfurMode == TransfurMode.ABSORPTION;
        }
        if (this.getSelfVariant() != null) {
            return this.getSelfVariant().transfurMode() == TransfurMode.ABSORPTION;
        }
        return false;
    }

    @NotNull
    default TransfurContext replicate() {
        return TransfurContext.latexHazard(this, TransfurCause.GRAB_REPLICATE);
    }

    @NotNull
    default TransfurContext absorb() {
        return TransfurContext.latexHazard(this, TransfurCause.GRAB_ABSORB);
    }

    default <T extends AbstractAbilityInstance> Optional<T> getAbilityInstanceSafe(AbstractAbility<T> ability) {
        return Optional.ofNullable(this.getAbilityInstance(ability));
    }

    default Optional<AccessorySlots> getAccessorySlots() {
        return AccessorySlots.getForEntity(this.getEntity());
    }

    static IAbstractChangedEntity forPlayer(Player player) {
        return forPlayerWithVariant(player, null);
    }

    static IAbstractChangedEntity forPlayerWithVariant(final Player player, @Nullable TransfurVariantInstance<?> variant) {
        final Cacheable<TransfurVariantInstance<?>> instance = Cacheable.of(() -> {
            TransfurVariantInstance<?> variantInstance = ProcessTransfur.getPlayerTransfurVariant(player);
            if (variantInstance == null) {
                throw new IllegalArgumentException("IAbstractChangedEntity abstraction created for non-transfurred player");
            }
            return variantInstance;
        });
        final Cacheable<ChangedEntity> latex = Cacheable.of(() -> instance.get().getChangedEntity());
        if (variant != null) {
            instance.forceValue(variant);
        }

        return new IAbstractChangedEntity() {
            @NotNull
            @Override
            public LivingEntity getEntity() {
                return player;
            }

            @NotNull
            @Override
            public ChangedEntity getChangedEntity() {
                return latex.get();
            }

            @NotNull
            @Override
            public BlockPos getBlockPosition() {
                return player.blockPosition();
            }

            @NotNull
            @Override
            public TransfurVariant<?> getSelfVariant() {
                return instance.get().getParent();
            }

            @Nullable
            @Override
            public LatexAssimilationDecision<?> makeLatexAssimilationDecision(TransfurCause cause, LivingEntity target) {
                return instance.get().getChangedEntity().makeLatexAssimilationDecision(cause, target);
            }

            @NotNull
            @Override
            public TransfurVariantInstance<?> getTransfurVariantInstance() {
                return instance.get();
            }

            @NotNull
            @Override
            public Level getLevel() {
                return player.level();
            }

            @NotNull
            @Override
            public UUID getUUID() {
                return player.getUUID();
            }

            @Override
            public int getId() {
                return player.getId();
            }

            @NotNull
            @Override
            public TransfurMode getTransfurMode() {
                return instance.get().transfurMode;
            }

            @Nullable
            @Override
            public <T extends AbstractAbilityInstance> T getAbilityInstance(AbstractAbility<T> ability) {
                return instance.get().getAbilityInstance(ability);
            }

            @NotNull
            @Override
            public AbstractContainerMenu getContainerMenu() {
                return player.containerMenu;
            }

            @NotNull
            @Override
            public CompoundTag getPersistentData() {
                return player.getPersistentData();
            }

            @Nullable
            @Override
            public List<HairStyle> getValidHairStyles() {
                return latex.get().getValidHairStyles();
            }

            @NotNull
            @Override
            public HairStyle getHairStyle() {
                return latex.get().getHairStyle();
            }

            @Override
            public void replaceVariant(TransfurVariant<?> otherVariant) {
                if (instance.get().getParent() != otherVariant) {
                    TransfurVariantInstance<?> old = this.getTransfurVariantInstance();
                    float beforeHealth = player.getHealth();
                    ProcessTransfur.setPlayerTransfurVariant(player, otherVariant, old.transfurContext, 1.0F);
                    player.setHealth(beforeHealth);
                    instance.clear();
                    latex.clear();
                }
            }

            @Override
            public boolean isPlayer() {
                return true;
            }

            @Override
            public boolean isStillLatex() {
                return ProcessTransfur.getPlayerTransfurVariant(player) != null;
            }

            @Override
            public boolean isDeadOrDying() {
                return player.isDeadOrDying();
            }

            @Override
            public boolean isCreative() {
                return player.isCreative();
            }

            @Override
            public boolean isCrouching() {
                return player.isCrouching();
            }

            @Override
            public boolean isSleeping() {
                return player.isSleeping();
            }

            @Override
            public boolean isInWaterOrBubble() {
                return player.isInWaterOrBubble();
            }

            @Override
            public boolean addItem(ItemStack item) {
                return player.addItem(item);
            }

            @Override
            public float getFoodLevel() {
                return (float) player.getFoodData().getFoodLevel();
            }

            @Override
            public void setTransfurMode(TransfurMode mode) {
                instance.get().transfurMode = mode;
            }

            @Override
            public void displayClientMessage(Component message, boolean overlayMessage) {
                player.displayClientMessage(message, overlayMessage);
            }

            @Override
            public void drop(ItemStack stack, boolean randomDirection, boolean includeName) {
                player.drop(stack, includeName);
            }

            @Override
            public void openMenu(MenuProvider menuProvider) {
                player.openMenu(menuProvider);
            }

            @Override
            public void closeContainer() {
                player.closeContainer();
            }

            @Override
            public void setHairStyle(HairStyle style) {
                latex.get().setHairStyle(style);
            }

            @Override
            public void setEyeStyle(EyeStyle style) {
                latex.get().setEyeStyle(style);
            }

            @Override
            public void causeFoodExhaustion(float exhaustion) {
                player.causeFoodExhaustion(exhaustion);
            }

            @Override
            public IAbstractChangedEntity copyAbstraction() {
                return IAbstractChangedEntity.forPlayerWithVariant(player, instance.get());
            }
        };
    }

    static IAbstractChangedEntity forEntity(final ChangedEntity entity) {
        if (entity.getUnderlyingPlayer() != null) {
            return forPlayer(entity.getUnderlyingPlayer());
        }
        final Cacheable<ChangedEntity> cached = Cacheable.of(() -> entity);
        return new IAbstractChangedEntity() {
            @NotNull
            @Override
            public LivingEntity getEntity() {
                return cached.get();
            }

            @NotNull
            @Override
            public ChangedEntity getChangedEntity() {
                return cached.get();
            }

            @NotNull
            @Override
            public BlockPos getBlockPosition() {
                return cached.get().blockPosition();
            }

            @Nullable
            @Override
            public TransfurVariant<?> getSelfVariant() {
                return cached.get().getSelfVariant();
            }

            @Nullable
            @Override
            public LatexAssimilationDecision<?> makeLatexAssimilationDecision(TransfurCause cause, LivingEntity target) {
                return cached.get().makeLatexAssimilationDecision(cause, target);
            }

            @Nullable
            @Override
            public TransfurVariantInstance<?> getTransfurVariantInstance() {
                return null;
            }

            @NotNull
            @Override
            public Level getLevel() {
                return cached.get().level();
            }

            @NotNull
            @Override
            public UUID getUUID() {
                return cached.get().getUUID();
            }

            @Override
            public int getId() {
                return cached.get().getId();
            }

            @NotNull
            @Override
            public TransfurMode getTransfurMode() {
                return cached.get().getTransfurMode();
            }

            @Nullable
            @Override
            public <T extends AbstractAbilityInstance> T getAbilityInstance(AbstractAbility<T> ability) {
                return cached.get().getAbilityInstance(ability);
            }

            @Nullable
            @Override
            public AbstractContainerMenu getContainerMenu() {
                return null;
            }

            @NotNull
            @Override
            public CompoundTag getPersistentData() {
                return cached.get().getPersistentData();
            }

            @Nullable
            @Override
            public List<HairStyle> getValidHairStyles() {
                return cached.get().getValidHairStyles();
            }

            @NotNull
            @Override
            public HairStyle getHairStyle() {
                return cached.get().getHairStyle();
            }

            @Override
            public void replaceVariant(TransfurVariant<?> otherVariant) {
                if (otherVariant != this.getSelfVariant()) {
                    ChangedEntity oldEntity = cached.get();
                    ChangedEntity newEntity = otherVariant.getEntityType().create(this.getLevel());
                    if (newEntity == null) {
                        return;
                    }
                    newEntity.teleportTo(oldEntity.getX(), oldEntity.getY(), oldEntity.getZ());
                    newEntity.setYRot(oldEntity.getYRot());
                    newEntity.setXRot(oldEntity.getXRot());
                    this.getLevel().addFreshEntity(newEntity);
                    if (oldEntity.hasCustomName()) {
                        newEntity.setCustomName(oldEntity.getCustomName());
                        newEntity.setCustomNameVisible(oldEntity.isCustomNameVisible());
                        newEntity.setPersistenceRequired();
                    }

                    newEntity.setNoAi(oldEntity.isNoAi());
                    newEntity.setLeftHanded(oldEntity.isLeftHanded());
                    Arrays.stream(EquipmentSlot.values()).forEach(slot -> newEntity.setItemSlot(slot, entity.getItemBySlot(slot).copy()));
                    newEntity.copyTraitsFrom(IAbstractChangedEntity.forEntity(oldEntity));
                    oldEntity.discard();
                    cached.forceValue(newEntity);
                }
            }

            @Override
            public boolean isPlayer() {
                return false;
            }

            @Override
            public boolean isStillLatex() {
                return true;
            }

            @Override
            public boolean isDeadOrDying() {
                return cached.get().isDeadOrDying();
            }

            @Override
            public boolean isCreative() {
                return false;
            }

            @Override
            public boolean isCrouching() {
                return cached.get().isCrouching();
            }

            @Override
            public boolean isSleeping() {
                return cached.get().isSleeping();
            }

            @Override
            public boolean isInWaterOrBubble() {
                return cached.get().isInWaterOrBubble();
            }

            @Override
            public boolean addItem(ItemStack item) {
                if (cached.get() instanceof AbstractDarkLatexEntity darkLatexEntity) {
                    DarkLatexInventory inv = darkLatexEntity.getInventory();
                    if (inv != null) {
                        return inv.add(item);
                    }
                }
                return false;
            }

            @Override
            public float getFoodLevel() {
                return 20.0F;
            }

            @Override
            public void setTransfurMode(TransfurMode mode) {
            }

            @Override
            public void displayClientMessage(Component message, boolean overlayMessage) {
            }

            @Override
            public void drop(ItemStack stack, boolean randomDirection, boolean includeName) {
                if (!stack.isEmpty()) {
                    if (cached.get().level().isClientSide) {
                        cached.get().swing(InteractionHand.MAIN_HAND);
                    }

                    double d0 = cached.get().getEyeY() - 0.3F;
                    ItemEntity itementity = new ItemEntity(cached.get().level(), cached.get().getX(), d0, cached.get().getZ(), stack);
                    itementity.setPickUpDelay(40);
                    if (includeName) {
                        itementity.setThrower(cached.get());
                    }

                    if (randomDirection) {
                        float distance = cached.get().getRandom().nextFloat() * 0.5F;
                        float angle = cached.get().getRandom().nextFloat() * (float) (Math.PI * 2);
                        itementity.setDeltaMovement(-Mth.sin(angle) * distance, 0.2F, Mth.cos(angle) * distance);
                    } else {
                        float f8 = Mth.sin(cached.get().getXRot() * (float) (Math.PI / 180.0));
                        float f2 = Mth.cos(cached.get().getXRot() * (float) (Math.PI / 180.0));
                        float f3 = Mth.sin(cached.get().getYRot() * (float) (Math.PI / 180.0));
                        float f4 = Mth.cos(cached.get().getYRot() * (float) (Math.PI / 180.0));
                        float f5 = cached.get().level().random.nextFloat() * (float) (Math.PI * 2);
                        float f6 = 0.02F * cached.get().level().random.nextFloat();
                        itementity.setDeltaMovement(
                            -f3 * f2 * 0.3F + Math.cos(f5) * f6,
                            -f8 * 0.3F + 0.1F + (cached.get().level().random.nextFloat() - cached.get().level().random.nextFloat()) * 0.1F,
                            f4 * f2 * 0.3F + Math.sin(f5) * f6
                        );
                    }

                    cached.get().level().addFreshEntity(itementity);
                }
            }

            @Override
            public void openMenu(MenuProvider menuProvider) {
            }

            @Override
            public void closeContainer() {
            }

            @Override
            public void setHairStyle(HairStyle style) {
                cached.get().setHairStyle(style);
            }

            @Override
            public void setEyeStyle(EyeStyle style) {
                cached.get().setEyeStyle(style);
            }

            @Override
            public void causeFoodExhaustion(float exhaustion) {
            }

            @Override
            public IAbstractChangedEntity copyAbstraction() {
                return IAbstractChangedEntity.forEntity(cached.get());
            }
        };
    }

    @Nullable
    static IAbstractChangedEntity forEither(LivingEntity entity) {
        if (entity instanceof Player player && ProcessTransfur.isPlayerTransfurred(player)) {
            return forPlayer(player);
        }
        return entity instanceof ChangedEntity changed ? forEntity(changed) : null;
    }

    static Optional<IAbstractChangedEntity> forEitherSafe(Entity entity) {
        if (entity instanceof Player player && ProcessTransfur.isPlayerTransfurred(player)) {
            return Optional.of(forPlayer(player));
        }
        return entity instanceof ChangedEntity changed ? Optional.of(forEntity(changed)) : Optional.empty();
    }
}
