package com.kielson.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ClientItemHelper {

    public static void registerDynamicShield(String namespace, String id) {
        ModelLayerLocation modelLayer = new ModelLayerLocation(Identifier.fromNamespaceAndPath(namespace, id), "main");
        ModelLayerRegistry.registerModelLayer(modelLayer, ShieldModel::createLayer);
    }

    public static void generateShield(ItemModelGenerators itemModelGenerator, String namespace, String id, ShieldItem item) {
        id = id.replace(namespace + ":", "");
        Identifier vanillaShieldModelLocation = ModelLocationUtils.getModelLocation(Items.SHIELD);
        var modelLocation = Identifier.fromNamespaceAndPath(namespace, "item/" + id);
        var modelLayer = Identifier.fromNamespaceAndPath(namespace, id);

        ModelTemplate shieldTemplate = new ModelTemplate(Optional.of(vanillaShieldModelLocation), Optional.empty(), TextureSlot.PARTICLE);
        shieldTemplate.create(modelLocation, TextureMapping.singleSlot(TextureSlot.PARTICLE, new Material(ModelLocationUtils.getModelLocation(item))), itemModelGenerator.modelOutput);

        ModelTemplate blockingShieldTemplate = new ModelTemplate(Optional.of(vanillaShieldModelLocation.withSuffix("_blocking")), Optional.empty(), TextureSlot.PARTICLE);
        blockingShieldTemplate.create(modelLocation.withSuffix("_blocking"), TextureMapping.singleSlot(TextureSlot.PARTICLE, new Material(ModelLocationUtils.getModelLocation(item))), itemModelGenerator.modelOutput);

        var model = new ShieldSpecialRenderer.Unbaked(modelLayer, Identifier.fromNamespaceAndPath(namespace, id + "_base"), Identifier.fromNamespaceAndPath(namespace, id + "_base_nopattern"));
        ItemModel.Unbaked normal = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item), model);
        ItemModel.Unbaked blocking = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item, "_blocking"), model);
        itemModelGenerator.itemModelOutput.accept(item, ItemModelUtils.conditional(ShieldSpecialRenderer.DEFAULT_TRANSFORMATION, ItemModelUtils.isUsingItem(), blocking, normal));
    }
}
