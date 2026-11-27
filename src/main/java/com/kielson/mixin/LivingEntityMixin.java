package com.kielson.mixin;

import com.kielson.KielsonsAPIComponents;
import com.kielson.events.KielsonsAPIEvents;
import com.kielson.item.CustomShield;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.kielson.KielsonsAPI.isBetterCombatLoaded;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Unique private final LivingEntity livingEntity = (LivingEntity) (Object) this;
    @Unique private int tickSeconds;
    @Unique private int tickMinutes;

    @Shadow protected ItemStack useItem;

    @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
    private float KielsonsAPI$heal(float heal) {
        return KielsonsAPIEvents.ON_HEAL.invoker().onHeal(livingEntity, heal);
    }

    @ModifyArg(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"), index = 0)
    private float Kielson$customShieldDurabilityDamage(float damageAmount) {
        if (this.useItem.getItem() instanceof CustomShield customShield) {
            return customShield.getBlockedDamage(damageAmount);
        }
        return damageAmount;
    }

    @Inject(method = "hurt", at = @At(value = "FIELD", target = "Lnet/minecraft/tags/DamageTypeTags;IS_PROJECTILE:Lnet/minecraft/tags/TagKey;"))
    private void Kielson$applyCustomShieldDamageReduction(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir,
            @Local(ordinal = 0, argsOnly = true) LocalFloatRef remainingDamage,
            @Local(ordinal = 1) float originalDamage,
            @Local(ordinal = 2) LocalFloatRef blockedDamage
    ) {
        if (this.useItem.getItem() instanceof CustomShield customShield) {
            float blocked = customShield.getBlockedDamage(originalDamage);
            blockedDamage.set(blocked);
            remainingDamage.set(Math.max(0.0F, originalDamage - blocked));
        }
    }

    @Inject(method = "getOffhandItem", at = @At("HEAD"), cancellable = true)
    private void Kielson$getOffHandStack(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack mainHandStack = livingEntity.getItemBySlot(EquipmentSlot.MAINHAND);
        Boolean mainHandStackComponent = mainHandStack.get(KielsonsAPIComponents.TWO_HANDED);
        if (Boolean.TRUE.equals(mainHandStackComponent) && !isBetterCombatLoaded()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "getMainHandItem", at = @At("HEAD"), cancellable = true)
    private void Kielson$getMainHandStack(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack offHandStack = livingEntity.getItemBySlot(EquipmentSlot.OFFHAND);
        Boolean offHandStackComponent = offHandStack.get(KielsonsAPIComponents.TWO_HANDED);
        if (Boolean.TRUE.equals(offHandStackComponent) && !isBetterCombatLoaded()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void Kielson$tick(CallbackInfo info) {
        if (++this.tickSeconds >= 20) {
            KielsonsAPIEvents.EVERY_SECOND.invoker().everySecond(livingEntity);
            this.tickSeconds = 0;
        }

        if (++this.tickMinutes >= 1200) {
            KielsonsAPIEvents.EVERY_MINUTE.invoker().everyMinute(livingEntity);
            this.tickMinutes = 0;
        }
    }
}
