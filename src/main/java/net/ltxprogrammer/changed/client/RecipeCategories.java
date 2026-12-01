package net.ltxprogrammer.changed.client;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.item.AbdomenArmor;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.item.TscWeapon;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.apache.commons.compress.utils.Lists;

public class RecipeCategories {
   public static final List<RecipeBookCategories> INJECTED_CATEGORIES = new ArrayList<>();
   public static final List<Function<Recipe<?>, List<RecipeBookCategories>>> MULTICATEGORY_FINDER = new ArrayList<>();
   public static final RecipeBookCategories INFUSER_SEARCH = registerBookCategory("CHANGED_INFUSER_SEARCH", new ItemStack(Items.COMPASS));
   public static final RecipeBookCategories INFUSER_DARK_LATEX = registerBookCategory(
      "CHANGED_INFUSER_DARK_LATEX", new ItemStack((ItemLike)ChangedItems.DARK_LATEX_GOO.get())
   );
   public static final RecipeBookCategories INFUSER_WHITE_LATEX = registerBookCategory(
      "CHANGED_INFUSER_WHITE_LATEX", new ItemStack((ItemLike)ChangedItems.WHITE_LATEX_GOO.get())
   );
   public static final RecipeBookCategories INFUSER_AQUATIC = registerBookCategory("CHANGED_INFUSER_AQUATIC", new ItemStack(Items.TROPICAL_FISH_BUCKET));
   public static final RecipeBookCategories INFUSER_AERIAL = registerBookCategory("CHANGED_INFUSER_AERIAL", new ItemStack(Items.ELYTRA));
   public static final RecipeBookCategories INFUSER_GENDERED = registerBookCategory(
      "CHANGED_INFUSER_GENDERED",
      Syringe.setVariant(new ItemStack((ItemLike)ChangedItems.LATEX_SYRINGE.get()), ChangedTransfurVariants.LATEX_SHARK.getId()),
      Syringe.setVariant(new ItemStack((ItemLike)ChangedItems.LATEX_SYRINGE.get()), ChangedTransfurVariants.DARK_LATEX_WOLF_FEMALE.getId())
   );

   private static RecipeBookCategories registerBookCategory(String name, ItemStack... icons) {
      // TODO(stage-7): NeoForge 1.21.1 removed RecipeBookCategories.create; wire via enumExtensions if needed.
      RecipeBookCategories category = RecipeBookCategories.UNKNOWN;
      if (category != RecipeBookCategories.UNKNOWN) {
         INJECTED_CATEGORIES.add(category);
      }
      return category;
   }

   public static <T extends Recipe<?>> void registerCategoriesFinder(
      RegisterRecipeBookCategoriesEvent event, RecipeType<T> recipeType, RecipeBookCategories coreCategory, Function<T, List<RecipeBookCategories>> finder
   ) {
      event.registerRecipeCategoryFinder(recipeType, recipe -> coreCategory);
      MULTICATEGORY_FINDER.add(recipe -> {
         try {
            return finder.apply((T)recipe);
         } catch (Exception var3x) {
            return Lists.newArrayList();
         }
      });
   }

   public static <T extends Recipe<?>> void registerTypeCategories(
      RegisterRecipeBookCategoriesEvent event,
      RecipeBookType bookType,
      RecipeType<T> recipeType,
      RecipeBookCategories coreCategory,
      List<RecipeBookCategories> categories,
      Function<T, List<RecipeBookCategories>> finder
   ) {
      event.registerBookCategories(bookType, categories);
      registerCategoriesFinder(event, recipeType, coreCategory, finder);
   }

   private static void addVariantsToCategories(RecipeCategories.GatherVariantCategoriesEvent event) {
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_WOLF_MALE);
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_WOLF_FEMALE);
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_WOLF_PARTIAL);
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_WOLF_PUP);
      event.addDarkLatex(ChangedTransfurVariants.PHAGE_LATEX_WOLF_MALE);
      event.addDarkLatex(ChangedTransfurVariants.PHAGE_LATEX_WOLF_FEMALE);
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_YUFENG);
      event.addDarkLatex(ChangedTransfurVariants.DARK_LATEX_DOUBLE_YUFENG);
      event.addDarkLatex(ChangedTransfurVariants.DARK_DRAGON);
      event.addWhiteLatex(ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF);
      event.addWhiteLatex(ChangedTransfurVariants.LATEX_MUTANT_BLOODCELL_WOLF);
      event.addWhiteLatex(ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF_PUP);
      event.addAquatic(ChangedTransfurVariants.LATEX_ORCA);
      event.addAquatic(ChangedTransfurVariants.LATEX_SHARK);
      event.addAquatic(ChangedTransfurVariants.LATEX_SHARK_FUSION_MALE);
      event.addAquatic(ChangedTransfurVariants.LATEX_SHARK_FUSION_FEMALE);
      event.addAquatic(ChangedTransfurVariants.LATEX_MERMAID_SHARK);
      event.addAquatic(ChangedTransfurVariants.LATEX_SIREN);
      event.addAquatic(ChangedTransfurVariants.LATEX_MANTA_RAY_MALE);
      event.addAquatic(ChangedTransfurVariants.LATEX_MANTA_RAY_FEMALE);
      event.addAerial(ChangedTransfurVariants.DARK_DRAGON);
      event.addAerial(ChangedTransfurVariants.DARK_LATEX_YUFENG);
      event.addAerial(ChangedTransfurVariants.DARK_LATEX_DOUBLE_YUFENG);
      event.addAerial(ChangedTransfurVariants.LATEX_GOLDEN_DRAGON);
      event.addAerial(ChangedTransfurVariants.LATEX_PINK_YUIN_DRAGON);
      event.addAerial(ChangedTransfurVariants.LATEX_RED_DRAGON);
      event.addGendered(ChangedTransfurVariants.DARK_LATEX_WOLF_MALE);
      event.addGendered(ChangedTransfurVariants.DARK_LATEX_WOLF_FEMALE);
      event.addGendered(ChangedTransfurVariants.GAS_WOLF_MALE);
      event.addGendered(ChangedTransfurVariants.GAS_WOLF_FEMALE);
      event.addGendered(ChangedTransfurVariants.PHAGE_LATEX_WOLF_MALE);
      event.addGendered(ChangedTransfurVariants.PHAGE_LATEX_WOLF_FEMALE);
      event.addGendered(ChangedTransfurVariants.WHITE_LATEX_WOLF_MALE);
      event.addGendered(ChangedTransfurVariants.WHITE_LATEX_WOLF_FEMALE);
      event.addGendered(ChangedTransfurVariants.WHITE_WOLF_MALE);
      event.addGendered(ChangedTransfurVariants.WHITE_WOLF_FEMALE);
      event.addGendered(ChangedTransfurVariants.LATEX_RABBIT_MALE);
      event.addGendered(ChangedTransfurVariants.LATEX_RABBIT_FEMALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SQUID_DOG_MALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SQUID_DOG_FEMALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SNOW_LEOPARD_MALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SNOW_LEOPARD_FEMALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SHARK_FUSION_MALE);
      event.addGendered(ChangedTransfurVariants.LATEX_SHARK_FUSION_FEMALE);
      event.addGendered(ChangedTransfurVariants.LATEX_MERMAID_SHARK);
      event.addGendered(ChangedTransfurVariants.LATEX_SIREN);
      event.addGendered(ChangedTransfurVariants.LATEX_MANTA_RAY_MALE);
      event.addGendered(ChangedTransfurVariants.LATEX_MANTA_RAY_FEMALE);
   }

   public static void registerCategories(RegisterRecipeBookCategoriesEvent event) {
      Map<RecipeBookCategories, Set<ResourceLocation>> sortedVariants = (Map<RecipeBookCategories, Set<ResourceLocation>>)Util.make(
         new HashMap(), map -> {
            map.put(INFUSER_DARK_LATEX, new HashSet());
            map.put(INFUSER_WHITE_LATEX, new HashSet());
            map.put(INFUSER_AQUATIC, new HashSet());
            map.put(INFUSER_AERIAL, new HashSet());
            map.put(INFUSER_GENDERED, new HashSet());
         }
      );
      RecipeCategories.GatherVariantCategoriesEvent gatherEvent = new RecipeCategories.GatherVariantCategoriesEvent(sortedVariants);
      addVariantsToCategories(gatherEvent);
      Changed.postModLoadingEvent(gatherEvent);
      // TODO(stage-7): restore registerTypeCategories for ChangedRecipeTypes.INFUSER_BOOK once enumExtensions is configured.
      /*
      registerTypeCategories(
         event,
         ChangedRecipeTypes.INFUSER_BOOK,
         (RecipeType)ChangedRecipeTypes.INFUSER_RECIPE.get(),
         INFUSER_SEARCH,
         ImmutableList.of(INFUSER_SEARCH, INFUSER_DARK_LATEX, INFUSER_WHITE_LATEX, INFUSER_AQUATIC, INFUSER_AERIAL, INFUSER_GENDERED),
         recipe -> {
            ResourceLocation form = recipe.gendered ? ResourceLocation.parse(recipe.form + "/male") : recipe.form;
            TransfurVariant<?> variant = (TransfurVariant<?>)ChangedRegistry.TRANSFUR_VARIANT.get().get(form);
            List<RecipeBookCategories> categories = new ArrayList<>();
            if (variant == null) {
               return categories;
            } else {
               sortedVariants.entrySet().stream().filter(entry -> entry.getValue().contains(form)).map(Entry::getKey).forEach(categories::add);
               return categories;
            }
         }
      );
      */
      registerCategoriesFinder(event, RecipeType.CRAFTING, RecipeBookCategories.CRAFTING_SEARCH, recipe -> {
         RegistryAccess registryAccess = Minecraft.getInstance().level.registryAccess();
         List<RecipeBookCategories> categories = new ArrayList<>();
         if (recipe.getResultItem(registryAccess).getItem() instanceof AbdomenArmor) {
            categories.add(RecipeBookCategories.CRAFTING_EQUIPMENT);
         } else if (recipe.getResultItem(registryAccess).getItem() instanceof TscWeapon) {
            categories.add(RecipeBookCategories.CRAFTING_EQUIPMENT);
         }

         return categories;
      });
   }

   public static class GatherVariantCategoriesEvent extends Event implements IModBusEvent {
      private final Map<RecipeBookCategories, Set<ResourceLocation>> variantCategories;

      public GatherVariantCategoriesEvent(Map<RecipeBookCategories, Set<ResourceLocation>> variantCategories) {
         this.variantCategories = variantCategories;
      }

      public void add(RecipeBookCategories category, DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.variantCategories.computeIfAbsent(category, local -> new HashSet<>()).add(delegate.getId());
      }

      public void add(RecipeBookCategories category, ResourceLocation name) {
         this.variantCategories.computeIfAbsent(category, local -> new HashSet<>()).add(name);
      }

      public void addDarkLatex(DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.add(RecipeCategories.INFUSER_DARK_LATEX, delegate);
      }

      public void addDarkLatex(ResourceLocation name) {
         this.add(RecipeCategories.INFUSER_DARK_LATEX, name);
      }

      public void addWhiteLatex(DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.add(RecipeCategories.INFUSER_WHITE_LATEX, delegate);
      }

      public void addWhiteLatex(ResourceLocation name) {
         this.add(RecipeCategories.INFUSER_WHITE_LATEX, name);
      }

      public void addAquatic(DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.add(RecipeCategories.INFUSER_AQUATIC, delegate);
      }

      public void addAquatic(ResourceLocation name) {
         this.add(RecipeCategories.INFUSER_AQUATIC, name);
      }

      public void addAerial(DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.add(RecipeCategories.INFUSER_AERIAL, delegate);
      }

      public void addAerial(ResourceLocation name) {
         this.add(RecipeCategories.INFUSER_AERIAL, name);
      }

      public void addGendered(DeferredHolder<TransfurVariant<?>, ? extends TransfurVariant<?>> delegate) {
         this.add(RecipeCategories.INFUSER_GENDERED, delegate);
      }

      public void addGendered(ResourceLocation name) {
         this.add(RecipeCategories.INFUSER_GENDERED, name);
      }

      public boolean isCancelable() {
         return false;
      }
   }
}
