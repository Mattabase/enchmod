package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class MarathonData {

    private static final int MARATHON_FADEOUT = 3;
    private static final ResourceLocation MARATHON_MODIFIER = EnchMod.path("marathon_acceleration");

    public static final Codec<MarathonData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("marathonStacks").forGetter(c -> c.marathonStacks),
            Codec.INT.fieldOf("marathonLimit").forGetter(c -> c.marathonLimit),
            Codec.FLOAT.fieldOf("marathonSpeed").forGetter(c -> c.marathonSpeed),
            Codec.INT.fieldOf("marathonPresence").forGetter(c -> c.marathonPresence)
    ).apply(obj, MarathonData::new));

    public static final StreamCodec<ByteBuf, MarathonData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int marathonStacks;
    private int marathonLimit;
    private float marathonSpeed;

    private int marathonPresence;

    public MarathonData() {
    }

    public MarathonData(int marathonStacks, int marathonLimit, float marathonSpeed, int marathonPresence) {
        this.marathonStacks = marathonStacks;
        this.marathonLimit = marathonLimit;
        this.marathonSpeed = marathonSpeed;
        this.marathonPresence = marathonPresence;
    }

    public static MarathonData tickMarathon(LivingEntity entity, int limit, float speed) {
        MarathonData data = entity.getData(ModAttachmentTypes.MARATHON_DATA);
        if (data.marathonLimit < limit) {
            data.marathonLimit = limit;
        }
        if (data.marathonSpeed < speed) {
            data.marathonSpeed = speed;
        }
        data.increment(entity, limit);
        return data;
    }

    public static void decrementMarathon(EntityTickEvent event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            if (entity.level().getGameTime() % 5L == 0) {
                if (entity.hasData(ModAttachmentTypes.MARATHON_DATA)) {
                    MarathonData data = entity.getData(ModAttachmentTypes.MARATHON_DATA);
                    data.decrementMarathon(entity);
                }
            }
        }
    }

    public void decrementMarathon(LivingEntity entity) {
        if (marathonPresence > 0) {
            marathonPresence--;
            if (marathonPresence == 0) {
                reset(entity);
            }
        }
    }

    public void increment(LivingEntity entity, int limit) {
        if (marathonStacks < limit) {
            marathonStacks += 1;
            updateAttribute(entity);
        }
        marathonPresence = MARATHON_FADEOUT;
    }

    public void reset(LivingEntity entity) {
        marathonStacks = 0;
        marathonLimit = 0;
        marathonSpeed = 0;
        marathonPresence = 0;
        updateAttribute(entity);
    }

    public void updateAttribute(LivingEntity entity) {
        var movementSpeed = entity.getAttributes().getInstance(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }
        movementSpeed.removeModifier(MARATHON_MODIFIER);
        if (marathonLimit > 0) {
            float delta = marathonStacks / (float) marathonLimit;
            if (delta > 0) {
                float speedBonus = (marathonSpeed - 1) * delta;
                AttributeModifier modifier = new AttributeModifier(MARATHON_MODIFIER, speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                movementSpeed.addTransientModifier(modifier);
            }
        }
    }

    public float getDelta() {
        if (marathonLimit > 0) {
            return marathonStacks / (float) marathonLimit;
        }
        return 0;
    }
}