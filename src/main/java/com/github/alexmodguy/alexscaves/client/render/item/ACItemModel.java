package com.github.alexmodguy.alexscaves.client.render.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import javax.annotation.Nullable;

/**
 * Item model drawn by {@link ACItemstackRenderer}. The vanilla "special" model does not tell its renderer where the
 * item is being displayed, and most of ours look different in the hand.
 */
public class ACItemModel implements ItemModel {

    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    public ACItemModel(ModelRenderProperties properties, Matrix4fc transformation) {
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(item.getItem());
        output.appendModelIdentityElement(item.getComponentsPatch());
        output.setAnimated();
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        if (item.hasFoil()) {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            output.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
        }
        ACItemstackRenderer.Argument argument = new ACItemstackRenderer.Argument(item, displayContext);
        layer.setExtents(() -> ACItemstackRenderer.getExtents(argument));
        layer.setLocalTransform(this.transformation);
        layer.setupSpecialModel(ACItemstackRenderer.INSTANCE, argument);
        this.properties.applyToLayer(layer, displayContext);
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)).apply(i, Unbaked::new));

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(this.base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel model = baker.getModel(this.base);
            return new ACItemModel(ModelRenderProperties.fromResolvedModel(baker, model, model.getTopTextureSlots()), new Matrix4f(transformation));
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
