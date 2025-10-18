package team.lodestar.enchmod.common.network.payloads.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.AspectProjectileData;
import team.lodestar.enchmod.common.data.attachment.ProjectileDataType;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.List;

//TODO: Switch over to the Neoforge synced data attachment thing
public class SyncAspectData extends OneSidedPayloadData {
    private final int entityId;

    private final AspectProjectileData data;

    public SyncAspectData(int entityId, AspectProjectileData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncAspectData(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = AspectProjectileData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA, data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        AspectProjectileData.STREAM_CODEC.encode(buf, data);
    }

}