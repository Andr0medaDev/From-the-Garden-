package top.andro.from_the_garden.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import top.andro.from_the_garden.FromTheGarden;
import top.andro.from_the_garden.init.ModItems;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FromTheGarden.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.TOMATO.get());
        basicItem(ModItems.LEMON.get());
        basicItem(ModItems.STRAWBERRY.get());
        basicItem(ModItems.CHICKPEAS.get());
        basicItem(ModItems.CHILI_PEPPER.get());
    }

    public void evenSimplerBlockItem(DeferredBlock<Block> block) {
        this.withExistingParent(FromTheGarden.MOD_ID + ":" + BuiltInRegistries.BLOCK.getKey(block.get()).getPath(),
                modLoc("block/" + BuiltInRegistries.BLOCK.getKey(block.get()).getPath()));
    }
}