package team.lodestar.enchmod.mixin_extras;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;

public record BedrockImpalingPredicate(boolean isWet) {
    public static final Codec<BedrockImpalingPredicate> CODEC = RecordCodecBuilder.create((obj) -> obj.group(
                    Codec.BOOL.optionalFieldOf("is_wet", false).forGetter(BedrockImpalingPredicate::isWet))
            .apply(obj, BedrockImpalingPredicate::new));

    public boolean matches(Entity entity) {
        return entity.isInWaterOrRain() == isWet;
    }
}