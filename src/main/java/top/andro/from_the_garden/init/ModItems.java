package top.andro.from_the_garden.init;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.andro.from_the_garden.Reference;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Reference.MOD_ID);

    public static final DeferredItem<Item> TOMATO = ITEMS.register("tomato", () -> new Item(new Item.Properties().food(ModFoods.TOMATO)));
    public static final DeferredItem<Item> LEMON = ITEMS.register("lemon", () -> new Item(new Item.Properties().food(ModFoods.LEMON)));
    public static final DeferredItem<Item> STRAWBERRY = ITEMS.register("strawberry", () -> new Item(new Item.Properties().food(ModFoods.STRAWBERRY)));
    public static final DeferredItem<Item> CHICKPEAS = ITEMS.register("chickpeas", () -> new Item(new Item.Properties().food(ModFoods.CHICKPEAS)));
    public static final DeferredItem<Item> CHILI_PEPPER = ITEMS.register("chili_pepper", () -> new Item(new Item.Properties().food(ModFoods.CHILI_PEPPER)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}