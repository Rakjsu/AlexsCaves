package com.github.alexmodguy.alexscaves.client.render.item;

import com.github.alexmodguy.alexscaves.server.item.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.Locale;

/** The item predicates of the mod, to be used by "minecraft:range_dispatch" item models. */
public enum ACItemModelProperty implements RangeSelectItemModelProperty {
    HOLOCODER_BOUND {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return HolocoderItem.isBound(stack) ? 1.0F : 0.0F;
        }
    },
    DINOSAUR_NUGGET {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return (stack.getCount() % 4) / 4F;
        }
    },
    REMOTE_DETONATOR_ACTIVE {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return RemoteDetonatorItem.isActive(stack) ? 1.0F : 0.0F;
        }
    },
    TOTEM_OF_POSSESSION {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return TotemOfPossessionItem.isBound(stack)
                    ? living != null && living.isUsingItem() && living.getUseItem() == stack ? 1.0F : 0.5F
                    : 0.0F;
        }
    },
    CANDY_CANE_HOOK_CAST {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return living != null && CandyCaneHookItem.isActive(stack) ? 1.0F : 0.0F;
        }
    },
    SACK_OF_SATING_OPEN {
        @Override
        protected float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living) {
            return level != null && SackOfSatingItem.isChewing(stack, level.getGameTime()) ? 1.0F
                    : stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).isEmpty()
                            || living instanceof Player player && player.containerMenu != null
                                    && SackOfSatingItem.calculateWholeStackHungerValue(
                                            player.containerMenu.getCarried(), player) > 0 ? 0.5F : 0.0F;
        }
    };

    private final MapCodec<ACItemModelProperty> codec = MapCodec.unit(this);

    protected abstract float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity living);

    @Override
    public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return this.get(itemStack, level, owner == null ? null : owner.asLivingEntity());
    }

    @Override
    public MapCodec<ACItemModelProperty> type() {
        return codec;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
