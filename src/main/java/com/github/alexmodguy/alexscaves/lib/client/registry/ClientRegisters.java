package com.github.alexmodguy.alexscaves.lib.client.registry;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Collects what is only known on the client while the mod loads and hands it over when the game asks for it. */
public abstract class ClientRegisters<E extends Event & IModBusEvent> {

    private final Class<E> eventType;
    private final List<Consumer<E>> entries = new ArrayList<>();

    protected ClientRegisters(Class<E> eventType) {
        this.eventType = eventType;
    }

    protected void add(Consumer<E> entry) {
        entries.add(entry);
    }

    public void register(IEventBus modBus) {
        modBus.addListener(eventType, event -> entries.forEach(entry -> entry.accept(event)));
    }

    public static class EntityRenderers extends ClientRegisters<EntityRenderersEvent.RegisterRenderers> {
        public EntityRenderers() {
            super(EntityRenderersEvent.RegisterRenderers.class);
        }

        public <T extends Entity> void registerRenderer(Supplier<? extends EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
            add(event -> event.registerEntityRenderer(type.get(), provider));
        }
    }

    public static class BlockEntityRenderers extends ClientRegisters<EntityRenderersEvent.RegisterRenderers> {
        public BlockEntityRenderers() {
            super(EntityRenderersEvent.RegisterRenderers.class);
        }

        public <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(Supplier<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, S> provider) {
            add(event -> event.registerBlockEntityRenderer(type.get(), provider));
        }
    }

    public static class ParticleProviders extends ClientRegisters<RegisterParticleProvidersEvent> {
        public ParticleProviders() {
            super(RegisterParticleProvidersEvent.class);
        }

        public <T extends ParticleOptions> void registerProvider(Supplier<? extends ParticleType<T>> type, Supplier<? extends ParticleProvider<T>> provider) {
            add(event -> event.registerSpecial(type.get(), provider.get()));
        }

        public <T extends ParticleOptions> void registerSpriteRegistration(Supplier<? extends ParticleType<T>> type, ParticleResources.SpriteParticleRegistration<T> registration) {
            add(event -> event.registerSpriteSet(type.get(), registration));
        }
    }

    public static class MenuScreen extends ClientRegisters<RegisterMenuScreensEvent> {
        public MenuScreen() {
            super(RegisterMenuScreensEvent.class);
        }

        public <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerScreen(Supplier<? extends MenuType<? extends M>> type, MenuScreens.ScreenConstructor<M, S> constructor) {
            add(event -> event.register(type.get(), constructor));
        }
    }
}
