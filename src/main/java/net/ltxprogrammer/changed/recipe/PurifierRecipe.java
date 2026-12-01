package net.ltxprogrammer.changed.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRecipeSerializers;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PurifierRecipe implements Recipe<RecipeInput> {
   @Nullable
   private final ResourceLocation id;
   final String group;
   final Ingredient ingredient;
   final Item result;
   final NonNullList<Ingredient> ingredients;
   private final boolean isSimple;

   public PurifierRecipe(String group, Ingredient ingredient, Item result) {
      this(null, group, ingredient, result);
   }

   public PurifierRecipe(@Nullable ResourceLocation id, String group, Ingredient ingredient, Item result) {
      this.id = id;
      this.group = group;
      this.ingredient = ingredient;
      this.result = result;
      this.isSimple = ingredient.isSimple();
      this.ingredients = NonNullList.of(ingredient, new Ingredient[]{ingredient});
   }

   @Nullable
   public ResourceLocation getId() {
      return this.id;
   }

   @NotNull
   @Override
   public RecipeSerializer<?> getSerializer() {
      return ChangedRecipeSerializers.PURIFIER_RECIPE.get();
   }

   @NotNull
   @Override
   public String getGroup() {
      return this.group;
   }

   public ItemStack getResultItem() {
      return new ItemStack(ChangedItems.LATEX_SYRINGE.get());
   }

   public Ingredient getIngredient() {
      return this.ingredient;
   }

   public Item getResult() {
      return this.result;
   }

   @NotNull
   @Override
   public NonNullList<Ingredient> getIngredients() {
      return this.ingredients;
   }

   @Override
   public boolean matches(@NotNull RecipeInput input, @NotNull Level level) {
      StackedContents stackedcontents = new StackedContents();
      List<ItemStack> inputs = new ArrayList<>();
      int i = 0;

      for (int j = 0; j < input.size(); j++) {
         ItemStack itemstack = input.getItem(j);
         if (!itemstack.isEmpty()) {
            i++;
            if (this.isSimple) {
               stackedcontents.accountStack(itemstack, 1);
            } else {
               inputs.add(itemstack);
            }
         }
      }

      return i == 1 && (this.isSimple ? stackedcontents.canCraft(this, (IntList)null) : RecipeMatcher.findMatches(inputs, this.ingredients) != null);
   }

   @NotNull
   @Override
   public ItemStack assemble(@NotNull RecipeInput container, @NotNull HolderLookup.Provider registries) {
      return this.getResultItem();
   }

   @NotNull
   @Override
   public ItemStack getResultItem(@NotNull HolderLookup.Provider registries) {
      return this.getResultItem();
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= this.ingredients.size();
   }

   @NotNull
   @Override
   public RecipeType<?> getType() {
      return ChangedRecipeTypes.PURIFIER_RECIPE.get();
   }

   public static class Serializer implements RecipeSerializer<PurifierRecipe> {
      public static final MapCodec<PurifierRecipe> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
               Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
               BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter(recipe -> recipe.result)
            )
            .apply(instance, PurifierRecipe::new)
      );

      public static final StreamCodec<RegistryFriendlyByteBuf, PurifierRecipe> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         recipe -> recipe.group,
         Ingredient.CONTENTS_STREAM_CODEC,
         recipe -> recipe.ingredient,
         ByteBufCodecs.registry(Registries.ITEM),
         recipe -> recipe.result,
         PurifierRecipe::new
      );

      @NotNull
      @Override
      public MapCodec<PurifierRecipe> codec() {
         return CODEC;
      }

      @NotNull
      @Override
      public StreamCodec<RegistryFriendlyByteBuf, PurifierRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
