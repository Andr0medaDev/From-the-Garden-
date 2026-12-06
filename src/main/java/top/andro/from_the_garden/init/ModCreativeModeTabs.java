package top.andro.from_the_garden.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.andro.from_the_garden.FromTheGarden;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FromTheGarden.MOD_ID);

    public static final Supplier<CreativeModeTab> FROM_THE_GARDEN_TAB = CREATIVE_MODE_TAB.register("from_the_garden",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.LEMON.get()))
                    .title(Component.translatable("creativetab.from_the_garden.from_the_garden"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.STOVE);
                        output.accept(ModItems.TOMATO);
                        output.accept(ModItems.LEMON);
                        output.accept(ModItems.STRAWBERRY);
                        output.accept(ModItems.CHICKPEAS);
                        output.accept(ModItems.CHILI_PEPPER);
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}