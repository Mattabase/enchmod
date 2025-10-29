package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.*;

public class VectorReadingData {

    public static final int UNIQUE_ANGLES = 16;
    public static final float ANGLE_THRESHOLD = 2f / UNIQUE_ANGLES * 6.28f;

    public static final Codec<VectorReadingData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            UnfavorableAngle.CODEC.listOf().fieldOf("unfavorableAngles").forGetter(c -> c.unfavorableAngles),
            Codec.INT.fieldOf("bindingTime").forGetter(c -> c.bindingTime)
    ).apply(obj, VectorReadingData::new));

    public static final StreamCodec<ByteBuf, VectorReadingData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private List<UnfavorableAngle> unfavorableAngles = Collections.emptyList();

    private int bindingTime;

    public VectorReadingData() {
    }

    public VectorReadingData(List<UnfavorableAngle> unfavorableAngles, int bindingTime) {
        this.unfavorableAngles = unfavorableAngles;
    }

    public boolean shouldPlayIndicatorSound() {
        bindingTime++;
        int[] soundTiming = new int[]{24, 48, 72, 96};
        for (int i : soundTiming) {
            if (bindingTime == i) {
                return true;
            }
        }
        return false;
    }

    public VectorReadingData addAngle(Level level, float damage) {
        if (getActiveAngles() == UNIQUE_ANGLES) {
            return this;
        }
        int angleIndex;
        //TODO: replace this with something that's not a while loop
        while (true) {
            angleIndex = level.getRandom().nextInt(VectorReadingData.UNIQUE_ANGLES);
            if (unfavorableAngles.isEmpty()) {
                break;
            }
            boolean canBreak = true;
            for (UnfavorableAngle unfavorableAngle : unfavorableAngles) {
                if (unfavorableAngle.angleIndex == angleIndex) {
                    canBreak = false;
                    break;
                }
            }
            if (canBreak) {
                break;
            }
        }
        var newAngles = new ArrayList<>(unfavorableAngles);
        newAngles.add(new UnfavorableAngle(angleIndex, damage));
        return new VectorReadingData(List.copyOf(newAngles), 0);
    }

    public List<UnfavorableAngle> getUnfavorableAngles() {
        return unfavorableAngles;
    }

    public int getActiveAngles() {
        return unfavorableAngles.size();
    }

    public Optional<UnfavorableAngle> findUnfavorableAngle(LivingEntity target, Entity directAttacker) {
        var validAngles = unfavorableAngles.stream().filter(a -> a.doesDirectionMatch(target, directAttacker)).toList();
        if (validAngles.isEmpty()) {
            return Optional.empty();
        }
        UnfavorableAngle chosenAngle = null;
        double damageBonus = 0;
        for (UnfavorableAngle validAngle : validAngles) {
            if (validAngle.damage > damageBonus) {
                damageBonus = validAngle.damage;
                chosenAngle = validAngle;
            }
        }
        return Optional.ofNullable(chosenAngle);
    }

    public record UnfavorableAngle(int angleIndex, float damage) {
        public static final Codec<UnfavorableAngle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("angleIndex").forGetter(UnfavorableAngle::angleIndex),
                Codec.FLOAT.fieldOf("damage").forGetter(UnfavorableAngle::damage)
        ).apply(instance, UnfavorableAngle::new));

        public boolean doesDirectionMatch(LivingEntity target, Entity directAttacker) {
            var targetPosition = target.position().add(0, target.getBbHeight() / 2, 0);
            var attackerPosition = directAttacker.position().add(0, directAttacker.getBbHeight()/2, 0);

            var angle = getAngle();
            var direction = targetPosition.subtract(attackerPosition).normalize();
            float inboundAngle = (float) Mth.atan2(direction.x, direction.z) + 3.14f;
            double difference = Mth.abs(angle - inboundAngle);
            return difference <= ANGLE_THRESHOLD;
        }

        public float getAngle() {
            return angleIndex / (float) VectorReadingData.UNIQUE_ANGLES * 6.28f;
        }
    }
}