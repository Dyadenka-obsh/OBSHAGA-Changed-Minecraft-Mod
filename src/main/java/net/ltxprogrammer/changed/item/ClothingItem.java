package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClothingItem extends Item implements Clothing, ExtendedItemProperties {
    public static String INTERACT_INSTRUCTIONS = "changed.instruction.clothing_state";
    public static BooleanProperty CLOSED = BooleanProperty.create("closed");

    public StateDefinition<ClothingItem, ClothingState> stateDefinition;
    public ClothingState defaultClothingState;

    public ClothingItem() {
        this(new Properties().durability(5));
    }

    public ClothingItem(Properties properties) {
        super(properties);
        StateDefinition.Builder<ClothingItem, ClothingState> builder = new StateDefinition.Builder<>(this);
        this.createClothingStateDefinition(builder);
        this.stateDefinition = builder.create(ClothingItem::defaultClothingState, ClothingState::new);
        this.registerDefaultState(this.stateDefinition.any());
        DispenserBlock.registerBehavior(this, AccessoryItem.DISPENSE_ITEM_BEHAVIOR);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> builder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, builder, tooltipFlag);
        if (tooltipFlag.isAdvanced())
            builder.add(Component.literal(this.getClothingState(stack).toString()).withStyle(ChatFormatting.DARK_GRAY));
    }

    protected void addInteractInstructions(Consumer<Component> builder) {
        builder.accept(Component.translatable(INTERACT_INSTRUCTIONS, Minecraft.getInstance().options.keyUse.getTranslatedKeyMessage())
                .withStyle(ChatFormatting.GRAY));
    }

    protected void createClothingStateDefinition(StateDefinition.Builder<ClothingItem, ClothingState> builder) {
    }

    public ClothingState defaultClothingState() {
        return this.defaultClothingState;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ClothingState getClothingState(ItemStack stack) {
        CompoundTag stateData = stack.get(ChangedDataComponents.CLOTHING_STATE.get());
        if (stateData == null || stateData.isEmpty())
            return this.defaultClothingState();

        AtomicReference<ClothingState> evaluatedState = new AtomicReference<>(this.defaultClothingState());
        stateData.getAllKeys().forEach(propertyName -> {
            Property property = this.stateDefinition.getProperty(propertyName);
            if (property == null)
                return;

            property.getValue(stateData.getString(propertyName)).ifPresent(value -> {
                evaluatedState.set(evaluatedState.get().setValue(property, (Comparable)value));
            });
        });
        return evaluatedState.getAcquire();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setClothingState(ItemStack stack, ClothingState state) {
        CompoundTag tag = new CompoundTag();
        state.getProperties().forEach(property -> {
            tag.putString(property.getName(), ((Property)property).getName(state.getValue((Property)property)));
        });

        stack.set(ChangedDataComponents.CLOTHING_STATE.get(), tag);
    }

    protected final void registerDefaultState(ClothingState clothingState) {
        this.defaultClothingState = clothingState;
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), String.format("textures/models/%s.png", itemId.getPath()));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        var stack = player.getItemInHand(hand);

        return AccessorySlots.getForEntity(player).map(slots -> {
            var copy = stack.copy();
            if (slots.quickMoveStack(stack)) {
                AccessorySlots.equipEventAndSound(player, copy);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }

            return InteractionResultHolder.pass(stack);
        }).orElse(InteractionResultHolder.pass(stack));
    }
}
