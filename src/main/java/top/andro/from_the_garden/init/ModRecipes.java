package top.andro.from_the_garden.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.andro.from_the_garden.FromTheGarden;
import top.andro.from_the_garden.recipe.StoveRecipe;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FromTheGarden.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, FromTheGarden.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StoveRecipe>> STOVE_SERIALIZER =
            SERIALIZERS.register("stove", StoveRecipe.Serializer::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<StoveRecipe>> STOVE_TYPE =
            TYPES.register("stove", () -> new RecipeType<StoveRecipe>() {
                @Override
                public String toString() {
                    return "stove";
                }
            });

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }

}
