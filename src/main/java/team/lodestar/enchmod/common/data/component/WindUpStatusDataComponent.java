package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.StoredEnchantmentBelt;

public record WindUpStatusDataComponent(long timeOfUsage, long timeOfActivation) {

    public static final Codec<WindUpStatusDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    Codec.LONG.fieldOf("timeOfUsage").forGetter(WindUpStatusDataComponent::timeOfUsage),
                    Codec.LONG.fieldOf("timeOfActivation").forGetter(WindUpStatusDataComponent::timeOfActivation)
            ).apply(obj, WindUpStatusDataComponent::new));
}
