package com.github.alexmodguy.alexscaves.compat.jei;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientRecipes;
import com.github.alexmodguy.alexscaves.client.gui.SpelunkeryTableScreen;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.blockentity.NuclearFurnaceBlockEntity;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@JeiPlugin
public class AlexsCavesPlugin implements IModPlugin {
    public static final Identifier MOD = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, AlexsCaves.MODID);
    public static final IRecipeType<SpelunkeryTableRecipe> SPELUNKERY_TABLE_RECIPE_TYPE = IRecipeType.create(AlexsCaves.MODID, "spelunkery_table", SpelunkeryTableRecipe.class);
    public static final IRecipeType<AbstractCookingRecipe> NUCLEAR_FURNACE_RECIPE_TYPE = IRecipeType.create(AlexsCaves.MODID, "nuclear_furnace", AbstractCookingRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return MOD;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IJeiHelpers jeiHelpers = registration.getJeiHelpers();
        IGuiHelper guiHelper = jeiHelpers.getGuiHelper();
        registration.addRecipeCategories(new SpelunkeryTableRecipeCategory(guiHelper));
        registration.addRecipeCategories(new NuclearFurnaceRecipeCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SPELUNKERY_TABLE_RECIPE_TYPE, ACRecipeMaker.createSpelunkeryTableRecipes());
        registration.addRecipes(RecipeTypes.CRAFTING, ACRecipeMaker.createCaveMapRecipes());
        if(Minecraft.getInstance().level != null){
            // byType returns RecipeHolders, extract the actual recipes
            List<AbstractCookingRecipe> abstractCookingRecipeList = new ArrayList<>();
            for (RecipeHolder<? extends AbstractCookingRecipe> holder : ClientRecipes.getAll().byType(NuclearFurnaceBlockEntity.getRecipeType())) {
                abstractCookingRecipeList.add(holder.value());
            }
            registration.addRecipes(NUCLEAR_FURNACE_RECIPE_TYPE, abstractCookingRecipeList);
        }
    }

    @Override
    public void registerRuntime(IRuntimeRegistration registration) {
        if(Minecraft.getInstance().level != null){
            RecipeHolder<?> alexMealRecipeHolder = ClientRecipes.byId(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "alex_meal"));
            if(alexMealRecipeHolder != null && alexMealRecipeHolder.value() instanceof CraftingRecipe){
                @SuppressWarnings("unchecked")
                RecipeHolder<CraftingRecipe> craftingHolder = (RecipeHolder<CraftingRecipe>) alexMealRecipeHolder;
                registration.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, List.of(craftingHolder));
            }
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(SpelunkeryTableScreen.class, new SpelunkeryTableJEIGuiHandler());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(SPELUNKERY_TABLE_RECIPE_TYPE, new ItemStack(ACBlockRegistry.SPELUNKERY_TABLE.get()));
        registration.addCraftingStation(NUCLEAR_FURNACE_RECIPE_TYPE, new ItemStack(ACBlockRegistry.NUCLEAR_FURNACE_COMPONENT.get()));
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ACItemRegistry.CAVE_TABLET.get(), CaveTabletSubtypeInterpreter.INSTANCE);
        registration.registerSubtypeInterpreter(ACItemRegistry.CAVE_CODEX.get(), CaveTabletSubtypeInterpreter.INSTANCE);
        registration.registerSubtypeInterpreter(ACItemRegistry.CAVE_MAP.get(), CaveMapSubtypeInterpreter.INSTANCE);
        registration.registerSubtypeInterpreter(ACItemRegistry.JELLY_BEAN.get(), JellyBeanSubtypeInterpreter.INSTANCE);
    }
}
