package com.kielson.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jetbrains.annotations.NotNull;

public class CustomShield extends ShieldItem {
    private final ShieldMaterial shieldMaterial;

    public CustomShield(ShieldMaterial shieldMaterial, Properties properties) {
        super(shieldMaterial.applyShieldProperties(properties));
        this.shieldMaterial = shieldMaterial;
    }

    public ShieldMaterial getMaterial() {
        return this.shieldMaterial;
    }

    public float getBlockedDamage(float incomingDamage) {
        return this.shieldMaterial.calculateBlockedDamage(incomingDamage);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, @NotNull ItemStack repair) {
        return repair.is(this.shieldMaterial.repairItems());
    }
}
