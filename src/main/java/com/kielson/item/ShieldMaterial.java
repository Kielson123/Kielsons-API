package com.kielson.item;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public record ShieldMaterial(int durability, float baseBlockedDamage, float blockedDamagePercentage, float disabledCooldown, TagKey<Item> repairItems) {

    public static final ShieldMaterial IRON = new ShieldMaterial(30, 1.0F, 0.555F, 1F, ConventionalItemTags.IRON_INGOTS);

    public Item.Properties applyShieldProperties(final Item.Properties properties) {
        return properties
                .durability(durability)
                .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
    }

    public float calculateBlockedDamage(float incomingDamage) {
        return Mth.clamp(this.baseBlockedDamage + this.blockedDamagePercentage * incomingDamage, 0.0F, incomingDamage);
    }

    public int getDisabledCooldownTicks() {
        return Math.max(0, Math.round(this.disabledCooldown * 20.0F));
    }
}
