package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PetrifyingGazeData {

    public static final Codec<PetrifyingGazeData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, PetrifyingGazeTag.CODEC).fieldOf("tags").forGetter(c -> c.tags)
    ).apply(obj, PetrifyingGazeData::new));

    public static final StreamCodec<ByteBuf, PetrifyingGazeData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final Map<UUID, PetrifyingGazeTag> tags;

    public PetrifyingGazeData() {
        tags = new HashMap<>();
    }

    public PetrifyingGazeData(Map<UUID, PetrifyingGazeTag> tags) {
        this.tags = new HashMap<>(tags);
    }

    public boolean hasLooker(LivingEntity looker) {
        return tags.containsKey(looker.getUUID());
    }

    public void addLooker(LivingEntity looker, float potency) {
        UUID uuid = looker.getUUID();
        tags.put(uuid, new PetrifyingGazeTag(looker, potency));
    }

    public void removeLooker(LivingEntity looker) {
        tags.remove(looker.getUUID());
    }

    public void clear() {
        tags.clear();
    }

    public boolean isBeingWatched() {
        return !tags.isEmpty();
    }

    public double getSlowdownStrength() {
        return tags.values().stream().mapToDouble(v -> v.addedPotency).sum();
    }

    public static class PetrifyingGazeTag {

        public static final Codec<PetrifyingGazeTag> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Vec3.CODEC.fieldOf("most_recent_coordinate").forGetter(tag -> tag.mostRecentCoordinate),
                        UUIDUtil.CODEC.fieldOf("the_looker").forGetter(tag -> tag.theLooker),
                        Codec.INT.fieldOf("the_looker_id").forGetter(tag -> tag.theLookerID),
                        Codec.FLOAT.fieldOf("potency").forGetter(tag -> tag.addedPotency)
                ).apply(instance, PetrifyingGazeTag::new)
        );

        public final Vec3 mostRecentCoordinate;
        public final UUID theLooker;
        public final int theLookerID;
        public final float addedPotency;

        public PetrifyingGazeTag(Vec3 mostRecentCoordinate, UUID theLooker, int theLookerID, float addedPotency) {
            this.mostRecentCoordinate = mostRecentCoordinate;
            this.theLooker = theLooker;
            this.theLookerID = theLookerID;
            this.addedPotency = addedPotency;
        }

        public PetrifyingGazeTag(LivingEntity theLooker, float potency) {
            this(theLooker.position(), theLooker.getUUID(), theLooker.getId(), potency);
        }
    }
}