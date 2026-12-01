package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.recipe.ContainerFillingRecipe;
import net.ltxprogrammer.changed.recipe.InfuserRecipe;
import net.ltxprogrammer.changed.recipe.PurifierRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Changed.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InfuserRecipe>> INFUSER_RECIPE = REGISTRY.register(
        "infuser", InfuserRecipe.Serializer::new
    );
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PurifierRecipe>> PURIFIER_RECIPE = REGISTRY.register(
        "purifier", PurifierRecipe.Serializer::new
    );
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ContainerFillingRecipe>> CONTAINER_FILL_RECIPE = REGISTRY.register(
        "crafting_container_fill", ContainerFillingRecipe.Serializer::new
    );
}
