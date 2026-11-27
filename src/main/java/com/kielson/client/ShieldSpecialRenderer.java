package com.kielson.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

public class ShieldSpecialRenderer implements SpecialModelRenderer<DataComponentMap> {
    public static final Transformation DEFAULT_TRANSFORMATION = new Transformation(null, null, new Vector3f(1.0F, -1.0F, -1.0F), null);

    private final MaterialSet materials;
    private final ShieldModel model;
    private final Material baseMaterial;
    private final Material baseMaterialNoPattern;

    public ShieldSpecialRenderer(final MaterialSet materials, final ShieldModel model, Material baseMaterial, Material baseMaterialNoPattern) {
        this.materials = materials;
        this.model = model;
        this.baseMaterial = baseMaterial;
        this.baseMaterialNoPattern = baseMaterialNoPattern;
    }

    @Override
    public @Nullable DataComponentMap extractArgument(final ItemStack stack) {
        return stack.immutableComponents();
    }

    @Override
    public void submit(
            final @Nullable DataComponentMap components,
            final @NonNull ItemDisplayContext displayContext,
            final @NonNull PoseStack poseStack,
            final @NonNull SubmitNodeCollector submitNodeCollector,
            final int lightCoords,
            final int overlayCoords,
            final boolean hasFoil,
            final int outlineColor
    ) {
        BannerPatternLayers patterns = components != null ? components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY) : BannerPatternLayers.EMPTY;
        DyeColor baseColor = components != null ? components.get(DataComponents.BASE_COLOR) : null;
        boolean hasPatterns = !patterns.layers().isEmpty() || baseColor != null;
        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        Material base = hasPatterns ? this.baseMaterial : this.baseMaterialNoPattern;
        submitNodeCollector.submitModelPart(
                this.model.handle(),
                poseStack,
                this.model.renderType(base.atlasLocation()),
                lightCoords,
                overlayCoords,
                this.materials.get(base),
                false,
                false,
                -1,
                null,
                outlineColor
        );
        if (hasPatterns) {
            BannerRenderer.submitPatterns(
                    this.materials,
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    overlayCoords,
                    this.model,
                    Unit.INSTANCE,
                    base,
                    false,
                    Objects.requireNonNullElse(baseColor, DyeColor.WHITE),
                    patterns,
                    hasFoil,
                    null,
                    outlineColor
            );
        } else {
            submitNodeCollector.submitModelPart(
                    this.model.plate(),
                    poseStack,
                    this.model.renderType(base.atlasLocation()),
                    lightCoords,
                    overlayCoords,
                    this.materials.get(base),
                    false,
                    hasFoil,
                    -1,
                    null,
                    outlineColor
            );
        }
        poseStack.popPose();
    }

    @Override
    public void getExtents(final @NonNull Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        this.model.root().getExtentsForGui(poseStack, output);
    }

    public record Unbaked(Identifier modelLayer, Identifier base, Identifier noPattern) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec((i) -> i.group(
                Identifier.CODEC.fieldOf("model_layer").forGetter(Unbaked::modelLayer),
                Identifier.CODEC.fieldOf("texture").forGetter(Unbaked::base),
                Identifier.CODEC.fieldOf("no_pattern_texture").forGetter(Unbaked::noPattern)
        ).apply(i, Unbaked::new));

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public @NonNull SpecialModelRenderer<?> bake(final BakingContext context) {
            return new ShieldSpecialRenderer(
                    context.materials(),
                    new ShieldModel(context.entityModelSet().bakeLayer(new ModelLayerLocation(modelLayer, "main"))),
                    Sheets.SHIELD_MAPPER.apply(this.base),
                    Sheets.SHIELD_MAPPER.apply(this.noPattern)
            );
        }
    }
}
