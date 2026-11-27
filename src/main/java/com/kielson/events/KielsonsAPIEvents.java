package com.kielson.events;

import com.kielson.KielsonsAPIAttributes;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;

public class KielsonsAPIEvents {
    public static final Event<Healed> ON_HEAL = EventFactory.createArrayBacked(Healed.class, callbacks -> (livingEntity, original) -> {
        float previous = original;
        for(Healed callback : callbacks) {
            previous = callback.onHeal(livingEntity, previous);
        }
        return previous;
    });
    public static final Event<TickSecond> EVERY_SECOND = EventFactory.createArrayBacked(TickSecond.class, callbacks -> livingEntity -> {
        for(TickSecond callback : callbacks) {
            callback.everySecond(livingEntity);
        }
    });
    public static final Event<TickMinute> EVERY_MINUTE = EventFactory.createArrayBacked(TickMinute.class, callbacks -> livingEntity -> {
        for(TickMinute callback : callbacks) {
            callback.everyMinute(livingEntity);
        }
    });

    @FunctionalInterface
    public interface Healed {
        float onHeal(final LivingEntity livingEntity, final float original);
    }
    @FunctionalInterface
    public interface TickSecond {
        void everySecond(final LivingEntity livingEntity);
    }
    @FunctionalInterface
    public interface TickMinute {
        void everyMinute(final LivingEntity livingEntity);
    }

    public static void initialize() {
        KielsonsAPIEvents.ON_HEAL.register((livingEntity, original) -> {
            if(original == 0f || livingEntity.getAttribute(KielsonsAPIAttributes.HEALING_MULTIPLIER) == null) return original;
            return (float) (original * livingEntity.getAttributeValue(KielsonsAPIAttributes.HEALING_MULTIPLIER));
        });
        KielsonsAPIEvents.EVERY_SECOND.register(livingEntity -> {
            if (!livingEntity.level().isClientSide() && livingEntity.getAttribute(KielsonsAPIAttributes.PASSIVE_REGENERATION) != null) {
                double attributeValue = livingEntity.getAttributeValue(KielsonsAPIAttributes.PASSIVE_REGENERATION);
                if (attributeValue > 0) {
                    livingEntity.heal((float) attributeValue);
                }
            }
        });
    }
}
