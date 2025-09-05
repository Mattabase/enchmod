package team.lodestar.enchmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import team.lodestar.enchmod.EnchMod;

public class BookModel extends AbstractHierarchicalModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(EnchMod.path("book"), "main");

    private final ModelPart main;

    public BookModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.main = root.getChild("Main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition Main = partdefinition.addOrReplaceChild("Main", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition Spine = Main.addOrReplaceChild("Spine", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -2.0F, -8.0F, 1.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        PartDefinition RightCover = Main.addOrReplaceChild("RightCover", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -8.0F, 12.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        PartDefinition LeftCover = Main.addOrReplaceChild("LeftCover", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -8.0F, 12.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, -2.9671F));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root().render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return this.main;
    }
}
