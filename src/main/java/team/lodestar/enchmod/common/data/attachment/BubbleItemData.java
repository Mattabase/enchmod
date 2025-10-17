package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;

import java.util.*;

public class BubbleItemData {
    public static final Codec<BubbleItemData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("isBubbled").forGetter(c -> c.isBubbled),
            Codec.INT.fieldOf("duration").forGetter(c -> c.age),
            Codec.INT.fieldOf("lifetime").forGetter(c -> c.lifetime),
            Codec.FLOAT.fieldOf("direction").forGetter(c -> c.velocity),
            UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(c -> Optional.ofNullable(c.owner))
    ).apply(obj, BubbleItemData::new));

    public static final StreamCodec<ByteBuf, BubbleItemData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final boolean isBubbled;
    private int age;
    private int lifetime;
    private float velocity;
    private UUID owner;

    private boolean isDirty;
    private boolean shouldPop;

    public BubbleItemData() {
        isBubbled = false;
    }

    public BubbleItemData(int age, int lifetime, float velocity) {
        this(true, age, lifetime, velocity, Optional.empty());
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public BubbleItemData(boolean isBubbled, int age, int lifetime, float velocity, Optional<UUID> owner) {
        this.isBubbled = isBubbled;
        this.age = age;
        this.lifetime = lifetime;
        this.velocity = velocity;
        this.owner = owner.orElse(null);
    }

    public void tick() {
        age++;
        if (age >= lifetime) {
            shouldPop = true;
            setDirty(true);
        }
    }

    public boolean isDirty() {
        return isDirty;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }

    public boolean isBubbled() {
        return isBubbled;
    }

    public int getLifetime() {
        return lifetime;
    }

    public float getVelocity() {
        return velocity;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public UUID getOwner() {
        return owner;
    }

    public boolean shouldPop() {
        return shouldPop;
    }
}