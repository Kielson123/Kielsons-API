package com.kielson.mixin;

import com.kielson.KielsonsAPIAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
abstract class BlockMixin {
    @Unique
    private static final ThreadLocal<ServerPlayer> BREAKING_PLAYER = new ThreadLocal<>();

    @ModifyArg(method = "popExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
    private int Kielson$modifyExperience(int originalXP) {
        ServerPlayer breakingPlayer = BREAKING_PLAYER.get();
        if (breakingPlayer == null) {
            return originalXP;
        }
        AttributeInstance attributeInstance = breakingPlayer.getAttribute(KielsonsAPIAttributes.EXPERIENCE_MULTIPLIER);
        if (attributeInstance == null) {
            return originalXP;
        }
        return (int) (originalXP * attributeInstance.getValue());
    }

    @Inject(method = "playerDestroy", at = @At("HEAD"))
    private void Kielson$saveBreakingPlayer(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack stack, CallbackInfo callbackInfo) {
        BREAKING_PLAYER.set(player);
    }

    @Inject(method = "playerDestroy", at = @At("RETURN"))
    private void Kielson$clearBreakingPlayer(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack stack, CallbackInfo callbackInfo) {
        BREAKING_PLAYER.remove();
    }
}
