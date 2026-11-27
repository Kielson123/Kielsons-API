package com.kielson.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public class ShieldSpecialRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {
    private final ModelLayerLocation modelLayer;
    private final Material baseMaterial;
    private final Material noPatternMaterial;
    private ShieldModel model;
    private EntityModelSet bakedFrom;

    public ShieldSpecialRenderer(ModelLayerLocation modelLayer, Material baseMaterial, Material noPatternMaterial) {
        this.modelLayer = modelLayer;
        this.baseMaterial = baseMaterial;
        this.noPatternMaterial = noPatternMaterial;
    }

    public ShieldSpecialRenderer(ResourceLocation modelLayer, ResourceLocation baseTexture, ResourceLocation noPatternTexture) {
        this(
                new ModelLayerLocation(modelLayer, "main"),
                new Material(Sheets.SHIELD_SHEET, baseTexture.withPrefix("entity/shield/")),
                new Material(Sheets.SHIELD_SHEET, noPatternTexture.withPrefix("entity/shield/"))
        );
    }

    private ShieldModel getOrBakeModel() {
        EntityModelSet entityModels = Minecraft.getInstance().getEntityModels();
        if (this.model == null || this.bakedFrom != entityModels) {
            this.bakedFrom = entityModels;
            this.model = new ShieldModel(entityModels.bakeLayer(this.modelLayer));
        }
        return this.model;
    }

    @Override
    public void render(ItemStack stack, ItemDisplayContext mode, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay) {
        ShieldModel shieldModel = getOrBakeModel();
        BannerPatternLayers patterns = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor baseColor = stack.get(DataComponents.BASE_COLOR);
        boolean hasPatterns = !patterns.layers().isEmpty() || baseColor != null;

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        Material material = hasPatterns ? this.baseMaterial : this.noPatternMaterial;
        VertexConsumer vertexConsumer = material.sprite().wrap(
                ItemRenderer.getFoilBufferDirect(bufferSource, shieldModel.renderType(material.atlasLocation()), true, stack.hasFoil())
        );
        shieldModel.handle().render(poseStack, vertexConsumer, light, overlay);

        if (hasPatterns) {
            BannerRenderer.renderPatterns(
                    poseStack,
                    bufferSource,
                    light,
                    overlay,
                    shieldModel.plate(),
                    material,
                    false,
                    Objects.requireNonNullElse(baseColor, DyeColor.WHITE),
                    patterns,
                    stack.hasFoil()
            );
        } else {
            shieldModel.plate().render(poseStack, vertexConsumer, light, overlay);
        }
        poseStack.popPose();
    }
}
