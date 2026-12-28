package com.github.alexmodguy.alexscaves.lib.server.block;

import com.github.alexmodguy.alexscaves.lib.CaveLib;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class LecternBooks {

    public static Map<Identifier, BookData> BOOKS = new HashMap<>();

    public static boolean isLecternBook(ItemStack stack){
        return BOOKS.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static class BookData{
        int bindingColor;
        int pageColor;

        public BookData(int bindingColor, int pageColor) {
            this.bindingColor = bindingColor;
            this.pageColor = pageColor;
        }

        public int getBindingColor() {
            return bindingColor;
        }

        public int getPageColor() {
            return pageColor;
        }
    }
}
