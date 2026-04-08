package mdg.mods.customweaponry.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mdg.mods.customweaponry.CustomWeaponry;
import mdg.mods.customweaponry.entity.AnchorHookEntity;
import mdg.mods.customweaponry.registry.ItemRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AnchorRenderer extends EntityRenderer<AnchorHookEntity> {
    private final ItemRenderer itemRenderer;

    public AnchorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(AnchorHookEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {
        poseStack.pushPose();

        poseStack.translate(0.5D, 0.90625D, 0.5D);

        float renderedYaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float renderedPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());

        poseStack.translate(0.5D, 0.90625D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(renderedYaw - 90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(renderedPitch));
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.translate(-0.5D, -0.90625D, -0.5D);

        this.itemRenderer.renderStatic(
                new ItemStack(ItemRegistry.ANCHOR.get()),
                ItemDisplayContext.NONE,
                light,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );

        if (entity.getOwner() instanceof Player player) {
            renderRope(entity, player, partialTicks, poseStack, buffer, light);
        }

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, light);
    }

    private void renderRope(AnchorHookEntity entity, Player player, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // 1. Calculate the start position (The Anchor's Loop)
        // Adjust the '1.0' to match where your loop is in your JSON model
        double anchorLoopX = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double anchorLoopY = Mth.lerp(partialTicks, entity.yOld, entity.getY()) + 0.90625; // Offset for loop
        double anchorLoopZ = Mth.lerp(partialTicks, entity.zOld, entity.getZ());

        // 2. Calculate the end position (Player's Hand)
        // This is a bit simplified; Vanilla uses hand-swing logic for fishing rods
        double playerX = Mth.lerp(partialTicks, player.xOld, player.getX());
        double playerY = Mth.lerp(partialTicks, player.yOld, player.getY()) + player.getEyeHeight() * 0.7;
        double playerZ = Mth.lerp(partialTicks, player.zOld, player.getZ());

        float dx = (float)(playerX - anchorLoopX);
        float dy = (float)(playerY - anchorLoopY);
        float dz = (float)(playerZ - anchorLoopZ);

        ResourceLocation ROPE_TEXTURE = new ResourceLocation(CustomWeaponry.MODID, "textures/entity/gold_chain_rope.png");
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(ROPE_TEXTURE));
        PoseStack.Pose lastPose = poseStack.last();



        // Draw the line (You can loop this to create segments for a "curved" rope)
        for (int i = 0; i <= 16; ++i) {
            float f = (float)i / 16.0F;
            float v =  f * 4.0F;
            vertexConsumer.vertex(lastPose.pose(), dx * f, dy * (f * f + f) * 0.5F, dz * f)
                    .color(255, 255, 255, 255)
                    .uv(0.0F, v)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(packedLight)
                    .normal(lastPose.normal(), 0.0F, 1.0F, 0.0F)
                    .endVertex();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AnchorHookEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
