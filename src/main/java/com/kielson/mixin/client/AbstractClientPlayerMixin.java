package com.kielson.mixin.client;

import com.kielson.KielsonsAPIAttributes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;

@Environment(EnvType.CLIENT)
@Mixin(AbstractClientPlayer.class)
abstract class AbstractClientPlayerMixin {
    @Unique private final AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)(Object) this;

    @Redirect(method = "getFieldOfViewModifier", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean Kielson$getFovMultiplier(ItemStack instance, Item item) {
        return instance.getItem() instanceof BowItem && !abstractClientPlayer.isScoping();
    }

    @ModifyConstant(method = "getFieldOfViewModifier", constant = @Constant(floatValue = 20.0F))
    private float Kielson$getFovMultiplierForPullTime(float value) {
        if(abstractClientPlayer.getAttribute(KielsonsAPIAttributes.PULL_TIME) != null) {
            return Math.clamp((float) (abstractClientPlayer.getAttributeValue(KielsonsAPIAttributes.PULL_TIME) * 20.0), 0.01f, Float.MAX_VALUE);
        }
        return value;
    }
}