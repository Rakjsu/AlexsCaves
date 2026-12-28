package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientRecipes;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.recipe.RecipeCaveMap;
import com.github.alexmodguy.alexscaves.lib.recipe.SpecialRecipeInGuideBook;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class CraftingRecipeWidget extends BookWidget {

    @Expose
    @SerializedName("recipe_id")
    private String recipeId;
    @Expose
    private boolean sepia;

    @Expose(serialize = false, deserialize = false)
    private Recipe<?> recipe;

    private static final int GRID_TEXTURE_SIZE = 64;

    @Expose(serialize = false, deserialize = false)
    private boolean smelting = false;

    private static final Identifier CRAFTING_GRID_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/gui/book/crafting_grid.png");
    private static final Identifier SMELTING_GRID_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/gui/book/smelting_grid.png");

    public CraftingRecipeWidget(int displayPage, String recipeId, boolean sepia, int x, int y, float scale) {
        super(displayPage, Type.CRAFTING_RECIPE, x, y, scale);
        this.recipeId = recipeId;
        this.sepia = sepia;
    }

    public void render(PoseStack poseStack, MultiBufferSource bufferSource, float partialTicks, boolean onFlippingPage) {
        if (recipe == null && recipeId != null) {
            recipe = getRecipeByName(recipeId);
            if(recipe instanceof AbstractCookingRecipe){
                smelting = true;
            }
        }
        if(recipe != null){
            float itemScale = 16.0F;
            float playerTicks = Minecraft.getInstance().player.tickCount;
            VertexConsumer vertexconsumer = bufferSource.getBuffer(ACRenderTypes.getBookWidget(smelting ? SMELTING_GRID_TEXTURE : CRAFTING_GRID_TEXTURE, sepia));
            poseStack.pushPose();
            poseStack.translate(getX(), getY(), 0);
            poseStack.scale(getScale(), getScale(), 1);
            poseStack.pushPose();
            poseStack.scale(1.5F, 1.5F, 1);
            PoseStack.Pose posestack$pose = poseStack.last();
            Matrix4f matrix4f = posestack$pose.pose();
            Matrix3f matrix3f = posestack$pose.normal();
            float scaledU1 = 55 / (float)GRID_TEXTURE_SIZE;
            float scaledV1 = 37 / (float)GRID_TEXTURE_SIZE;
            float texWidth = 55 / 2F;
            float texHeight = 37 / 2F;
            vertexconsumer.addVertex(matrix4f, -texWidth, -texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(0, 0).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, texWidth, -texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(scaledU1, 0).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, texWidth, texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(scaledU1, scaledV1).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, -texWidth, texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(0, scaledV1).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            poseStack.popPose();


            if(smelting){
                poseStack.pushPose();
                poseStack.translate(43, -15, 0);
                poseStack.scale(1.35F, 1.35F, 1);
                ItemWidget.renderItem(getResult(), poseStack, bufferSource, sepia, itemScale * 1.25F);
                poseStack.popPose();

                ItemStack stack = getDisplayedStack(((AbstractCookingRecipe) recipe).input().display(), playerTicks);

                poseStack.pushPose();
                poseStack.translate(-27.5F, -12.5F, 0);
                ItemWidget.renderItem(stack, poseStack, bufferSource, sepia, itemScale);
                poseStack.popPose();

            }else{
                poseStack.pushPose();
                poseStack.translate(57, 2, 0);
                poseStack.scale(1.35F, 1.35F, 1);
                ItemWidget.renderItem(getResult(), poseStack, bufferSource, sepia, itemScale * 1.25F);
                poseStack.popPose();

                List<SlotDisplay> ingredients = getIngredients();
                int width = 3;
                int height = 3;
                if(recipe instanceof ShapedRecipe shapedRecipe){
                    width = shapedRecipe.getWidth();
                    height = shapedRecipe.getHeight();
                }
                int renderY = 0;
                int renderX = 0;
                for (int i = 0; i < ingredients.size(); i++) {
                    ItemStack stack = getDisplayedStack(ingredients.get(i), playerTicks);
                    if(i % width == 0){
                        if(i != 0){
                            renderY++;
                        }
                        renderX = 0;
                    }else{
                        renderX++;
                    }
                    if (!stack.isEmpty()) {
                        poseStack.pushPose();
                        poseStack.translate(-33 + renderX * 18.75F, -18.5F + renderY * 19.5F, 0);
                        ItemWidget.renderItem(stack, poseStack, bufferSource, sepia, itemScale);
                        poseStack.popPose();
                    }
                }
            }
            poseStack.popPose();
        }
    }

    private List<SlotDisplay> getIngredients() {
        if (recipe instanceof SpecialRecipeInGuideBook special) {
            return special.getDisplayIngredients().stream().map(Ingredient::display).toList();
        }
        if (recipe instanceof ShapedRecipe shapedRecipe) {
            return shapedRecipe.getIngredients().stream().map(Ingredient::optionalIngredientToDisplay).toList();
        }
        return recipe.placementInfo().ingredients().stream().map(Ingredient::display).toList();
    }

    private ItemStack getResult() {
        if (recipe instanceof SpecialRecipeInGuideBook special) {
            NonNullList<ItemStack> stacks = NonNullList.create();
            getIngredients().forEach(display -> stacks.add(getDisplayedStack(display, 0)));
            ItemStack result = special.getDisplayResultFor(stacks);
            return result.isEmpty() && recipe instanceof RecipeCaveMap ? new ItemStack(ACItemRegistry.CAVE_MAP.get()) : result;
        }
        for (RecipeDisplay display : recipe.display()) {
            return display.result().resolveForFirstStack(getDisplayContext());
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack getDisplayedStack(SlotDisplay display, float playerTicks) {
        List<ItemStack> stacks = display.resolveForStacks(getDisplayContext());
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get((int) ((playerTicks / 20F) % stacks.size()));
    }

    private static ContextMap getDisplayContext() {
        return SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
    }

    private Recipe<?> getRecipeByName(String registryName) {
        try {
            RecipeHolder<?> holder = ClientRecipes.byId(Identifier.parse(registryName));
            if (holder != null) {
                return holder.value();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
