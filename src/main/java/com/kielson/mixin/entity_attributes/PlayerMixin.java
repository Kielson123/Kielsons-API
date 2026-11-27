package com.kielson.mixin.entity_attributes;

import com.kielson.KielsonsAPIAttributes;
import com.kielson.item.CustomShield;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin {
    @Unique private final Player player = (Player) (Object) this;

    @Inject(method = "createAttributes()Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;", require = 1, allow = 1, at = @At("RETURN"))
    private static void Kielson$addPlayerAttributes(final CallbackInfoReturnable<AttributeSupplier.Builder> info) {
        info.getReturnValue()
                .add(KielsonsAPIAttributes.EXPERIENCE_MULTIPLIER)
                .add(KielsonsAPIAttributes.ITEM_PICK_UP_RANGE)
                .add(KielsonsAPIAttributes.TRADE_DISCOUNT_MULTIPLIER)

                .add(KielsonsAPIAttributes.CREEPER_IMMUNITY)
                .add(KielsonsAPIAttributes.VOID_IMMUNITY)
                .add(KielsonsAPIAttributes.WATER_MOB_IMMUNITY)
                .add(KielsonsAPIAttributes.ILLAGER_IMMUNITY)
                .add(KielsonsAPIAttributes.PIGLIN_IMMUNITY);
    }

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int Kielson$changeExperience(int points) {
        if (points > 0 && player.getAttribute(KielsonsAPIAttributes.EXPERIENCE_MULTIPLIER) != null) {
            return (int) (points * player.getAttributeValue(KielsonsAPIAttributes.EXPERIENCE_MULTIPLIER));
        }
        return points;
    }

    /**
     * @author DaFuqs
     */
    @ModifyArg(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"), index = 1)
    private AABB Kielson$adjustCollectionRange(AABB pickupArea) {
        AttributeInstance instance = player.getAttribute(KielsonsAPIAttributes.ITEM_PICK_UP_RANGE);
        if (instance != null) {
            double value = instance.getValue();
            if (pickupArea.getXsize() + value < 0) {
                Vec3 center = pickupArea.getCenter();
                return new AABB(center.x, center.y, center.z, center.x, center.y, center.z);
            }
            return pickupArea.inflate(value, value / 2, value);
        }
        return pickupArea;
    }

    @ModifyExpressionValue(method = "hurtCurrentlyUsedShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean Kielson$allowCustomShieldDurabilityDamage(boolean original) {
        return original || player.getUseItem().getItem() instanceof CustomShield;
    }

    @Inject(method = "disableShield", at = @At("HEAD"), cancellable = true)
    private void Kielson$disableCustomShield(CallbackInfo ci) {
        if (player.getUseItem().getItem() instanceof CustomShield customShield) {
            player.getCooldowns().addCooldown(customShield, customShield.getMaterial().getDisabledCooldownTicks());
            player.stopUsingItem();
            player.level().broadcastEntityEvent(player, (byte) 30);
            ci.cancel();
        }
    }
}
