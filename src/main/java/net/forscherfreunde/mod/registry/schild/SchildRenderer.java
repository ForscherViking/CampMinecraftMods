package net.forscherfreunde.mod.registry.schild;

import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.forscherfreunde.mod.TestMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.ShieldEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/*
 * Zeichnet einen eigenen Schild mit dem 3D-Modell vom normalen Minecraft-Schild,
 * aber mit eurer eigenen Textur aus  assets/forscherfreundemod/textures/schild/<name>.png
 *
 * Nicht anfassen - wird automatisch für jeden Schild aus Mod.SchildHinzufuegen(...) benutzt.
 */
public class SchildRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {

    private final String name;
    private final Identifier textur;
    private ShieldEntityModel modell;
    private boolean texturGeprueft = false;

    public SchildRenderer(String name) {
        this.name = name;
        this.textur = new Identifier(TestMod.MOD_ID, "textures/schild/" + name + ".png");
    }

    @Override
    public void render(ItemStack stack, ModelTransformationMode mode, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (modell == null) {
            modell = new ShieldEntityModel(client.getEntityModelLoader().getModelPart(EntityModelLayers.SHIELD));
        }
        if (!texturGeprueft) {
            texturGeprueft = true;
            if (client.getResourceManager().getResource(textur).isEmpty()) {
                TestMod.LOGGER.warn("Schild '" + name + "': Textur fehlt! Lege das Bild hier ab: assets/"
                        + textur.getNamespace() + "/" + textur.getPath());
            }
        }

        matrices.push();
        matrices.scale(1.0F, -1.0F, -1.0F);
        // Cutout statt Solid: so dürfen Schilde auch durchsichtige Stellen (Löcher) haben
        VertexConsumer vertexConsumer = ItemRenderer.getDirectItemGlintConsumer(
                vertexConsumers, RenderLayer.getEntityCutoutNoCull(textur), true, stack.hasGlint());
        modell.getHandle().render(matrices, vertexConsumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        modell.getPlate().render(matrices, vertexConsumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }
}
