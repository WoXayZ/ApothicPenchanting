package com.woxayz.apothicpenchanting.table;

import com.woxayz.apothicpenchanting.ApothicPenchanting;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;

/** Books left in the ingredient slot, stored on the table. */
public final class StoredBooks {
    public static final Capability<Holder> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    private static final ResourceLocation ID = new ResourceLocation(ApothicPenchanting.MOD_ID, "stored_books");

    private StoredBooks() {}

    public static void registerCapability(RegisterCapabilitiesEvent event) {
        event.register(Holder.class);
    }

    public static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof EnchantmentTableBlockEntity) {
            event.addCapability(ID, new Provider());
        }
    }

    public static ItemStack get(EnchantmentTableBlockEntity table) {
        return table.getCapability(CAPABILITY).map(holder -> holder.stack.copy()).orElse(ItemStack.EMPTY);
    }

    public static void set(EnchantmentTableBlockEntity table, ItemStack stack) {
        table.getCapability(CAPABILITY).ifPresent(holder -> holder.stack = stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        table.setChanged();
    }

    public static ItemStack remove(EnchantmentTableBlockEntity table) {
        ItemStack stack = get(table);
        set(table, ItemStack.EMPTY);
        return stack;
    }

    public static final class Holder {
        private ItemStack stack = ItemStack.EMPTY;
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final Holder holder = new Holder();
        private final LazyOptional<Holder> optional = LazyOptional.of(() -> holder);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return holder.stack.save(new CompoundTag());
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            holder.stack = ItemStack.of(nbt);
        }
    }
}
