package net.ltxprogrammer.changed.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.ltxprogrammer.changed.block.ErlenmeyerFlask;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.Gender;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRecipeSerializers;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class InfuserRecipe implements Recipe<RecipeInput> {
   static int MAX_WIDTH = 3;
   static int MAX_HEIGHT = 3;
   @Nullable
   private final ResourceLocation id;
   final String group;
   public final boolean gendered;
   public final ResourceLocation form;
   final NonNullList<Ingredient> ingredients;
   private final boolean isSimple;
   public static final Map<? extends Item, Function<ItemStack, ItemStack>> INFUSER_BASE_CONVERSION = Util.make(
      new HashMap<Item, Function<ItemStack, ItemStack>>(), map -> {
         map.put(Items.ARROW, stack -> new ItemStack(ChangedItems.LATEX_TIPPED_ARROW.get(), Math.min(stack.getCount(), 16)));
         map.put(ChangedItems.BLOOD_SYRINGE.get(), stack -> new ItemStack(ChangedItems.LATEX_SYRINGE.get()));
         map.put(((ErlenmeyerFlask)ChangedBlocks.ERLENMEYER_FLASK.get()).asItem(), stack -> new ItemStack(ChangedItems.LATEX_FLASK.get()));
      }
   );

   public static ItemStack getBaseFor(ItemStack stack) {
      Function<ItemStack, ItemStack> func = INFUSER_BASE_CONVERSION.get(stack.getItem());
      return func != null ? func.apply(stack) : ItemStack.EMPTY;
   }

   public static List<ItemStack> getAllowedInputs() {
      List<ItemStack> list = new ArrayList<>();
      INFUSER_BASE_CONVERSION.keySet().forEach(key -> list.add(new ItemStack(key)));
      return list;
   }

   public List<ItemStack> getPossibleResults() {
      List<ItemStack> list = new ArrayList<>();
      getAllowedInputs().forEach(baseItem -> {
         baseItem.setCount(baseItem.getMaxStackSize());
         ItemStack newItem = INFUSER_BASE_CONVERSION.get(baseItem.getItem()).apply(baseItem);
         if (this.gendered) {
            for (Gender gender : Gender.values()) {
               list.add(this.processItem(newItem.copy(), gender));
            }
         } else {
            list.add(this.processItem(newItem, Gender.MALE));
         }
      });
      return list;
   }

   public InfuserRecipe(String group, boolean gendered, ResourceLocation form, NonNullList<Ingredient> ingredients) {
      this(null, group, gendered, form, ingredients);
   }

   public InfuserRecipe(@Nullable ResourceLocation id, String group, boolean gendered, ResourceLocation form, NonNullList<Ingredient> ingredients) {
      this.id = id;
      this.group = group;
      this.gendered = gendered;
      this.form = form;
      this.ingredients = ingredients;
      this.isSimple = ingredients.stream().allMatch(Ingredient::isSimple);
   }

   @Nullable
   public ResourceLocation getId() {
      return this.id;
   }

   @NotNull
   @Override
   public RecipeSerializer<?> getSerializer() {
      return ChangedRecipeSerializers.INFUSER_RECIPE.get();
   }

   @NotNull
   @Override
   public String getGroup() {
      return this.group;
   }

   public ItemStack processItem(ItemStack stack, Gender gender) {
      if (this.gendered) {
         stack.set(ChangedDataComponents.FORM, gender.convertToGendered(this.form));
      } else {
         stack.set(ChangedDataComponents.FORM, this.form);
      }

      stack.set(ChangedDataComponents.SAFE, false);
      return stack;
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

      return i == this.ingredients.size()
         && (this.isSimple ? stackedcontents.canCraft(this, (IntList)null) : RecipeMatcher.findMatches(inputs, this.ingredients) != null);
   }

   @NotNull
   @Override
   public ItemStack assemble(@NotNull RecipeInput container, @NotNull HolderLookup.Provider registries) {
      return new ItemStack(ChangedItems.LATEX_SYRINGE.get());
   }

   @NotNull
   @Override
   public ItemStack getResultItem(@NotNull HolderLookup.Provider registries) {
      return new ItemStack(ChangedItems.LATEX_SYRINGE.get());
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= this.ingredients.size();
   }

   public Component getNameFor(Level level, Gender gender) {
      ResourceLocation formId = this.form;
      if (this.gendered) {
         formId = ResourceLocation.parse(formId + "/" + gender.toString().toLowerCase());
      }

      TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT.getValue(formId);
      if (variant == null) {
         return Component.translatable("syringe." + this.form);
      } else {
         ChangedEntity entity = ChangedEntities.getCachedEntity(level, (EntityType<ChangedEntity>)variant.getEntityType());
         Component component = entity.getDisplayName();
         entity.remove(RemovalReason.DISCARDED);
         return component;
      }
   }

   @NotNull
   @Override
   public RecipeType<?> getType() {
      return ChangedRecipeTypes.INFUSER_RECIPE.get();
   }

   public static class Serializer implements RecipeSerializer<InfuserRecipe> {
      public static final MapCodec<InfuserRecipe> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
               Codec.BOOL.optionalFieldOf("gendered", false).forGetter(recipe -> recipe.gendered),
               ResourceLocation.CODEC.fieldOf("form").forGetter(recipe -> recipe.form),
               Ingredient.CODEC_NONEMPTY
                  .listOf()
                  .fieldOf("ingredients")
                  .flatXmap(
                     list -> {
                        Ingredient[] aingredient = list.stream().filter(i -> !i.isEmpty()).toArray(Ingredient[]::new);
                        if (aingredient.length == 0) {
                           return DataResult.error(() -> "No ingredients for infuser recipe");
                        } else {
                           return aingredient.length > InfuserRecipe.MAX_WIDTH * InfuserRecipe.MAX_HEIGHT
                              ? DataResult.error(() -> "Too many ingredients for infuser recipe. The maximum is " + InfuserRecipe.MAX_WIDTH * InfuserRecipe.MAX_HEIGHT)
                              : DataResult.success(NonNullList.of(Ingredient.EMPTY, aingredient));
                        }
                     },
                     DataResult::success
                  )
                  .forGetter(recipe -> recipe.ingredients)
            )
            .apply(instance, InfuserRecipe::new)
      );

      public static final StreamCodec<RegistryFriendlyByteBuf, InfuserRecipe> STREAM_CODEC = StreamCodec.of(
         Serializer::toNetwork, Serializer::fromNetwork
      );

      @NotNull
      @Override
      public MapCodec<InfuserRecipe> codec() {
         return CODEC;
      }

      @NotNull
      @Override
      public StreamCodec<RegistryFriendlyByteBuf, InfuserRecipe> streamCodec() {
         return STREAM_CODEC;
      }

      public static InfuserRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
         String s = buffer.readUtf();
         int i = buffer.readVarInt();
         NonNullList<Ingredient> nonnulllist = NonNullList.withSize(i, Ingredient.EMPTY);

         for (int j = 0; j < nonnulllist.size(); j++) {
            nonnulllist.set(j, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
         }

         boolean gendered = buffer.readBoolean();
         ResourceLocation form = buffer.readResourceLocation();
         return new InfuserRecipe(s, gendered, form, nonnulllist);
      }

      public static void toNetwork(RegistryFriendlyByteBuf buffer, InfuserRecipe recipe) {
         buffer.writeUtf(recipe.group);
         buffer.writeVarInt(recipe.ingredients.size());

         for (Ingredient ingredient : recipe.ingredients) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
         }

         buffer.writeBoolean(recipe.gendered);
         buffer.writeResourceLocation(recipe.form);
      }
   }
}
