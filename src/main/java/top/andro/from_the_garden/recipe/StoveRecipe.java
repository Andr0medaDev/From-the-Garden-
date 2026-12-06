package top.andro.from_the_garden.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import top.andro.from_the_garden.init.ModRecipes;

public record StoveRecipe(/*NonNullList<Ingredient> ingredients*/ Ingredient inputItem, ItemStack output) implements Recipe<StoveRecipeInput> {
    @Override
    public NonNullList<Ingredient> getIngredients() {
        //return this.ingredients;
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(inputItem);
        return list;
    }

    @Override
    public boolean matches(StoveRecipeInput stoveRecipeInput, Level level) {
        if(level.isClientSide()) {
            return false;
        }

        /*for (int i = 0; i < ingredients.size(); i++) {
            if (!ingredients.get(i).test(input.getItem(i))) {
                return false;
            }
        }
        return true;*/
        return inputItem.test(stoveRecipeInput.getItem(0));
    }

    @Override
    public ItemStack assemble(StoveRecipeInput input, HolderLookup.Provider registries) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STOVE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.STOVE_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<StoveRecipe> {
        public static final MapCodec<StoveRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(StoveRecipe::inputItem),
                ItemStack.CODEC.fieldOf("result").forGetter(StoveRecipe::output)
        ).apply(inst, StoveRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, StoveRecipe::inputItem,
                        ItemStack.STREAM_CODEC, StoveRecipe::output,
                        StoveRecipe::new);

        @Override
        public MapCodec<StoveRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
