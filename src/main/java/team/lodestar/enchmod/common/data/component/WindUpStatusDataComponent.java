package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;

public record WindUpStatusDataComponent(long mostRecentItemUsage, boolean isCharged) {

    public static final Codec<WindUpStatusDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    Codec.LONG.fieldOf("mostRecentItemUsage").forGetter(WindUpStatusDataComponent::mostRecentItemUsage),
                    Codec.BOOL.fieldOf("isCharged").forGetter(WindUpStatusDataComponent::isCharged)
            ).apply(obj, WindUpStatusDataComponent::new));

    public WindUpStatusDataComponent(ServerLevel level) {
        this(level.getGameTime(), false);
    }

    public WindUpStatusDataComponent setCharged() {
        return new WindUpStatusDataComponent(mostRecentItemUsage, true);
    }
}
