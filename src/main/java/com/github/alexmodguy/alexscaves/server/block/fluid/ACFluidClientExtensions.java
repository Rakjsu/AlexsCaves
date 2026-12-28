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
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;

@EventBusSubscriber(modid = AlexsCaves.MODID, value = Dist.CLIENT)
public class ACFluidClientExtensions {

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(ACFluidRegistry.ACID_FLUID_SOURCE, new FluidModel.Unbaked(new Material(AcidFluidType.FLUID_STILL), new Material(AcidFluidType.FLUID_FLOWING), null, (FluidTintSource) null));
        event.register(ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE, new FluidModel.Unbaked(new Material(PurpleSodaFluidType.FLUID_STILL), new Material(PurpleSodaFluidType.FLUID_FLOWING), null, (FluidTintSource) null));
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluid(overlay(AcidFluidType.OVERLAY), ACFluidRegistry.ACID_FLUID_SOURCE.get());
        event.registerFluid(overlay(PurpleSodaFluidType.OVERLAY), ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE.get());
    }

    private static IClientFluidExtensions overlay(Identifier texture) {
        return new IClientFluidExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return texture;
            }
        };
    }
}
