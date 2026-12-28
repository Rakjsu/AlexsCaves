package com.github.alexmodguy.alexscaves.server.level.carver;

import net.minecraft.world.level.levelgen.WorldGenerationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public record WaterBubbleCarver(float probability, HeightProvider y, FloatProvider yScale) implements WorldCarver {

    public static final MapCodec<WaterBubbleCarver> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(WaterBubbleCarver::probability),
            HeightProvider.CODEC.fieldOf("y").forGetter(WaterBubbleCarver::y),
            FloatProviders.CODEC.fieldOf("yScale").forGetter(WaterBubbleCarver::yScale)
    ).apply(instance, WaterBubbleCarver::new));

    // TODO 26.4: a carver can only tell the game where to dig, the fluid comes from the aquifer; the old one filled its bubbles with water
    @Override
    public boolean carve(WorldGenerationContext context, RandomSource random, ChunkPos chunkPos, ChunkPos sourceChunkPos, CarverOutput output) {
        int j = random.nextInt(random.nextInt(random.nextInt(15) + 1) + 1);

        for (int k = 0; k < j; ++k) {
            double d0 = (double) sourceChunkPos.getBlockX(random.nextInt(16));
            double d1 = (double) this.y.sample(random, context);
            double d2 = (double) sourceChunkPos.getBlockZ(random.nextInt(16));
            double d5 = -0.4F - random.nextFloat() * 0.6F;
            double d6 = (double) this.yScale.sample(random);
            double horizontalRadius = 4.5D;
            WorldCarver.carveEllipsoid(chunkPos, d0 + 1.0D, d1, d2, horizontalRadius, horizontalRadius * d6, output, (xd, yd, zd, worldY) -> shouldSkip(xd, yd, zd, d5));
        }

        return true;
    }

    @Override
    public boolean isStartChunk(RandomSource random) {
        return random.nextFloat() <= this.probability;
    }

    @Override
    public MapCodec<WaterBubbleCarver> codec() {
        return CODEC;
    }

    private static boolean shouldSkip(double x, double y, double z, double floorLevel) {
        if (y <= floorLevel) {
            return true;
        } else {
            return x * x + y * y + z * z >= 1.0D;
        }
    }
}
