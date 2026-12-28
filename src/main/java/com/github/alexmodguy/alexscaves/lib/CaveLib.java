package com.github.alexmodguy.alexscaves.lib;

import com.github.alexmodguy.alexscaves.lib.client.LibClient;
import com.github.alexmodguy.alexscaves.lib.server.LibEvents;
import com.github.alexmodguy.alexscaves.lib.server.block.CaveLecternBlock;
import com.github.alexmodguy.alexscaves.lib.server.block.CaveLecternBlockEntity;
import com.github.alexmodguy.alexscaves.lib.server.entity.LibEntityData;
import com.github.alexmodguy.alexscaves.lib.server.entity.LibSerializers;
import com.github.alexmodguy.alexscaves.lib.server.message.AnimationMessage;
import com.github.alexmodguy.alexscaves.lib.server.message.DanceJukeboxMessage;
import com.github.alexmodguy.alexscaves.lib.server.message.PropertiesMessage;
import com.github.alexmodguy.alexscaves.lib.server.message.SyncClientTickRateMessage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Supplier;

/**
 * Entry point of the library that ships inside the mod: animated models, entity animations, custom collisions,
 * big mob pathfinding, tick rate changes and surface rules.
 * <p>
 * Adapted from Citadel, by Alexthe666 (LGPL-3.0), and from its 26.4 port by FerikHelix. Everything lives under the
 * mod's own package and id, so it never clashes with an installed Citadel.
 */
public final class CaveLib {

    public static final String MOD_ID = "alexscaves";
    public static final Logger LOGGER = LogManager.getLogger("alexscaves-lib");

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID);

    public static final Supplier<Block> LECTERN = BLOCKS.register("lectern", () -> new CaveLecternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LECTERN).setId(ResourceKey.create(Registries.BLOCK, id("lectern")))));
    public static final Supplier<BlockEntityType<CaveLecternBlockEntity>> LECTERN_BE = BLOCK_ENTITIES.register("lectern", () -> new BlockEntityType<>(CaveLecternBlockEntity::new, LECTERN.get()));

    public static final LibProxy PROXY = FMLEnvironment.getDist().isClient() ? ClientHolder.create() : new LibProxy();

    private CaveLib() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Called once from the mod constructor. */
    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        LibEntityData.ATTACHMENT_TYPES.register(modBus);
        LibSerializers.DEF_REG.register(modBus);
        modBus.addListener(CaveLib::registerPayloads);
        PROXY.init(modBus);
        NeoForge.EVENT_BUS.register(new LibEvents());
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("alexscaves_lib").versioned("1");
        registrar.playBidirectional(PropertiesMessage.TYPE, PropertiesMessage.CODEC, PropertiesMessage::handle, PropertiesMessage::handle);
        registrar.playToClient(AnimationMessage.TYPE, AnimationMessage.CODEC, AnimationMessage::handle);
        registrar.playToServer(DanceJukeboxMessage.TYPE, DanceJukeboxMessage.CODEC, DanceJukeboxMessage::handle);
        registrar.playToClient(SyncClientTickRateMessage.TYPE, SyncClientTickRateMessage.CODEC, SyncClientTickRateMessage::handle);
    }

    private static final class ClientHolder {
        private static LibProxy create() {
            return new LibClient();
        }
    }
}
