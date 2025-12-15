package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.VisualArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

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

    public void addBombAttachment(AbstractArrow arrow, LivingEntity target, int countdown, float damage, float radius) {
        var targetCenter = target.position().add(0, target.getBbHeight()/2, 0);
        var arrowCenter = arrow.position().add(0, arrow.getBbHeight()/2, 0);
        var direction = targetCenter.subtract(arrowCenter).normalize();
        Entity owner = arrow.getOwner();
        VisualArrowProjectileData visualData = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA).visualData;
        bombAttachments.add(new BombAttachment(arrow.getType(), visualData.copy(), direction, owner != null ? owner.getUUID() : null, countdown, damage, radius));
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

    public static final class BombAttachment {

        public static final Codec<BombAttachment> CODEC = RecordCodecBuilder.create(obj -> obj.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("arrowType").forGetter(c -> c.arrowType),
                VisualArrowProjectileData.CODEC.optionalFieldOf("visualData", new VisualArrowProjectileData()).forGetter(c -> c.visualData),
                Vec3.CODEC.fieldOf("attachmentDirection").forGetter(c -> c.attachmentDirection),
                UUIDUtil.CODEC.fieldOf("attacker").forGetter(c -> c.attacker),
                Codec.INT.fieldOf("countdown").forGetter(c -> c.countdown),
                Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
                Codec.FLOAT.fieldOf("radius").forGetter(c -> c.radius),
                Codec.INT.optionalFieldOf("timer", 0).forGetter(c -> c.timer)
        ).apply(obj, BombAttachment::new));

        private final EntityType<?> arrowType;
        private final VisualArrowProjectileData visualData;
        private final Vec3 attachmentDirection;
        private final UUID attacker;
        private final int countdown;
        private final float damage;
        private final float radius;
        private int timer;

        public BombAttachment(EntityType<?> arrowType, VisualArrowProjectileData visualData, Vec3 attachmentDirection, UUID attacker, int countdown, float damage, float radius, int timer) {
            this.arrowType = arrowType;
            this.visualData = visualData;
            this.attachmentDirection = attachmentDirection;
            this.attacker = attacker;
            this.countdown = countdown;
            this.damage = damage;
            this.radius = radius;
            this.timer = timer;
        }

        public BombAttachment(EntityType<?> arrowType, VisualArrowProjectileData visualData, Vec3 attachmentDirection, UUID attacker, int countdown, float damage, float radius) {
            this(arrowType, visualData, attachmentDirection, attacker, countdown, damage, radius, 0);
        }

        public boolean tick() {
            timer++;
            return timer >= countdown;
        }

        public EntityType<?> getArrowType() {
            return arrowType;
        }

        public VisualArrowProjectileData getVisualData() {
            return visualData;
        }

        public Vec3 getAttachmentDirection() {
            return attachmentDirection;
        }

        public UUID getAttacker() {
            return attacker;
        }

        public float getDamage() {
            return damage;
        }

        public float getRadius() {
            return radius;
        }
    }
}