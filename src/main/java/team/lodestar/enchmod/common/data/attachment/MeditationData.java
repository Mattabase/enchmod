package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class MeditationData {

    public static final Codec<MeditationData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("stillTime").forGetter(c -> c.stillTime)
    ).apply(obj, MeditationData::new));

    private int stillTime;

    public MeditationData() {
    }

    public MeditationData(int stillTime) {
        this.stillTime = stillTime;
    }

    public void increment() {
        stillTime++;
    }

    public void reset() {
        stillTime = 0;
    }

    public int getStillTime() {
        return stillTime;
    }


}
