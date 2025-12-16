package team.lodestar.enchmod.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.BombArrowBombAttachmentData;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.mixin_extras.AgeableListModelAccessor;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.helpers.RenderHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class BombArrowLayer<T extends LivingEntity, M extends AgeableListModel<T>> extends RenderLayer<T, M> {

    private static final RenderTypeToken DEFAULT = RenderTypeToken.createToken(EnchMod.path("textures/entity/bomb/default.png"));
    private static final RenderTypeToken FIRE = RenderTypeToken.createToken(EnchMod.path("textures/entity/bomb/fire.png"));
    private static final RenderTypeToken FROST = RenderTypeToken.createToken(EnchMod.path("textures/entity/bomb/frost.png"));
    private static final RenderTypeToken FLUX = RenderTypeToken.createToken(EnchMod.path("textures/entity/bomb/flux.png"));
    private static final RenderTypeToken INFINITY = RenderTypeToken.createToken(EnchMod.path("textures/entity/bomb/infinity.png"));


    private final EntityRenderDispatcher dispatcher;

    public BombArrowLayer(EntityRendererProvider.Context context, LivingEntityRenderer<T, M> renderer) {
        super(renderer);
        this.dispatcher = context.getEntityRenderDispatcher();
    }

    public static void addLayer(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> entityType : event.getEntityTypes()) {
            EntityRenderer<?> renderer = event.getRenderer(entityType);
            if (renderer instanceof LivingEntityRenderer livingEntityRenderer) {
                addLayer(event.getContext(), livingEntityRenderer);
            }
        }
    }

    public static <T extends LivingEntity, M extends AgeableListModel<T>> void addLayer(EntityRendererProvider.Context context, LivingEntityRenderer<T, M> renderer) {
        BombArrowLayer<T, M> layer = new BombArrowLayer<>(context, renderer);
        renderer.addLayer(layer);
    }

    @SuppressWarnings("NullableProblems")
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!livingEntity.hasData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA)) {
            return;
        }
        BombArrowBombAttachmentData data = livingEntity.getData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);

        RandomSource randomsource = RandomSource.create(livingEntity.getId());
        var toRemove = new ArrayList<BombArrowBombAttachmentData.BombAttachment>();
        for (BombArrowBombAttachmentData.BombAttachment bombAttachment : data.getBombAttachments()) {
            if (!bombAttachment.getVisualData().isBomb) {
                toRemove.add(bombAttachment);
                continue;
            }
            Optional<ModelPart> optional = getRandomModelPart(randomsource);
            if (optional.isPresent()) {
                poseStack.pushPose();
                var modelPart = optional.get();
                ModelPart.Cube modelpart$cube = modelPart.getRandomCube(randomsource);
                modelPart.translateAndRotate(poseStack);
                float f = randomsource.nextFloat();
                float f1 = randomsource.nextFloat();
                float f2 = randomsource.nextFloat();
                float f3 = Mth.lerp(f, modelpart$cube.minX, modelpart$cube.maxX) / 16.0F;
                float f4 = Mth.lerp(f1, modelpart$cube.minY, modelpart$cube.maxY) / 16.0F;
                float f5 = Mth.lerp(f2, modelpart$cube.minZ, modelpart$cube.maxZ) / 16.0F;
                poseStack.translate(f3, f4, f5);
                f = -1.0F * (f * 2.0F - 1.0F);
                f1 = -1.0F * (f1 * 2.0F - 1.0F);
                f2 = -1.0F * (f2 * 2.0F - 1.0F);
                renderArrow(poseStack, buffer, bombAttachment, packedLight, livingEntity, f, f1, f2, partialTicks);
                poseStack.popPose();
            }
        }
        data.getBombAttachments().removeAll(toRemove);
    }

    protected void renderArrow(PoseStack poseStack, MultiBufferSource buffer, BombArrowBombAttachmentData.BombAttachment bombAttachment, int packedLight, Entity entity, float x, float y, float z, float partialTick) {
        float f = Mth.sqrt(x * x + z * z);
        EntityType<?> arrowType = bombAttachment.getArrowType();
        if (arrowType.create(entity.level()) instanceof AbstractArrow arrow) {
            ArrowProjectileData data = new ArrowProjectileData();
            data.visualData = bombAttachment.getVisualData();
            arrow.setData(ModAttachmentTypes.ARROW_PROJECTILE_DATA, data);

            arrow.setPos(entity.position());
            arrow.setYRot((float) (Math.atan2(x, z) * 180.0F / (float) Math.PI));
            arrow.setXRot((float) (Math.atan2(y, f) * 180.0F / (float) Math.PI));
            arrow.yRotO = arrow.getYRot();
            arrow.xRotO = arrow.getXRot();
            this.dispatcher.render(arrow, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, buffer, packedLight);
        }
    }

    public static void renderBomb(EntityRenderDispatcher renderer, PoseStack poseStack, Entity entity, float scale) {
        var builder = VFXBuilders.createWorld().setLightLevel(entity.blockPosition());
        poseStack.pushPose();
        poseStack.mulPose(renderer.cameraOrientation());
        var token = getBombToken(entity);
        var bomb = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(token);
        builder.setRenderType(bomb).renderQuad(poseStack, scale);
        poseStack.popPose();
    }

    public static RenderTypeToken getBombToken(Entity entity) {
        boolean isInfinity = entity instanceof InfinityHandler.IInfinityState state && state.isInfinitySourced();
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        var token = isInfinity ? INFINITY : DEFAULT;
        token = aspectData.pickAspectedThing(FIRE, FROST, FLUX, token);
        return token;
    }

    public Optional<ModelPart> getRandomModelPart(RandomSource randomSource) {
        List<ModelPart> list = new ArrayList<>();
        if (getParentModel() instanceof AgeableListModelAccessor accessor) {
            if (randomSource.nextBoolean()) {
                accessor.enchmod$getHeadParts().forEach(list::add);
            } else {
                accessor.enchmod$getBodyParts().forEach(list::add);
            }
        }
        else if ((Object)getParentModel() instanceof HierarchicalModel hierarchicalModel) {
            list.addAll(hierarchicalModel.root().getAllParts().toList());
        }
        list.removeIf(ModelPart::isEmpty);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(list.get(randomSource.nextInt(list.size())));
    }
}