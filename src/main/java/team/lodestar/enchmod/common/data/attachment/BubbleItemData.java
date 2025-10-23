package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class BubbleItemData {
    public static final Codec<BubbleItemData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("duration").forGetter(c -> c.age),
            Codec.INT.fieldOf("lifetime").forGetter(c -> c.lifetime),
            Codec.FLOAT.fieldOf("speed").forGetter(c -> c.speed),
            UUIDUtil.CODEC.optionalFieldOf("bubbleOwner").forGetter(c -> Optional.ofNullable(c.bubbleOwner))
    ).apply(obj, BubbleItemData::new));

    public static final StreamCodec<ByteBuf, BubbleItemData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int age;
    private int lifetime;
    private float speed;
    private UUID bubbleOwner;

    public BubbleItemData() {
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public BubbleItemData(int age, int lifetime, float speed, Optional<UUID> bubbleOwner) {
        this.age = age;
        this.lifetime = lifetime;
        this.speed = speed;
        this.bubbleOwner = bubbleOwner.orElse(null);
    }

    public void placeInBubble(int lifetime, float speed) {
        this.age = 0;
        this.lifetime = lifetime;
        this.speed = speed;
    }

    public boolean tick(ServerLevel level, ItemEntity entity) {
        age++;
        var movement = entity.getDeltaMovement();
        float horizontalSlowdown = 0.96f;
        double x = movement.x * horizontalSlowdown;
        double y = (movement.y - 0.0002f) * 0.86f;
        double z = movement.z * horizontalSlowdown;
        entity.setDeltaMovement(new Vec3(x, y, z));
        var owner = getBubbleOwner(level);
        if (owner != null) {
            var itemPos = entity.position().add(0, entity.getBbHeight() / 2f, 0);
            var ownerPos = owner.position().add(0, owner.getBbHeight() / 2f, 0);
            var direction = ownerPos.subtract(itemPos).normalize();
            var itemVelocity = entity.getDeltaMovement();
            float scalar = (float) Mth.clamp(itemVelocity.length(), 0.1f, 3);
            float speed = getSpeed() * scalar;
            entity.setDeltaMovement(itemVelocity.add(direction.scale(speed)));
        }

        entity.hurtMarked = true;
        return age >= lifetime;
    }

    public boolean isBubbled() {
        return lifetime > 0;
    }

    public float getSpeed() {
        return speed;
    }

    public void setBubbleOwner(UUID bubbleOwner) {
        this.bubbleOwner = bubbleOwner;
    }

    public LivingEntity getBubbleOwner(ServerLevel level) {
        return level.getEntity(bubbleOwner) instanceof LivingEntity living ? living : null;
    }
}