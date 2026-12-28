package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

/**
 * Armor material helper class for NeoForge.
 * ArmorMaterial is a plain record; the repair items come from a tag and the textures from an equipment asset.
 */
public class ACArmorMaterial {

    protected static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};

    private final String name;
    private final int durability;
    private final int[] damageReduction;
    private final int enchantability;
    private final Holder<SoundEvent> sound;
    private final float toughness;
    private final TagKey<Item> repairTag;
    public float knockbackResistance = 0.0F;
    private ArmorMaterial material;

    public ACArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness) {
        this(name, durability, damageReduction, enchantability, sound, toughness, 0.0F);
    }

    public ACArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness, float knockbackResist) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResist;
        this.repairTag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "repairs_" + name + "_armor"));
    }

    public ArmorMaterial getMaterial() {
        if (this.material == null) {
            EnumMap<ArmorType, Integer> defenseMap = new EnumMap<>(ArmorType.class);
            defenseMap.put(ArmorType.BOOTS, this.damageReduction[3]);
            defenseMap.put(ArmorType.LEGGINGS, this.damageReduction[2]);
            defenseMap.put(ArmorType.CHESTPLATE, this.damageReduction[1]);
            defenseMap.put(ArmorType.HELMET, this.damageReduction[0]);
            defenseMap.put(ArmorType.BODY, this.damageReduction[1]);
            this.material = new ArmorMaterial(
                    this.durability,
                    defenseMap,
                    this.enchantability,
                    this.sound,
                    this.toughness,
                    this.knockbackResistance,
                    this.repairTag,
                    ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, this.name))
            );
        }
        return this.material;
    }

    /** Armor properties with this mod's own durability table. */
    public Item.Properties apply(Item.Properties properties, ArmorType type) {
        return properties.humanoidArmor(getMaterial(), type).durability(getDurabilityForType(type));
    }

    public int getDurabilityForType(ArmorType type) {
        return MAX_DAMAGE_ARRAY[type.ordinal()] * this.durability;
    }

    public int getDefenseForType(ArmorType type) {
        return this.damageReduction[type.ordinal()];
    }

    public int getEnchantmentValue() {
        return this.enchantability;
    }

    public Holder<SoundEvent> getEquipSound() {
        return this.sound;
    }

    public TagKey<Item> getRepairIngredient() {
        return this.repairTag;
    }

    public String getName() {
        return name;
    }

    public float getToughness() {
        return toughness;
    }

    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
