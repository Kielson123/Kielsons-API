package com.kielson.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.kielson.KielsonsAPIAttributes;
import com.kielson.item.CustomBow;
import com.kielson.item.CustomCrossbow;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.ChargedProjectiles;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ClientItemHelper {

    public static void registerDynamicShield(String namespace, String id) {
        String cleanId = id.replace(namespace + ":", "");
        ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(namespace, cleanId);
        if (BuiltInRegistries.ITEM.containsKey(itemId)) {
            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item instanceof ShieldItem shieldItem) {
                registerDynamicShield(namespace, cleanId, shieldItem);
                return;
            }
        }
        ModelLayerLocation modelLayer = new ModelLayerLocation(itemId, "main");
        EntityModelLayerRegistry.registerModelLayer(modelLayer, ShieldModel::createLayer);
    }

    public static void registerDynamicShield(String namespace, String id, ShieldItem item) {
        String cleanId = id.replace(namespace + ":", "");
        ResourceLocation modelLayerId = ResourceLocation.fromNamespaceAndPath(namespace, cleanId);
        ModelLayerLocation modelLayer = new ModelLayerLocation(modelLayerId, "main");
        EntityModelLayerRegistry.registerModelLayer(modelLayer, ShieldModel::createLayer);

        registerShieldModelPredicate(item);

        if (BuiltinItemRendererRegistry.INSTANCE.get(item) == null) {
            BuiltinItemRendererRegistry.INSTANCE.register(
                    item,
                    new ShieldSpecialRenderer(
                            modelLayerId,
                            ResourceLocation.fromNamespaceAndPath(namespace, cleanId + "_base"),
                            ResourceLocation.fromNamespaceAndPath(namespace, cleanId + "_base_nopattern")
                    )
            );
        }
    }

    public static void registerShieldModelPredicate(ShieldItem item) {
        ItemProperties.register(item, ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    public static void registerBowModelPredicates(Item bow, double defaultPullTime) {
        ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> {
            if (entity == null || entity.getUseItem() != stack) {
                return 0.0F;
            }
            double pullTime = defaultPullTime;
            if (entity.getAttribute(KielsonsAPIAttributes.PULL_TIME) != null) {
                double attrValue = entity.getAttributeValue(KielsonsAPIAttributes.PULL_TIME);
                if (attrValue > 0.0) {
                    pullTime = attrValue;
                }
            }
            float pullTicks = Math.max(0.01F, (float) (pullTime * 20.0));
            return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / pullTicks;
        });
        ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    public static void registerBowModelPredicates(CustomBow bow) {
        registerBowModelPredicates(bow, bow.getStats().pullTime());
    }

    public static void registerCrossbowModelPredicates(Item crossbow) {
        ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> {
            if (entity == null || CrossbowItem.isCharged(stack)) {
                return 0.0F;
            }
            return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float) CustomCrossbow.getChargeDuration(stack, entity);
        });
        ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("charged"),
                (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("firework"), (stack, level, entity, seed) -> {
            ChargedProjectiles chargedProjectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
            return chargedProjectiles != null && chargedProjectiles.contains(Items.FIREWORK_ROCKET) ? 1.0F : 0.0F;
        });
    }

    public static void generateShield(ItemModelGenerators itemModelGenerator, String namespace, String id, ShieldItem item) {
        id = id.replace(namespace + ":", "");
        ResourceLocation vanillaShieldModelLocation = ModelLocationUtils.getModelLocation(Items.SHIELD);
        ResourceLocation modelLocation = ResourceLocation.fromNamespaceAndPath(namespace, "item/" + id);
        ResourceLocation blockingModelLocation = modelLocation.withSuffix("_blocking");
        ResourceLocation particleTexture = ModelLocationUtils.getModelLocation(item);

        ModelTemplate blockingShieldTemplate = new ModelTemplate(
                Optional.of(vanillaShieldModelLocation.withSuffix("_blocking")),
                Optional.empty(),
                TextureSlot.PARTICLE
        );
        blockingShieldTemplate.create(
                blockingModelLocation,
                TextureMapping.singleSlot(TextureSlot.PARTICLE, particleTexture),
                itemModelGenerator.output
        );

        ModelTemplate shieldTemplate = new ModelTemplate(
                Optional.of(vanillaShieldModelLocation),
                Optional.empty(),
                TextureSlot.PARTICLE
        );
        shieldTemplate.create(
                modelLocation,
                TextureMapping.singleSlot(TextureSlot.PARTICLE, particleTexture),
                itemModelGenerator.output,
                (modelId, textures) -> {
                    JsonObject json = shieldTemplate.createBaseTemplate(modelId, textures);
                    JsonArray overrides = new JsonArray();
                    JsonObject override = new JsonObject();
                    JsonObject predicate = new JsonObject();
                    predicate.addProperty("blocking", 1);
                    override.add("predicate", predicate);
                    override.addProperty("model", blockingModelLocation.toString());
                    overrides.add(override);
                    json.add("overrides", overrides);
                    return json;
                }
        );
    }
}
