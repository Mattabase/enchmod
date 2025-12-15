package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class ProtectionData {

    public static final Codec<ProtectionData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.LONG.fieldOf("projectileProtectionTimestamp").forGetter(c -> c.projectileProtectionTimestamp),
            Codec.LONG.fieldOf("fireProtectionTimestamp").forGetter(c -> c.fireProtectionTimestamp),
            Codec.LONG.fieldOf("blastProtectionTimestamp").forGetter(c -> c.blastProtectionTimestamp)
    ).apply(obj, ProtectionData::new));

    public static final StreamCodec<ByteBuf, ProtectionData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private long projectileProtectionTimestamp;
    private long fireProtectionTimestamp;
    private long blastProtectionTimestamp;

    public ProtectionData() {
    }

    public ProtectionData(long projectileProtectionTimestamp, long fireProtectionTimestamp, long blastProtectionTimestamp) {
        this.projectileProtectionTimestamp = projectileProtectionTimestamp;
        this.fireProtectionTimestamp = fireProtectionTimestamp;
        this.blastProtectionTimestamp = blastProtectionTimestamp;
    }

    public boolean tryTriggerProjectileProtection(Level level, int cooldown) {
        var timestamp = level.getGameTime();
        if (timestamp - projectileProtectionTimestamp >= cooldown) {
            projectileProtectionTimestamp = timestamp;
            return true;
        }
        return false;
    }

    public boolean tryTriggerFireProtection(Level level, int cooldown) {
        var timestamp = level.getGameTime();
        if (timestamp - fireProtectionTimestamp >= cooldown) {
            fireProtectionTimestamp = timestamp;
            return true;
        }
        return false;
    }

    public boolean tryTriggerBlastProtection(Level level, int cooldown) {
        var timestamp = level.getGameTime();
        if (timestamp - blastProtectionTimestamp >= cooldown) {
            blastProtectionTimestamp = timestamp;
            return true;
        }
        return false;
    }
}