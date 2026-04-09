package mdg.mods.customweaponry.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mdg.mods.customweaponry.CustomWeaponry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class AnchorModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(CustomWeaponry.MODID, "anchor"), "main");
    private final ModelPart bone;

    public AnchorModel(ModelPart root) {
        this.bone = root.getChild("bone");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Use PartPose.ZERO to stay in the hitbox
        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create()
                        // I've flipped the Y-values back to positive for the "Bottom" parts
                        .texOffs(0, 0).addBox(-5.0F, 5.25F, -0.5F, 10.0F, 1.0F, 1.0F)
                        .texOffs(8, 2).addBox(-4.0F, 6.25F, -0.5F, 8.0F, 1.0F, 1.0F)
                        .texOffs(8, 8).addBox(3.0F, 4.25F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(8, 10).addBox(-6.0F, 4.25F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(8, 12).addBox(4.0F, 3.25F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(8, 14).addBox(-7.0F, 3.25F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(14, 16).addBox(5.0F, 1.25F, -0.5F, 2.0F, 2.0F, 1.0F)
                        .texOffs(16, 14).addBox(6.0F, 0.25F, -0.5F, 1.0F, 1.0F, 1.0F)
                        .texOffs(18, 19).addBox(-7.0F, 0.25F, -0.5F, 1.0F, 1.0F, 1.0F)
                        .texOffs(0, 17).addBox(-7.0F, 1.25F, -0.5F, 2.0F, 2.0F, 1.0F)
                        // Shaft - Centering around the middle
                        .texOffs(0, 2).addBox(-1.0F, -5.25F, -1.0F, 2.0F, 11.0F, 2.0F)
                        .texOffs(8, 4).addBox(-2.0F, -5.5F, -0.5F, 4.0F, 1.0F, 1.0F)
                        .texOffs(8, 6).addBox(-2.0F, -8.5F, -0.5F, 4.0F, 1.0F, 1.0F)
                        .texOffs(18, 4).addBox(1.0F, -7.5F, -0.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(14, 19).addBox(-2.0F, -7.5F, -0.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(0, 15).addBox(-4.0F, -2.75F, -0.5F, 3.0F, 1.0F, 1.0F)
                        .texOffs(8, 16).addBox(2.25F, -3.25F, -1.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(16, 10).addBox(-3.25F, -3.25F, -1.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(16, 8).addBox(1.0F, -2.75F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
