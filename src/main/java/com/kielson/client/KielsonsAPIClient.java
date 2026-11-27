package com.kielson.client;

import com.kielson.item.CustomBow;
import com.kielson.item.CustomCrossbow;
import com.kielson.item.CustomShield;
import com.kielson.util.TooltipHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class KielsonsAPIClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            TooltipHelper.updateTooltipText(stack, lines);
        });

        ClientItemHelper.registerBowModelPredicates(Items.BOW, 1.0);
        ClientItemHelper.registerCrossbowModelPredicates(Items.CROSSBOW);

        for (Item item : BuiltInRegistries.ITEM) {
            registerCustomItemPredicates(item);
        }
        RegistryEntryAddedCallback.event(BuiltInRegistries.ITEM).register((rawId, id, item) -> registerCustomItemPredicates(item));
    }

    private static void registerCustomItemPredicates(Item item) {
        if (item instanceof CustomBow customBow) {
            ClientItemHelper.registerBowModelPredicates(customBow);
        } else if (item instanceof CustomCrossbow customCrossbow) {
            ClientItemHelper.registerCrossbowModelPredicates(customCrossbow);
        } else if (item instanceof CustomShield customShield) {
            ClientItemHelper.registerShieldModelPredicate(customShield);
        }
    }
}
