package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import team.lodestar.enchmod.core.handlers.GrudgeHandler;

import java.util.UUID;

public class GrudgeTargetData {
    public static final Codec<GrudgeTargetData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            UUIDUtil.CODEC.fieldOf("last_target").forGetter(c -> c.lastTarget),
            Codec.INT.fieldOf("stacks").forGetter(c -> c.stacks),
            Codec.BOOL.fieldOf("on_cooldown").forGetter(c -> c.onCooldown)
    ).apply(obj, GrudgeTargetData::new));

    public static final StreamCodec<ByteBuf, GrudgeTargetData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private UUID lastTarget;
    private int stacks;
    private boolean onCooldown;

    public GrudgeTargetData() {

    }

    public GrudgeTargetData(UUID lastTarget, int stacks, boolean onCooldown) {
        this.lastTarget = lastTarget;
        this.stacks = stacks;
        this.onCooldown = onCooldown;
    }

    public UUID getLastTarget() {
        return lastTarget;
    }

    public int getStacks() {
        return stacks;
    }

    public void applyGrudge(LivingEntity target, int maxStacks) {
        onCooldown = true;

        if (target.level() instanceof ServerLevel level) {
            if (!target.getUUID().equals(this.lastTarget)) {
                if (level.getEntity(lastTarget) instanceof LivingEntity lastTargetEntity) {
                    GrudgeHandler.addGrudgeEffect(lastTargetEntity, -stacks, maxStacks);
                }
                this.lastTarget = target.getUUID();
                stacks = 0;
            }
            GrudgeHandler.addGrudgeEffect(target, 1, maxStacks);
            stacks++;
            if (stacks > maxStacks) {
                stacks = maxStacks;
            }
        }
    }

    public void resetCooldown() {
        onCooldown = false;
    }
}
