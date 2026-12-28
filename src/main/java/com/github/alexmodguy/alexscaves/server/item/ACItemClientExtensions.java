package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

// replaces the Item#initializeClient overrides
@EventBusSubscriber(modid = AlexsCaves.MODID, value = Dist.CLIENT)
public class ACItemClientExtensions {

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (DeferredHolder<Item, ? extends Item> entry : ACItemRegistry.DEF_REG.getEntries()) {
            Item item = entry.get();
            Object extensions = null;
            if (usesArmorProperties(item)) {
                extensions = AlexsCaves.PROXY.getArmorProperties();
            } else if (usesItemRenderProperties(item)) {
                extensions = AlexsCaves.PROXY.getISTERProperties();
            }
            if (extensions instanceof IClientItemExtensions clientExtensions) {
                event.registerItem(clientExtensions, item);
            }
        }
    }

    private static boolean usesArmorProperties(Item item) {
        return item instanceof PrimordialArmorItem || item instanceof HazmatArmorItem || item instanceof DivingArmorItem
                || item instanceof DarknessArmorItem || item instanceof RainbounceBootsItem || item instanceof GingerbreadArmorItem;
    }

    private static boolean usesItemRenderProperties(Item item) {
        return item instanceof BlockItemWithISTER || item instanceof CaveMapItem || item instanceof DreadbowItem
                || item instanceof GalenaGauntletItem || item instanceof SeaStaffItem || item instanceof OrtholanceItem
                || item instanceof PrimitiveClubItem || item instanceof RaygunItem || item instanceof ResistorShieldItem
                || item instanceof ShotGumItem || item instanceof SpearItem || item instanceof SugarStaffItem;
    }
}
