package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import team.lodestar.enchmod.common.network.payloads.SyncProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractProjectileData {
    protected List<ProjectileDataType> dataTypes = new ArrayList<>();

    public boolean isDirty;

    public AbstractProjectileData() {
    }

    public AbstractProjectileData(List<ProjectileDataType> dataTypes) {
        syncDataTypes(dataTypes);
        this.dataTypes = dataTypes;
    }

    protected void syncDataTypes(List<ProjectileDataType> inbound) {
        for (ProjectileDataType type : dataTypes) {
            for (ProjectileDataType inboundType : inbound) {
                if (type.getType().equals(inboundType.getType())) {
                    type.setValue(inboundType.getValue());
                }
            }
        }
    }

    protected ProjectileDataType addDataType(String name, float defaultValue) {
        var data = new ProjectileDataType(name, defaultValue);
        dataTypes.add(data);
        return data;
    }

    protected void markDirty() {
        isDirty = true;
    }
}