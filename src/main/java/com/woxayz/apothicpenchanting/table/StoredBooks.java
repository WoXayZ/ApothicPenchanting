package com.woxayz.apothicpenchanting.table;

import com.woxayz.apothicpenchanting.ApothicPenchanting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;

/** Books left in the ingredient slot, stored on the table the way Apothic stores lapis. */
public final class StoredBooks {
    private StoredBooks() {}

    public static ItemStack get(EnchantingTableBlockEntity table) {
        return table.getData(ApothicPenchanting.STORED_BOOKS.get()).copy();
    }

    public static void set(EnchantingTableBlockEntity table, ItemStack stack) {
        if (stack.isEmpty()) {
            table.removeData(ApothicPenchanting.STORED_BOOKS.get());
        } else {
            table.setData(ApothicPenchanting.STORED_BOOKS.get(), stack.copy());
        }
    }

    public static ItemStack remove(EnchantingTableBlockEntity table) {
        ItemStack stack = get(table);
        table.removeData(ApothicPenchanting.STORED_BOOKS.get());
        return stack;
    }
}
