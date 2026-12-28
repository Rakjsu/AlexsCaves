package com.github.alexmodguy.alexscaves.server.recipe;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

import java.util.List;

public class NuclearFurnaceRecipe extends AbstractCookingRecipe {

    // same as the vanilla cooking codec, but the cooking time still defaults to 100
    public static final MapCodec<NuclearFurnaceRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter((NuclearFurnaceRecipe recipe) -> recipe.commonInfo),
                    AbstractCookingRecipe.CookingBookInfo.MAP_CODEC.forGetter((NuclearFurnaceRecipe recipe) -> recipe.bookInfo),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter((NuclearFurnaceRecipe recipe) -> recipe.result()),
                    Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(AbstractCookingRecipe::experience),
                    Codec.INT.optionalFieldOf("cookingtime", 100).forGetter(AbstractCookingRecipe::cookingTime)
            ).apply(instance, NuclearFurnaceRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, NuclearFurnaceRecipe> STREAM_CODEC = AbstractCookingRecipe.cookingStreamCodec(NuclearFurnaceRecipe::new);

    public NuclearFurnaceRecipe(Recipe.CommonInfo commonInfo, AbstractCookingRecipe.CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
    }

    @Override
    protected Item furnaceIcon() {
        return ACBlockRegistry.NUCLEAR_FURNACE.get().asItem();
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<NuclearFurnaceRecipe> getSerializer() {
        return (RecipeSerializer<NuclearFurnaceRecipe>) ACRecipeRegistry.NUCLEAR_FURNACE.get();
    }

    @Override
    public RecipeType<NuclearFurnaceRecipe> getType() {
        return ACRecipeRegistry.NUCLEAR_FURNACE_TYPE.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }

    // never listed in the vanilla furnace recipe book
    @Override
    public List<RecipeDisplay> display() {
        return List.of();
    }
}
