package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.VisualArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.BombArrowData;
import team.lodestar.enchmod.core.handlers.BombArrowsHandler;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.modules.toolkit.codec.LodestoneStreamCodecs;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class BombArrowBombAttachmentData {

    public static final Codec<BombArrowBombAttachmentData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            BombAttachment.CODEC.listOf().optionalFieldOf("bombAttachments", List.of()).forGetter(c -> c.bombAttachments)
    ).apply(obj, BombArrowBombAttachmentData::new));

    public static final StreamCodec<ByteBuf, BombArrowBombAttachmentData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    protected List<BombAttachment> bombAttachments = new ArrayList<>();

    public BombArrowBombAttachmentData() {
    }

    public BombArrowBombAttachmentData(List<BombAttachment> bombAttachments) {
        super();
        this.bombAttachments = new ArrayList<>(bombAttachments);
    }

    public List<BombAttachment> getBombAttachments() {
        return bombAttachments;
    }

    public boolean isEmpty() {
        return bombAttachments.isEmpty();
    }

    public void addBombAttachment(AbstractArrow arrow, LivingEntity target) {
        var targetCenter = target.position().add(0, target.getBbHeight() / 2, 0);
        var arrowCenter = arrow.position().add(0, arrow.getBbHeight() / 2, 0);
        var direction = targetCenter.subtract(arrowCenter).normalize();
        Entity owner = arrow.getOwner();
        var arrowData = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA).copy();
        var aspectData = arrow.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA).copy(BombArrowsHandler.ASPECT_POTENCY);
        boolean isInfinity = InfinityHandler.isInfinityProjectile(arrow);
        UUID attacker = owner != null ? owner.getUUID() : null;
        bombAttachments.add(new BombAttachment(arrow.getType(), arrow.firedFromWeapon, arrowData, aspectData, direction, attacker, isInfinity));
    }

    public boolean tickBombAttachments(Consumer<BombAttachment> detonator) {
        var toRemove = new ArrayList<BombAttachment>();
        for (BombAttachment bombAttachment : bombAttachments) {
            if (bombAttachment.tick()) {
                detonator.accept(bombAttachment);
                toRemove.add(bombAttachment);
            }
        }
        if (!toRemove.isEmpty()) {
            bombAttachments.removeAll(toRemove);
            return true;
        }
        return false;
    }

    public record BombAttachment(EntityType<?> arrowType, ItemStack weapon, ArrowProjectileData arrowData, EnchantedAspectData aspectData,
                                 Vec3 attachmentDirection, UUID attacker, boolean isInfinity) {
        public static final Codec<BombAttachment> CODEC = RecordCodecBuilder.create(obj -> obj.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("arrowType").forGetter(c -> c.arrowType()),
                ItemStack.SIMPLE_ITEM_CODEC.fieldOf("weapon").forGetter(c -> c.weapon()),
                ArrowProjectileData.CODEC.fieldOf("arrowData").forGetter(c -> c.arrowData()),
                EnchantedAspectData.CODEC.fieldOf("aspectData").forGetter(c -> c.aspectData()),
                Vec3.CODEC.fieldOf("attachmentDirection").forGetter(c -> c.attachmentDirection()),
                UUIDUtil.CODEC.fieldOf("attacker").forGetter(BombAttachment::attacker),
                Codec.BOOL.fieldOf("isInfinity").forGetter(c -> c.isInfinity())
        ).apply(obj, BombAttachment::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BombAttachment> STREAM_CODEC =
                LodestoneStreamCodecs.composite(
                        ByteBufCodecs.registry(Registries.ENTITY_TYPE), BombAttachment::arrowType,
                        ItemStack.STREAM_CODEC, BombAttachment::weapon,
                        ArrowProjectileData.STREAM_CODEC, BombAttachment::arrowData,
                        EnchantedAspectData.STREAM_CODEC, BombAttachment::aspectData,
                        ByteBufCodecs.fromCodec(Vec3.CODEC), BombAttachment::attachmentDirection,
                        UUIDUtil.STREAM_CODEC, BombAttachment::attacker,
                        ByteBufCodecs.BOOL, BombAttachment::isInfinity,
                        BombAttachment::new
                );

        public boolean tick() {
            var bombData = arrowData.bombData;
            if (bombData == null) {
                return false;
            }
            return bombData.bombTimer++ >= bombData.delay;
        }
    }
}