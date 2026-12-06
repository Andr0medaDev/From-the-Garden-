package top.andro.from_the_garden.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import top.andro.from_the_garden.client.screen.StoveMenu;
import top.andro.from_the_garden.init.ModBlockEntities;
import top.andro.from_the_garden.init.ModItems;
import top.andro.from_the_garden.init.ModRecipes;
import top.andro.from_the_garden.recipe.StoveRecipe;
import top.andro.from_the_garden.recipe.StoveRecipeInput;

import java.util.Optional;


public class StoveBlockEntity extends BlockEntity implements MenuProvider {

    public final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if(!level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };

    private static final int INPUT_SLOT_1 = 0;
    private static final int INPUT_SLOT_2 = 1;
    private static final int INPUT_SLOT_3 = 2;
    private static final int INPUT_SLOT_4 = 3;
    private static final int OUTPUT_SLOT_1 = 4;
    private static final int OUTPUT_SLOT_2 = 5;
    private static final int OUTPUT_SLOT_3 = 6;
    private static final int OUTPUT_SLOT_4 = 7;


    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 72;

    public StoveBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.STOVE_BE.get(), pos, blockState);
        data = new ContainerData() {
            @Override
            public int get(int i) {
                return switch (i) {
                    case 0 -> StoveBlockEntity.this.progress;
                    case 1 -> StoveBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int i, int value) {
                switch (i) {
                    case 0: StoveBlockEntity.this.progress = value;
                    case 1: StoveBlockEntity.this.maxProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.from_the_garden.stove");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new StoveMenu(i, inventory, this, this.data);
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("inventory", itemHandler.serializeNBT(registries));
        tag.putInt("stove.progress", progress);
        tag.putInt("stove.max_progress", maxProgress);

        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        itemHandler.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("stove.progress");
        maxProgress = tag.getInt("stove.max_progress");
    }

    public void tick(Level level, BlockPos blockPos, BlockState blockState) {
        if(hasRecipe()) {
            increaseCraftingProgress();
            setChanged(level, blockPos, blockState);

            if(hasCraftingFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
        }

    }

    private void craftItem() {
        Optional<RecipeHolder<StoveRecipe>> recipe = getCurrentRecipe();
        ItemStack output = recipe.get().value().output();

        this.itemHandler.extractItem(INPUT_SLOT_1, 1, false);
        this.itemHandler.extractItem(INPUT_SLOT_2, 1, false);
        this.itemHandler.extractItem(INPUT_SLOT_3, 1, false);
        this.itemHandler.extractItem(INPUT_SLOT_4, 1, false);

        itemHandler.setStackInSlot(OUTPUT_SLOT_1, new ItemStack(output.getItem(),
                itemHandler.getStackInSlot(OUTPUT_SLOT_1).getCount() + output.getCount()));
        itemHandler.setStackInSlot(OUTPUT_SLOT_2, new ItemStack(output.getItem(),
                itemHandler.getStackInSlot(OUTPUT_SLOT_2).getCount() + output.getCount()));
        itemHandler.setStackInSlot(OUTPUT_SLOT_3, new ItemStack(output.getItem(),
                itemHandler.getStackInSlot(OUTPUT_SLOT_3).getCount() + output.getCount()));
        itemHandler.setStackInSlot(OUTPUT_SLOT_4, new ItemStack(output.getItem(),
                itemHandler.getStackInSlot(OUTPUT_SLOT_4).getCount() + output.getCount()));
    }

    private void resetProgress() {
        progress = 0;
        maxProgress = 72;
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<StoveRecipe>> recipe = getCurrentRecipe();
        if(recipe.isEmpty()) {
            return false;
        }

        ItemStack output = recipe.get().value().output();
        return canInsertAmountIntoOutputSlot(output.getCount()) && canInsertItemIntoOutputSlot(output);
    }

    private Optional<RecipeHolder<StoveRecipe>> getCurrentRecipe() {
        return this.level.getRecipeManager()
                .getRecipeFor(ModRecipes.STOVE_TYPE.get(), new StoveRecipeInput(itemHandler.getStackInSlot(INPUT_SLOT_1)), level);
    }

    private boolean hasCraftingFinished() {
        return this.progress >= this.maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private boolean canInsertItemIntoOutputSlot(ItemStack output) {
        return itemHandler.getStackInSlot(OUTPUT_SLOT_1).isEmpty() || itemHandler.getStackInSlot(OUTPUT_SLOT_1).getItem() == output.getItem() ||
                itemHandler.getStackInSlot(OUTPUT_SLOT_2).isEmpty() || itemHandler.getStackInSlot(OUTPUT_SLOT_2).getItem() == output.getItem() ||
                itemHandler.getStackInSlot(OUTPUT_SLOT_3).isEmpty() || itemHandler.getStackInSlot(OUTPUT_SLOT_3).getItem() == output.getItem() ||
                itemHandler.getStackInSlot(OUTPUT_SLOT_4).isEmpty() || itemHandler.getStackInSlot(OUTPUT_SLOT_4).getItem() == output.getItem();
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        return this.itemHandler.getStackInSlot(OUTPUT_SLOT_1).getCount() + count <= this.itemHandler.getStackInSlot(OUTPUT_SLOT_1).getMaxStackSize() ||
                this.itemHandler.getStackInSlot(OUTPUT_SLOT_2).getCount() + count <= this.itemHandler.getStackInSlot(OUTPUT_SLOT_2).getMaxStackSize() ||
                this.itemHandler.getStackInSlot(OUTPUT_SLOT_3).getCount() + count <= this.itemHandler.getStackInSlot(OUTPUT_SLOT_3).getMaxStackSize() ||
                this.itemHandler.getStackInSlot(OUTPUT_SLOT_4).getCount() + count <= this.itemHandler.getStackInSlot(OUTPUT_SLOT_4).getMaxStackSize();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
