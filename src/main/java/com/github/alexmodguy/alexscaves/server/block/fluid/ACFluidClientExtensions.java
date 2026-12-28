package com.github.alexmodguy.alexscaves.server.block.fluid;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;

@EventBusSubscriber(modid = AlexsCaves.MODID, value = Dist.CLIENT)
public class ACFluidClientExtensions {

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(new FluidModel.Unbaked(new Material(AcidFluidType.FLUID_STILL), new Material(AcidFluidType.FLUID_FLOWING), null, (FluidTintSource) null), ACFluidRegistry.ACID_FLUID_SOURCE, ACFluidRegistry.ACID_FLUID_FLOWING);
        event.register(new FluidModel.Unbaked(new Material(PurpleSodaFluidType.FLUID_STILL), new Material(PurpleSodaFluidType.FLUID_FLOWING), null, (FluidTintSource) null), ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE, ACFluidRegistry.PURPLE_SODA_FLUID_FLOWING);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(overlay(AcidFluidType.OVERLAY), ACFluidRegistry.ACID_FLUID_TYPE.get());
        event.registerFluidType(overlay(PurpleSodaFluidType.OVERLAY), ACFluidRegistry.PURPLE_SODA_FLUID_TYPE.get());
    }

    private static IClientFluidTypeExtensions overlay(Identifier texture) {
        return new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return texture;
            }
        };
    }
}
