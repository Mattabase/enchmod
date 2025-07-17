package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;

public record WindUpStatusDataComponent(long mostRecentItemUsage, long mostRecentWindUpUsage, boolean isCharged) {

    public static final Codec<WindUpStatusDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    Codec.LONG.fieldOf("mostRecentItemUsage").forGetter(WindUpStatusDataComponent::mostRecentItemUsage),
                    Codec.LONG.fieldOf("mostRecentWindUpUsage").forGetter(WindUpStatusDataComponent::mostRecentWindUpUsage),
                    Codec.BOOL.fieldOf("isCharged").forGetter(WindUpStatusDataComponent::isCharged)
            ).apply(obj, WindUpStatusDataComponent::new));

    public static WindUpStatusDataComponent defaultState(ServerLevel level) {
        return new WindUpStatusDataComponent(level.getGameTime(), 0, false);
    }

    public static WindUpStatusDataComponent activatedState(ServerLevel level) {
        return new WindUpStatusDataComponent(level.getGameTime(), level.getGameTime(), false);
    }

    public WindUpStatusDataComponent setCharged() {
        return new WindUpStatusDataComponent(mostRecentItemUsage, mostRecentWindUpUsage, true);
    }

    public WindUpStatusDataComponent consumeCharge() {
        return new WindUpStatusDataComponent(mostRecentItemUsage, mostRecentWindUpUsage, false);
    }
}
