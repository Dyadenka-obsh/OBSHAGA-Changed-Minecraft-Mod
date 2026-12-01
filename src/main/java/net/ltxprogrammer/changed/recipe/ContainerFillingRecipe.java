package net.ltxprogrammer.changed.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;

public class ContainerFillingRecipe implements CraftingRecipe {
    final String group;
    final NonNullList<Ingredient> ingredients;
    final NonNullList<Ingredient> minimumIngredients;
    final Item container;
    final int containerCountLimit;
    final Item result;

    public ContainerFillingRecipe(
        String group,
        NonNullList<Ingredient> ingredients,
        Item container,
        int containerCountLimit,
        Item result
    ) {
        this.group = group;
        this.ingredients = ingredients;
        this.minimumIngredients = NonNullList.create();
        this.minimumIngredients.addAll(this.ingredients);
        this.minimumIngredients.add(Ingredient.of(container));
        this.container = container;
        this.containerCountLimit = containerCountLimit;
        this.result = result;
    }

    @NotNull
    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @NotNull
    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.minimumIngredients;
    }

    @Override
    public boolean matches(@NotNull CraftingInput container, @NotNull Level level) {
        List<ItemStack> inputs = new ArrayList<>();
        int nonEmptyStacks = 0;
        int containerStacks = 0;

        for (int j = 0; j < container.size(); j++) {
            ItemStack itemstack = container.getItem(j);
            if (!itemstack.isEmpty()) {
                if (!itemstack.is(this.container)) {
                    nonEmptyStacks++;
                    inputs.add(itemstack);
                } else {
                    containerStacks++;
                }
            }
        }

        return nonEmptyStacks == this.ingredients.size()
            && containerStacks > 0
            && containerStacks <= this.containerCountLimit
            && RecipeMatcher.findMatches(inputs, this.ingredients) != null;
    }

    @NotNull
    @Override
    public ItemStack assemble(@NotNull CraftingInput container, @NotNull HolderLookup.Provider registryAccess) {
        int containerStacks = 0;

        for (int j = 0; j < container.size(); j++) {
            ItemStack itemstack = container.getItem(j);
            if (!itemstack.isEmpty() && itemstack.is(this.container)) {
                containerStacks++;
            }
        }

        return new ItemStack(this.result, Mth.clamp(containerStacks, 1, this.containerCountLimit));
    }

    @NotNull
    @Override
    public ItemStack getResultItem(@NotNull HolderLookup.Provider registryAccess) {
        return new ItemStack(this.result);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size() + 1;
    }

    @NotNull
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ChangedRecipeSerializers.CONTAINER_FILL_RECIPE.get();
    }

    @NotNull
    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public boolean isSpecial() {
        return false;
    }

    public static class Serializer implements RecipeSerializer<ContainerFillingRecipe> {
        private static final int MAX_EXTRA_INGREDIENTS = 8;

        private static final MapCodec<ContainerFillingRecipe> CODEC = RecordCodecBuilder.<ContainerFillingRecipe>mapCodec(
            builder -> builder.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                Ingredient.CODEC_NONEMPTY
                    .listOf()
                    .fieldOf("ingredients")
                    .flatXmap(
                        ingredients -> {
                            Ingredient[] array = ingredients.toArray(Ingredient[]::new);
                            if (array.length == 0) {
                                return DataResult.error(() -> "No ingredients for container filling recipe");
                            }
                            return array.length > MAX_EXTRA_INGREDIENTS
                                ? DataResult.error(() -> "Too many ingredients for container filling recipe. The maximum is " + MAX_EXTRA_INGREDIENTS)
                                : DataResult.success(NonNullList.of(Ingredient.EMPTY, array));
                        },
                        DataResult::success
                    )
                    .forGetter(recipe -> recipe.ingredients),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("container").forGetter(recipe -> recipe.container),
                Codec.INT.optionalFieldOf("containerCountLimit", Integer.MAX_VALUE).forGetter(recipe -> recipe.containerCountLimit),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter(recipe -> recipe.result)
            ).apply(builder, ContainerFillingRecipe::new)
        ).validate(recipe -> {
            ItemStack containerStack = new ItemStack(recipe.container);
            if (recipe.ingredients.stream().anyMatch(ingredient -> ingredient.test(containerStack))) {
                return DataResult.error(() -> "Cannot set container to ingredient item");
            }
            return DataResult.success(recipe);
        });

        private static final StreamCodec<RegistryFriendlyByteBuf, ContainerFillingRecipe> STREAM_CODEC = StreamCodec.of(
            Serializer::toNetwork, Serializer::fromNetwork
        );

        @NotNull
        @Override
        public MapCodec<ContainerFillingRecipe> codec() {
            return CODEC;
        }

        @NotNull
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ContainerFillingRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static ContainerFillingRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = ByteBufCodecs.STRING_UTF8.decode(buffer);
            int count = ByteBufCodecs.VAR_INT.decode(buffer);
            NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);

            for (int j = 0; j < ingredients.size(); j++) {
                ingredients.set(j, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }

            StreamCodec<RegistryFriendlyByteBuf, Item> itemCodec = ByteBufCodecs.registry(Registries.ITEM);
            Item container = itemCodec.decode(buffer);
            int countLimit = ByteBufCodecs.VAR_INT.decode(buffer);
            Item result = itemCodec.decode(buffer);
            return new ContainerFillingRecipe(group, ingredients, container, countLimit, result);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, ContainerFillingRecipe recipe) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, recipe.group);
            ByteBufCodecs.VAR_INT.encode(buffer, recipe.ingredients.size());

            for (Ingredient ingredient : recipe.ingredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            }

            StreamCodec<RegistryFriendlyByteBuf, Item> itemCodec = ByteBufCodecs.registry(Registries.ITEM);
            itemCodec.encode(buffer, recipe.container);
            ByteBufCodecs.VAR_INT.encode(buffer, recipe.containerCountLimit);
            itemCodec.encode(buffer, recipe.result);
        }
    }
}
