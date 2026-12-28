package com.github.alexmodguy.alexscaves.client.render.misc;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.CaveMapItem;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.*;

public class CaveMapRenderer {

    private static final Map<MapKey, CaveMapRenderer> CAVE_MAPS_ITEM_FRAME = new HashMap<>();
    private static final Map<MapKey, CaveMapRenderer> CAVE_MAPS_HAND = new HashMap<>();
    public static final Identifier MAP_BACKGROUND = Identifier.withDefaultNamespace("textures/map/map_background.png");
    public static final RenderType CAVE_MAP_PLAYER_TEXTURE = RenderTypes.text(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/map/cave_map_player.png"));
    public static final RenderType CAVE_MAP_PLAYER_DIRECTION_TEXTURE = RenderTypes.text(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/map/cave_map_player_direction.png"));
    // what the snow line of 1.21.1 assumed in every dimension
    private static final int SEA_LEVEL = 63;
    private final RenderType renderType;

    public BlockPos target;
    public List<BiomeLabel> labels = new ArrayList<>();
    public final int[] mapBiomes;

    private final boolean transparent;

    private final Random random = new Random(42L);

    public CaveMapRenderer(BlockPos target, int[] mapBiomes, long seed, boolean transparent, int index) {
        this.transparent = transparent;
        this.target = target;
        this.mapBiomes = mapBiomes;
        Identifier resourcelocation = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "cave_map/" + index + (transparent ? "" : "_frame"));
        this.renderType = RenderTypes.text(resourcelocation);
        updateTexture(resourcelocation);
        updateLabels();
    }

    public static CaveMapRenderer getMapFor(ItemStack item, boolean transparent) {
        Map<MapKey, CaveMapRenderer> maps = transparent ? CAVE_MAPS_HAND : CAVE_MAPS_ITEM_FRAME;
        MapKey key = MapKey.of(item);
        CaveMapRenderer mapRenderer = maps.get(key);
        if (mapRenderer == null) {
            mapRenderer = new CaveMapRenderer(CaveMapItem.getBiomeBlockPos(item), CaveMapItem.createBiomeArray(item), CaveMapItem.getSeed(item), transparent, maps.size());
            maps.put(key, mapRenderer);
        }
        return mapRenderer;
    }

    // keyed by what was found and not by stack: every sync brings a new stack, which would leak a texture each time
    private record MapKey(long seed, int x, int y, int z) {
        // by instance: the tag can only be read by copying it, and copying the whole map data every frame is wasteful
        private static final Cache<CustomData, MapKey> BY_DATA = CacheBuilder.newBuilder().weakKeys().build();

        private static MapKey of(ItemStack stack) {
            CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            MapKey key = BY_DATA.getIfPresent(data);
            if (key == null) {
                key = of(data.copyTag());
                BY_DATA.put(data, key);
            }
            return key;
        }

        private static MapKey of(CompoundTag tag) {
            return new MapKey(tag.getLongOr("RandomSeed", 0L), tag.getIntOr("BiomeX", 0), tag.getIntOr("BiomeY", 0), tag.getIntOr("BiomeZ", 0));
        }
    }

    private void updateTexture(Identifier location) {
        NativeImage pixels = new NativeImage(128, 128, true);
        Registry<Biome> registry = Minecraft.getInstance().level.registryAccess().lookup(Registries.BIOME).orElse(null);
        if (registry != null && mapBiomes.length >= 128 * 128) {
            for (int i = 0; i < 128; ++i) {
                for (int j = 0; j < 128; ++j) {
                    int k = j + i * 128;
                    int biomeId = mapBiomes[k];
                    Holder<Biome> biome = registry.asHolderIdMap().byId(biomeId);
                    int biomeColor = biome == null ? DefaultMapBackgrounds.DEFAULT.getMapColor(i, j) : biome.is(ACTagRegistry.CAVE_MAP_BORDER_ON) && isBorderBiome(registry, biome, i, j) ? DefaultMapBackgrounds.BORDER.getMapColor(i, j) : getBiomeColor(biome, j, i);
                    int r = ARGB.red(biomeColor);
                    int g = ARGB.green(biomeColor);
                    int b = ARGB.blue(biomeColor);
                    double edge = Math.sqrt((i - 64) * (i - 64) + (j - 64) * (j - 64)) / 128;
                    int alpha = transparent ? Math.max(255 - (int) (255F * (edge * edge)), 10) : 255;
                    pixels.setPixel(j, i, ARGB.color(alpha, r, g, b));
                }
            }
        }
        TextureResources texture = TextureResources.from2dImage(location::toString, pixels);
        pixels.close();
        Minecraft.getInstance().getTextureManager().registerProvider(location, new ExternalTextureProvider(texture));
    }

    private boolean isBorderBiome(Registry<Biome> registry, Holder<Biome> biome, int i, int j) {
        int k = j + i * 128;
        int left = k - 1;
        int right = k + 1;
        int up = j + (i - 1) * 128;
        int down = j + (i + 1) * 128;
        if (left >= 0 && left < mapBiomes.length && left % 128 != 127 && left % 128 != 0 && registry.asHolderIdMap().byId(mapBiomes[left]) != biome) {
            return true;
        }
        if (right >= 0 && right < mapBiomes.length && right % 128 != 127 && right % 128 != 0 && registry.asHolderIdMap().byId(mapBiomes[right]) != biome) {
            return true;
        }
        if (up >= 0 && up < mapBiomes.length && up % 128 != 127 && up % 128 != 0 && registry.asHolderIdMap().byId(mapBiomes[up]) != biome) {
            return true;
        }
        if (down >= 0 && down < mapBiomes.length && down % 128 != 127 && down % 128 != 0 && registry.asHolderIdMap().byId(mapBiomes[down]) != biome) {
            return true;
        }
        return false;
    }

    private void updateLabels() {
        labels.clear();
        int extraBiomes = random.nextInt(3) + 3;
        Registry<Biome> registry = Minecraft.getInstance().level.registryAccess().lookup(Registries.BIOME).orElse(null);
        if (registry != null && mapBiomes.length >= 128 * 128) {
            Pair<Integer, Integer> targetBiomeLoc = centerBiomeCoordinates(64, 64);

            BiomeLabel centerLabel = buildLabelFrom(targetBiomeLoc, registry, (targetBiomeLoc.getFirst() - 64) / 2, true);
            labels.add(centerLabel);
            for (int i = 0; i < extraBiomes; i++) {
                Vec3 randomOffsetFromCenterVec = new Vec3(0, 0, random.nextInt(20) + 40).yRot((float) Math.toRadians((360 / (float) extraBiomes) * i + random.nextFloat() * 40));
                int offsetX = Math.clamp(centerLabel.x() + (int) randomOffsetFromCenterVec.x, 10, 118);
                int offsetY = Math.clamp(centerLabel.y() + (int) randomOffsetFromCenterVec.z, 10, 118);

                Pair<Integer, Integer> extraBiomeLoc = centerBiomeCoordinates(offsetX, offsetY);
                BiomeLabel builtLabel = buildLabelFrom(extraBiomeLoc, registry, (extraBiomeLoc.getFirst() - 64) / 2, false);
                if (!labels.stream().anyMatch(biomeLabel -> biomeLabel.conflictsWith(builtLabel))) {
                    labels.add(builtLabel);
                }
            }
        }
    }

    private BiomeLabel buildLabelFrom(Pair<Integer, Integer> targetBiomeLoc, Registry<Biome> registry, int rotation, boolean center) {
        int k = targetBiomeLoc.getFirst() + targetBiomeLoc.getSecond() * 128;
        int biomeId = mapBiomes[k];
        Holder<Biome> holder = registry.asHolderIdMap().byId(biomeId);
        ResourceKey<Biome> biomeResourceKey = holder == null ? Biomes.PLAINS : holder.unwrapKey().orElse(Biomes.PLAINS);
        return new BiomeLabel(biomeResourceKey, targetBiomeLoc.getFirst(), targetBiomeLoc.getSecond(), rotation);
    }

    private Pair<Integer, Integer> centerBiomeCoordinates(int xIn, int yIn) {
        int colorFor = mapBiomes[xIn + yIn * 128];
        int farLeftX = xIn;
        int farRightX = xIn;
        int farUpY = yIn;
        int farDownY = yIn;
        while (farLeftX > 0) {
            if (mapBiomes[farLeftX + yIn * 128] != colorFor) {
                break;
            }
            farLeftX--;
        }
        while (farRightX < 128) {
            if (mapBiomes[farRightX + yIn * 128] != colorFor) {
                break;
            }
            farRightX++;
        }
        while (farDownY > 0) {
            if (mapBiomes[xIn + farDownY * 128] != colorFor) {
                break;
            }
            farDownY--;
        }
        while (farUpY < 128) {
            if (mapBiomes[xIn + farUpY * 128] != colorFor) {
                break;
            }
            farUpY++;
        }
        return new Pair<>(xIn, yIn);
    }

    private int getBiomeColor(Holder<Biome> biome, int u, int v) {
        if (biome.is(ACBiomeRegistry.MAGNETIC_CAVES)) {
            return DefaultMapBackgrounds.MAGNETIC_CAVES.getMapColor(u, v);
        }
        if (biome.is(ACBiomeRegistry.PRIMORDIAL_CAVES)) {
            return DefaultMapBackgrounds.PRIMORDIAL_CAVES.getMapColor(u, v);
        }
        if (biome.is(ACBiomeRegistry.TOXIC_CAVES)) {
            return DefaultMapBackgrounds.TOXIC_CAVES.getMapColor(u, v);
        }
        if (biome.is(ACBiomeRegistry.ABYSSAL_CHASM)) {
            return DefaultMapBackgrounds.ABYSSAL_CHASM.getMapColor(u, v);
        }
        if (biome.is(ACBiomeRegistry.FORLORN_HOLLOWS)) {
            return DefaultMapBackgrounds.FORLORN_HOLLOWS.getMapColor(u, v);
        }
        if (biome.is(ACBiomeRegistry.CANDY_CAVITY)) {
            return DefaultMapBackgrounds.CANDY_CAVITY.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_OCEAN) && biome.value().coldEnoughToSnow(BlockPos.ZERO, SEA_LEVEL)) {
            return DefaultMapBackgrounds.FROZEN_OCEAN.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) {
            return DefaultMapBackgrounds.WATER.getMapColor(u, v);
        }
        if (biome.is(Biomes.DESERT)) {
            return DefaultMapBackgrounds.DESERT.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return DefaultMapBackgrounds.JUNGLE.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_BADLANDS)) {
            return DefaultMapBackgrounds.BADLANDS.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_MOUNTAIN) && biome.value().coldEnoughToSnow(BlockPos.ZERO, SEA_LEVEL)) {
            return DefaultMapBackgrounds.SNOWY_MOUNTAIN.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_TAIGA) && biome.value().coldEnoughToSnow(BlockPos.ZERO, SEA_LEVEL)) {
            return DefaultMapBackgrounds.SNOWY_TAIGA.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_MOUNTAIN)) {
            return DefaultMapBackgrounds.MOUNTAIN.getMapColor(u, v);
        }
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return DefaultMapBackgrounds.SWAMP.getMapColor(u, v);
        }
        if (biome.is(Biomes.ICE_SPIKES)) {
            return DefaultMapBackgrounds.ICE_SPIKES.getMapColor(u, v);
        }
        if (biome.value().coldEnoughToSnow(BlockPos.ZERO, SEA_LEVEL) && !biome.is(BiomeTags.IS_TAIGA)) {
            return DefaultMapBackgrounds.SNOWY.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_TAIGA)) {
            return DefaultMapBackgrounds.TAIGA.getMapColor(u, v);
        }
        if (biome.is(Biomes.MUSHROOM_FIELDS)) {
            return DefaultMapBackgrounds.MUSHROOM.getMapColor(u, v);
        }
        if (biome.is(Biomes.DARK_FOREST)) {
            return DefaultMapBackgrounds.ROOFED_FOREST.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_FOREST)) {
            return DefaultMapBackgrounds.FOREST.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_SAVANNA)) {
            return DefaultMapBackgrounds.SAVANNA.getMapColor(u, v);
        }
        if (biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS) || biome.is(Biomes.MEADOW)) {
            return DefaultMapBackgrounds.PLAINS.getMapColor(u, v);
        }
        if (biome.is(Biomes.STONY_SHORE)) {
            return DefaultMapBackgrounds.STONY_SHORE.getMapColor(u, v);
        }
        if (biome.is(BiomeTags.IS_BEACH)) {
            return DefaultMapBackgrounds.BEACH.getMapColor(u, v);
        }
        if (biome.is(Biomes.DRIPSTONE_CAVES)) {
            return DefaultMapBackgrounds.DRIPSTONE_CAVES.getMapColor(u, v);
        }
        if (biome.is(Biomes.LUSH_CAVES)) {
            return DefaultMapBackgrounds.LUSH_CAVES.getMapColor(u, v);
        }
        if (biome.is(Biomes.DEEP_DARK)) {
            return DefaultMapBackgrounds.DEEP_DARK.getMapColor(u, v);
        }
        return DefaultMapBackgrounds.DEFAULT.getMapColor(u, v);
    }

    public void renderLabels(PoseStack poseStack, MultiBufferSource multiBufferSource, int light) {
        for (BiomeLabel label : labels) {
            poseStack.pushPose();
            Font font = Minecraft.getInstance().font;
            Component component = Component.translatable(getBiomeString(label.biome.identifier().toString()));
            int textWidth = font.width(component.getVisualOrderText());
            float distFromCenter = (float) Math.sqrt((label.x() - 64) * (label.x() - 64) + (label.y() - 64) * (label.y() - 64));
            float textScale = (float) Math.clamp((128 - distFromCenter) / 128, 0.5F, 1F) * Math.min(100F / (float) textWidth, 1F);
            if (label.x() - textWidth * 0.5F < 0) {
                poseStack.translate(textWidth * 0.25F, 0, 0);
            }
            poseStack.translate(0.0F + (float) label.x() - (textWidth * textScale) / 2.0F, (float) label.y(), -0.025F);
            poseStack.scale(textScale, textScale, -1.0F);
            poseStack.rotate(Axis.ZP.rotationDegrees(label.rotation()));
            poseStack.pushPose();
            poseStack.scale(1.1F, 1.1F, 1.1F);
            float f1 = (float) (-textWidth / 4);
            int color1 = 0XFF87695B;
            int color2 = 0XFFEBDCC2;
            SubmittingBufferSource.collector(multiBufferSource).order(1).submitText(poseStack, f1, 0.0F, component.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, light, color1, 0, color2);
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, ItemStack map, boolean fullFrame, int light) {
        if (fullFrame) {
            poseStack.translate(-64, -64, 55);
        }
        Matrix4f matrix4f = poseStack.last().pose();
        VertexConsumer vertexconsumer = multiBufferSource.getBuffer(this.renderType);
        vertexconsumer.addVertex(matrix4f, 0.0F, 128.0F, -0.01F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setLight(light);
        vertexconsumer.addVertex(matrix4f, 128.0F, 128.0F, -0.01F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setLight(light);
        vertexconsumer.addVertex(matrix4f, 128.0F, 0.0F, -0.01F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setLight(light);
        vertexconsumer.addVertex(matrix4f, 0.0F, 0.0F, -0.01F).setColor(255, 255,
                255, 255).setUv(0.0F, 0.0F).setLight(light);


        renderLabels(poseStack, multiBufferSource, light);
        if (!fullFrame) {
            poseStack.pushPose();
            double dimensionScale = Minecraft.getInstance().player.level().dimensionType().coordinateScale();
            double playerX = (Minecraft.getInstance().player.getX() * dimensionScale - (double) this.target.getX()) / (double) CaveMapItem.MAP_SCALE;
            double playerZ = (Minecraft.getInstance().player.getZ() * dimensionScale - (double) this.target.getZ()) / (double) CaveMapItem.MAP_SCALE;
            double renderPlayerX = Math.clamp(playerX + 64.0F, 0, 128);
            double renderPlayerZ = Math.clamp( playerZ + 64.0F, 0, 128);
            poseStack.translate(renderPlayerX, renderPlayerZ, -0.05F);
            poseStack.pushPose();
            poseStack.rotate(Axis.ZP.rotationDegrees((float) Minecraft.getInstance().player.getYRot() + 180));
            renderDetail(multiBufferSource.getBuffer(CAVE_MAP_PLAYER_TEXTURE), poseStack, 3, light, 4);
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    private String getBiomeString(String id) {
        return "biome." + id.replace(":", ".");
    }

    private void renderDetail(VertexConsumer vertexconsumer1, PoseStack poseStack, int yOffset, int light, float scale) {
        Matrix4f matrix4f1 = poseStack.last().pose();
        vertexconsumer1.addVertex(matrix4f1, -1.0F * scale, 1.0F * scale, (float) yOffset * -0.001F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setLight(light);
        vertexconsumer1.addVertex(matrix4f1, 1.0F * scale, 1.0F * scale, (float) yOffset * -0.001F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setLight(light);
        vertexconsumer1.addVertex(matrix4f1, 1.0F * scale, -1.0F * scale, (float) yOffset * -0.001F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setLight(light);
        vertexconsumer1.addVertex(matrix4f1, -1.0F * scale, -1.0F * scale, (float) yOffset * -0.001F).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setLight(light);

    }

    private record BiomeLabel(ResourceKey<Biome> biome, int x, int y, int rotation) {

        public boolean conflictsWith(BiomeLabel other) {
            int xD = x - other.x;
            int yD = y - other.y;
            return Math.sqrt((xD * xD) + (yD * yD)) <= 40 || biome.equals(other.biome);
        }
    }
}
