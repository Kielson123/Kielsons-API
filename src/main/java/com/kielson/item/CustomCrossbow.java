package com.kielson.item;

import com.kielson.KielsonsAPIAttributes;
import com.kielson.util.RangedWeaponHelper;
import com.kielson.util.RangedWeaponStats;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.kielson.KielsonsAPI.MOD_ID;

public class CustomCrossbow extends CrossbowItem {
    private final RangedWeaponStats stats;

    public CustomCrossbow(RangedWeaponStats stats, Properties settings) {
        super(applyCustomStats(settings, stats));
        this.stats = stats;
    }

    public RangedWeaponStats getStats() {
        return this.stats;
    }

    private static Properties applyCustomStats(Properties settings, RangedWeaponStats stats) {
        RangedWeaponHelper.markCustomRangedProperties(settings);
        return settings.attributes(ItemAttributeModifiers.builder()
                .add(KielsonsAPIAttributes.RANGED_DAMAGE,
                        new AttributeModifier(ResourceLocation.fromNamespaceAndPath(MOD_ID, "custom_crossbow"), stats.damage(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HAND)
                .add(KielsonsAPIAttributes.PULL_TIME,
                        new AttributeModifier(ResourceLocation.fromNamespaceAndPath(MOD_ID, "custom_crossbow"), stats.pullTime(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HAND)
                .build());
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);

        if (charged != null && !charged.isEmpty()) {
            this.performShooting(level, player, hand, stack, getShootingPower(charged), 1.0F, null);
            return InteractionResultHolder.consume(stack);
        }
        if (!player.getProjectile(stack).isEmpty()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void onUseTick(Level level, @NotNull LivingEntity livingEntity, @NotNull ItemStack itemStack, int remainingUseTicks) {
        if (!level.isClientSide()) {
            int maxUseTime = itemStack.getUseDuration(livingEntity);
            int currentUseTicks = maxUseTime - remainingUseTicks;

            int customPullTime = (int) RangedWeaponHelper.getCrossbowCharge(itemStack, livingEntity, (float) this.stats.pullTime());

            if (currentUseTicks >= customPullTime && !CrossbowItem.isCharged(itemStack)) {
                CrossbowItem.tryLoadProjectiles(livingEntity, itemStack);

                SoundSource soundSource = livingEntity instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
                level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                        SoundEvents.CROSSBOW_LOADING_END.value(), soundSource, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.20F);
            }
        }
    }

    public static int getChargeDuration(ItemStack stack, LivingEntity shooter) {
        float basePullTime = stack.getItem() instanceof CustomCrossbow customCrossbow
                ? (float) customCrossbow.stats.pullTime()
                : 1.25F;
        return Math.max(1, (int) RangedWeaponHelper.getCrossbowCharge(stack, shooter, basePullTime));
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        int timeHeld = this.getUseDuration(stack, entity) - timeLeft;
        float charge = (float) timeHeld / (float) CustomCrossbow.getChargeDuration(stack, entity);
        if (charge >= 1.0F && !CrossbowItem.isCharged(stack) && CrossbowItem.tryLoadProjectiles(entity, stack)) {
            ChargingSounds sounds = this.getChargingSounds(stack);
            sounds.end().ifPresent(sound -> level.playSound(
                    null,
                    entity.getX(), entity.getY(), entity.getZ(),
                    sound.value(),
                    entity.getSoundSource(),
                    1.0F,
                    1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F
            ));
        }
    }

    @Override
    protected void shootProjectile(@NotNull LivingEntity shooter, @NotNull Projectile projectile, int index, float power, float uncertainty, float angle, @Nullable LivingEntity targetOverride) {
        super.shootProjectile(shooter, projectile, index, power, uncertainty, angle, targetOverride);

        if (projectile instanceof AbstractArrow arrow) {
            RangedWeaponHelper.applyArrowDamage(shooter, arrow, power, stats.damage());
        }
    }

    @Override
    protected @NotNull Projectile createProjectile(@NotNull Level level, @NotNull LivingEntity shooter, @NotNull ItemStack weapon, @NotNull ItemStack ammo, boolean crit) {
        Projectile proj = super.createProjectile(level, shooter, weapon, ammo, crit);

        if (proj instanceof AbstractArrow arrow) {
            if (shooter.getAttribute(KielsonsAPIAttributes.RANGED_DAMAGE) == null) {
                arrow.setBaseDamage(9 / stats.velocity());
            } else {
                arrow.setBaseDamage(shooter.getAttributeValue(KielsonsAPIAttributes.RANGED_DAMAGE) / stats.velocity());
            }
        }
        return proj;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.CROSSBOW;
    }
}