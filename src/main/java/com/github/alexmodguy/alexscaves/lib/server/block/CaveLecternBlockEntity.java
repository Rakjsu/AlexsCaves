package com.github.alexmodguy.alexscaves.lib.server.block;

import net.minecraft.core.HolderLookup;
import com.github.alexmodguy.alexscaves.lib.CaveLib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class CaveLecternBlockEntity extends BlockEntity implements Clearable, MenuProvider {
    private ItemStack book = ItemStack.EMPTY;

    private final Container bookAccess = new Container() {
        public int getContainerSize() {
            return 1;
        }

        public boolean isEmpty() {
            return CaveLecternBlockEntity.this.book.isEmpty();
        }

        public ItemStack getItem(int i) {
            return i == 0 ? CaveLecternBlockEntity.this.book : ItemStack.EMPTY;
        }

        public ItemStack removeItem(int i, int j) {
            if (i == 0) {
                ItemStack itemstack = CaveLecternBlockEntity.this.book.split(j);
                if (CaveLecternBlockEntity.this.book.isEmpty()) {
                    CaveLecternBlockEntity.this.onBookItemRemove();
                }

                return itemstack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        public ItemStack removeItemNoUpdate(int i) {
            if (i == 0) {
                ItemStack itemstack = CaveLecternBlockEntity.this.book;
                CaveLecternBlockEntity.this.book = ItemStack.EMPTY;
                CaveLecternBlockEntity.this.onBookItemRemove();
                return itemstack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        public void setItem(int i, ItemStack stack) {
        }

        public int getMaxStackSize() {
            return 1;
        }

        public void setChanged() {
            CaveLecternBlockEntity.this.setChanged();
        }

        public boolean stillValid(Player p_59588_) {
            if (CaveLecternBlockEntity.this.level.getBlockEntity(CaveLecternBlockEntity.this.worldPosition) != CaveLecternBlockEntity.this) {
                return false;
            } else {
                return p_59588_.distanceToSqr((double) CaveLecternBlockEntity.this.worldPosition.getX() + 0.5D, (double) CaveLecternBlockEntity.this.worldPosition.getY() + 0.5D, (double) CaveLecternBlockEntity.this.worldPosition.getZ() + 0.5D) > 64.0D ? false : CaveLecternBlockEntity.this.hasBook();
            }
        }

        public boolean canPlaceItem(int i, ItemStack stack) {
            return false;
        }

        public void clearContent() {
        }
    };
    //dummy container for page turning
    private final ContainerData dataAccess = new ContainerData() {
        public int get(int i) {
            return 0;
        }

        public void set(int i, int j) {
        }

        public int getCount() {
            return 1;
        }
    };

    public CaveLecternBlockEntity(BlockPos pos, BlockState state) {
        super(CaveLib.LECTERN_BE.get(), pos, state);
    }

    public ItemStack getBook() {
        return this.book;
    }

    public boolean hasBook() {
        return LecternBooks.isLecternBook(book);
    }

    public void setBook(ItemStack stack) {
        this.setBook(stack, null);
    }

    void onBookItemRemove() {
        LecternBlock.resetBookState(null, this.getLevel(), this.getBlockPos(), this.getBlockState(), false);
    }

    public void setBook(ItemStack itemStack, @Nullable Player player) {
        this.book = itemStack;
        this.setChanged();
    }

    public int getRedstoneSignal() {
        return this.hasBook() ? 1 : 0;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.book = input.read("Book", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.getBook().isEmpty()) {
            output.store("Book", ItemStack.CODEC, this.getBook());
        }
    }

    public void clearContent() {
        this.setBook(ItemStack.EMPTY);
    }

    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new LecternMenu(i, this.bookAccess, this.dataAccess);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public Component getDisplayName() {
        return Component.translatable("container.lectern");
    }
}