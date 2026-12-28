package com.github.alexmodguy.alexscaves.client;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import javax.annotation.Nullable;

/** Recipes no longer exist on the client unless the server is asked to send them (see OnDatapackSyncEvent). */
public class ClientRecipes {

    private static RecipeMap recipes = RecipeMap.EMPTY;

    public static void onRecipesReceived(RecipesReceivedEvent event) {
        recipes = event.getRecipeMap();
    }

    public static RecipeMap getAll() {
        return recipes;
    }

    @Nullable
    public static RecipeHolder<?> byId(Identifier id) {
        return recipes.byKey(ResourceKey.create(Registries.RECIPE, id));
    }
}
