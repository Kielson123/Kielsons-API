package com.kielson.util;

import com.kielson.KielsonsAPIAttributes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class RangedWeaponHelper {
    private static final Set<Item.Properties> CUSTOM_RANGED_PROPERTIES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public static void markCustomRangedProperties(Item.Properties properties) {
        CUSTOM_RANGED_PROPERTIES.add(properties);
    }

    public static boolean consumeCustomRangedProperties(Item.Properties properties) {
        return CUSTOM_RANGED_PROPERTIES.remove(properties);
    }

    public static float getBowPower(int timeHeld, LivingEntity entity, double basePullTime) {
        double pullTime = basePullTime;
        if (entity.getAttribute(KielsonsAPIAttributes.PULL_TIME) != null) {
            double attrValue = entity.getAttributeValue(KielsonsAPIAttributes.PULL_TIME);
            if (attrValue > 0.0) {
                pullTime = attrValue;
            }
        }
        float charge = (float) timeHeld / (20.0F * (float) pullTime);
        charge = (charge * charge + charge * 2.0F) / 3.0F;
        return Math.min(charge, 1.0F);
    }

    public static float getCrossbowCharge(ItemStack stack, LivingEntity user, float basePullTime) {
        float pullTime = basePullTime;
        if (user.getAttribute(KielsonsAPIAttributes.PULL_TIME) != null) {
            double attrValue = user.getAttributeValue(KielsonsAPIAttributes.PULL_TIME);
            if (attrValue > 0.0) {
                pullTime = (float) attrValue;
            }
        }
        float modified = EnchantmentHelper.modifyCrossbowChargingTime(stack, user, pullTime);
        return Mth.floor(modified * 20.0F);
    }

    public static void applyArrowDamage(LivingEntity shooter, AbstractArrow arrow, double speed, double baseDamage) {
        double damage = baseDamage;
        if (shooter.getAttribute(KielsonsAPIAttributes.RANGED_DAMAGE) != null) {
            damage = shooter.getAttributeValue(KielsonsAPIAttributes.RANGED_DAMAGE);
        }
        float safeSpeed = Math.max((float) speed, 0.1F);
        arrow.setBaseDamage(damage / safeSpeed);
        arrow.setCritArrow(false);
    }
}
