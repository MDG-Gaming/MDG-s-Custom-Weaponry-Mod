package mdg.mods.customweaponry.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mdg.mods.customweaponry.CustomWeaponry;
import mdg.mods.customweaponry.entity.AnchorHookEntity;
import mdg.mods.customweaponry.entity.model.AnchorModel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class AnchorRenderer extends EntityRenderer<AnchorHookEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(CustomWeaponry.MODID, "textures/entity/anchor.png");
    public static final ResourceLocation CHAIN_TEXTURE = new ResourceLocation(CustomWeaponry.MODID, "textures/entity/gold_chain_rope.png");

    private final AnchorModel<AnchorHookEntity>  model;

    public AnchorRenderer(EntityRendererProvider.Context context) {
        super(context);

        this.model = new AnchorModel<>(context.bakeLayer(AnchorModel.LAYER_LOCATION));
    }

    @Override
    public void render(AnchorHookEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        // 1. Move the model to the center of the entity hitbox
        // Entity height is usually centered around its 'eye' or 'feet'
        poseStack.translate(0.0D, -0.5D, 0.0D);

        // 2. Scale it up so we can actually see the anchor!
        poseStack.scale(2.0F, 2.0F, 2.0F);

        // 3. Rotation Logic (Adjust these offsets if it faces sideways/backwards)
        float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());

        // Rotate horizontal (adjust -90 until 'front' is forward)
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));

        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));

        // C. Rotate Vertical (Pitch)
        poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));

        // 4. Draw
        VertexConsumer vertexconsumer = buffer.getBuffer(this.model.renderType(this.getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderChain(AnchorHookEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        Entity owner = entity.getOwner();
        if (owner == null) return;

        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.getPosition();

        double anchorX = Mth.lerp(partialTicks, entity.xOld, entity.getX()) - camPos.x;
        double anchorY = Mth.lerp(partialTicks, entity.yOld, entity.getY()) - camPos.y + 0.547F;
        double anchorZ = Mth.lerp(partialTicks, entity.zOld, entity.getZ()) - camPos.z;

        double playerX = Mth.lerp(partialTicks, owner.xo, owner.getX()) - camPos.x;
        double playerY = Mth.lerp(partialTicks, owner.yo, owner.getY() + 1.0D) - camPos.y;
        double playerZ = Mth.lerp(partialTicks, owner.zo, owner.getZ()) - camPos.z;

        float dx = (float)(playerX - anchorX);
        float dy = (float)(playerY - anchorY);
        float dz = (float)(playerZ - anchorZ);

        Vec3 chainDir = new Vec3(dx, dy, dz).normalize();
        Vec3 camDir = new Vec3(anchorX, anchorY, anchorZ).normalize();
        Vec3 perp = chainDir.cross(camDir).normalize().scale(0.025F);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(CHAIN_TEXTURE));

        PoseStack.Pose pose = poseStack.last();
        Matrix4f m4 = pose.pose();
        Matrix3f m3 = pose.normal();

        float px = (float) perp.x;
        float py = (float) perp.y;
        float pz = (float) perp.z;

        int segments = Math.max(1, (int)(Math.sqrt(dx*dx + dy*dy + dz*dz) * 8));

        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;

            float x0 = (float)(anchorX + dx * t0);
            float y0 = (float)(anchorY + dy * t0);
            float z0 = (float)(anchorZ + dz * t0);

            float x1 = (float)(anchorX + dx * t1);
            float y1 = (float)(anchorY + dy * t1);
            float z1 = (float)(anchorZ + dz * t1);


            consumer.vertex(m4, x0 - px, y0 - py, z0 - pz).color(255,255,255,255)
                    .uv(0, t0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
            consumer.vertex(m4, x0 + px, y0 + py, z0 + pz).color(255,255,255,255)
                    .uv(1, t0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
            consumer.vertex(m4, x1 + px, y1 + py, z1 + pz).color(255,255,255,255)
                    .uv(1, t1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
            consumer.vertex(m4, x1 - px, y1 - py, z1 - pz).color(255,255,255,255)
                    .uv(0, t1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(m3, 0, 1, 0).endVertex();
        }
    }


    @Override
    public ResourceLocation getTextureLocation(AnchorHookEntity entity) {
        return TEXTURE;
    }
}
