package com.github.alexmodguy.alexscaves.client.render.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.model.layered.*;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.item.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class ACArmorRenderProperties implements IClientItemExtensions {

    private static final Identifier DARKNESS_ARMOR_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/darkness_armor_glow.png");
    private static final Identifier DARKNESS_ARMOR = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/darkness_armor.png");
    private static final Identifier RAINBOUNCE_BOOTS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/rainbounce_boots.png");
    private static final Map<Model<?>, Map<ArmorKey, ArmorModel>> MODELS = new IdentityHashMap<>();

    private record ArmorKey(ModelLayerLocation layer, EquipmentSlot slot) {
    }

    @Override
    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        return equippable != null && original instanceof HumanoidModel<?> humanoidModel ? getArmorModel(itemStack, equippable.slot(), humanoidModel) : original;
    }

    private static Model getArmorModel(ItemStack itemStack, EquipmentSlot slot, HumanoidModel<?> original) {
        ModelLayerLocation layer = getModelLayer(itemStack);
        if (layer == null) {
            return original;
        }
        return MODELS.computeIfAbsent(original, key -> new HashMap<>()).computeIfAbsent(new ArmorKey(layer, slot), key -> new ArmorModel(original, createModel(layer), slot));
    }

    @Nullable
    private static ModelLayerLocation getModelLayer(ItemStack itemStack) {
        if (itemStack.getItem() instanceof PrimordialArmorItem) {
            return ACModelLayers.PRIMORDIAL_ARMOR;
        }
        if (itemStack.getItem() instanceof HazmatArmorItem) {
            return ACModelLayers.HAZMAT_ARMOR;
        }
        if (itemStack.getItem() instanceof DivingArmorItem) {
            return ACModelLayers.DIVING_ARMOR;
        }
        if (itemStack.getItem() instanceof DarknessArmorItem) {
            return ACModelLayers.DARKNESS_ARMOR;
        }
        if (itemStack.getItem() instanceof RainbounceBootsItem) {
            return ACModelLayers.RAINBOUNCE_ARMOR;
        }
        if (itemStack.getItem() instanceof GingerbreadArmorItem) {
            return ACModelLayers.GINGERBREAD_ARMOR;
        }
        return null;
    }

    private static HumanoidModel<?> createModel(ModelLayerLocation layer) {
        ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(layer);
        if (layer == ACModelLayers.PRIMORDIAL_ARMOR) {
            return new PrimordialArmorModel(root);
        }
        if (layer == ACModelLayers.HAZMAT_ARMOR) {
            return new HazmatArmorModel(root);
        }
        if (layer == ACModelLayers.DIVING_ARMOR) {
            return new DivingArmorModel(root);
        }
        if (layer == ACModelLayers.DARKNESS_ARMOR) {
            return new DarknessArmorModel(root);
        }
        if (layer == ACModelLayers.RAINBOUNCE_ARMOR) {
            return new RainbounceArmorModel(root);
        }
        return new GingerbreadArmorModel(root);
    }

    /** Forgets the models, which belong to the renderers and layers of before a resource reload. */
    public static void clearModels() {
        MODELS.clear();
    }

    @Nullable
    @Override
    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier _default) {
        if (stack.getItem() instanceof DarknessArmorItem) {
            return DARKNESS_ARMOR;
        }
        if (stack.getItem() instanceof RainbounceBootsItem) {
            return RAINBOUNCE_BOOTS;
        }
        String name = stack.getItem() instanceof PrimordialArmorItem ? "primordial_armor" : stack.getItem() instanceof HazmatArmorItem ? "hazmat_suit" : stack.getItem() instanceof DivingArmorItem ? "diving_suit" : stack.getItem() instanceof GingerbreadArmorItem ? "gingerbread_armor" : null;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (name == null || equippable == null) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/" + name + (equippable.slot() == EquipmentSlot.LEGS ? "_1.png" : "_0.png"));
    }

    public static void renderCustomArmor(PoseStack poseStack, SubmitNodeCollector collector, int light, ItemStack itemStack, EquipmentSlot slot, HumanoidModel<?> original, HumanoidRenderState state) {
        Model<HumanoidRenderState> armorModel = getArmorModel(itemStack, slot, original);
        if(itemStack.getItem() instanceof DarknessArmorItem){
            submitWithFoil(poseStack, collector, light, itemStack, armorModel, state, RenderTypes.entityTranslucent(DARKNESS_ARMOR));
            collector.order(3).submitModel(armorModel, state, poseStack, ACRenderTypes.getEyesAlphaEnabled(DARKNESS_ARMOR_GLOW), 240, OverlayTexture.NO_OVERLAY, -1, null, 0, null);
        }else if(itemStack.getItem() instanceof RainbounceBootsItem){
            submitWithFoil(poseStack, collector, 240, itemStack, armorModel, state, ACRenderTypes.getTeslaBulb(RAINBOUNCE_BOOTS));
        }
    }

    private static void submitWithFoil(PoseStack poseStack, SubmitNodeCollector collector, int light, ItemStack itemStack, Model<HumanoidRenderState> armorModel, HumanoidRenderState state, RenderType renderType) {
        collector.order(1).submitModel(armorModel, state, poseStack, renderType, light, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
        if (itemStack.hasFoil()) {
            collector.order(2).submitModel(armorModel, state, poseStack, RenderTypes.armorEntityGlint(), light, OverlayTexture.NO_OVERLAY, -1, null, 0, null);
        }
    }

    /** One piece of our armor, posed as the armor model the game would have used: that one knows about zombies and armor stands. */
    private static class ArmorModel extends Model<HumanoidRenderState> {
        private final HumanoidModel original;
        private final HumanoidModel<?> armor;
        private final EquipmentSlot slot;

        private ArmorModel(HumanoidModel<?> original, HumanoidModel<?> armor, EquipmentSlot slot) {
            super(armor.root(), RenderTypes::armorCutoutNoCull);
            this.original = original;
            this.armor = armor;
            this.slot = slot;
        }

        @SuppressWarnings("unchecked")
        @Override
        public void setupAnim(HumanoidRenderState state) {
            this.original.setupAnim(state);
            ClientHooks.copyModelProperties(this.original, this.armor);
            setPartVisibility();
            if (ClientProxy.getRenderedEntity(state) instanceof LivingEntity living) {
                if (this.armor instanceof PrimordialArmorModel model) {
                    model.withAnimations(living);
                } else if (this.armor instanceof HazmatArmorModel model) {
                    model.withAnimations(living);
                } else if (this.armor instanceof DarknessArmorModel model) {
                    model.withAnimations(living);
                }
            }
        }

        private void setPartVisibility() {
            this.armor.head.visible = this.slot == EquipmentSlot.HEAD;
            this.armor.hat.visible = this.slot == EquipmentSlot.HEAD;
            this.armor.body.visible = this.slot == EquipmentSlot.CHEST || this.slot == EquipmentSlot.LEGS;
            this.armor.rightArm.visible = this.slot == EquipmentSlot.CHEST;
            this.armor.leftArm.visible = this.slot == EquipmentSlot.CHEST;
            this.armor.rightLeg.visible = this.slot == EquipmentSlot.LEGS || this.slot == EquipmentSlot.FEET;
            this.armor.leftLeg.visible = this.slot == EquipmentSlot.LEGS || this.slot == EquipmentSlot.FEET;
        }
    }
}
