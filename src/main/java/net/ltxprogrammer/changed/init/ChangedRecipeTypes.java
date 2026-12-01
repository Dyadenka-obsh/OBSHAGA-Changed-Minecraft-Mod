package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.recipe.InfuserRecipe;
import net.ltxprogrammer.changed.recipe.PurifierRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_TYPE, Changed.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<InfuserRecipe>> INFUSER_RECIPE = register("infuser");
    public static final DeferredHolder<RecipeType<?>, RecipeType<PurifierRecipe>> PURIFIER_RECIPE = register("purifier");
    // TODO(stage-7): register INFUSER_BOOK (RecipeBookType via NeoForge enumExtensions) if needed.

    private static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> register(String name) {
        return REGISTRY.register(name, () -> new RecipeType<T>() {
            @Override
            public String toString() {
                return Changed.modResourceStr(name);
            }
        });
    }
}
