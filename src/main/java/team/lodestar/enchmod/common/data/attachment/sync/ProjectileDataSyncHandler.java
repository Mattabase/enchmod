package team.lodestar.enchmod.common.data.attachment.sync;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.common.data.attachment.AbstractProjectileData;
import team.lodestar.enchmod.common.data.attachment.ProjectileDataType;

import java.util.List;

public class ProjectileDataSyncHandler<T extends AbstractProjectileData> implements AttachmentSyncHandler<T> {

    private final StreamCodec<ByteBuf, T> codec;

    public ProjectileDataSyncHandler(StreamCodec<ByteBuf, T> codec) {
        this.codec = codec;
    }

    @Override
    public void write(@NotNull RegistryFriendlyByteBuf buf, @NotNull T attachment, boolean b) {
        //Send only dirty data
        var cache = attachment.getData();
        var dirtyData = attachment.getDirtyData();
        attachment.setData(dirtyData);
        codec.encode(buf, attachment);
        attachment.setData(cache);
    }

    @Override
    public @Nullable T read(@NotNull IAttachmentHolder holder, @NotNull RegistryFriendlyByteBuf buf, @Nullable AbstractProjectileData previousValue) {
        //Treat incoming data as if only a change to what is already present
        T inboundValue = codec.decode(buf);
        if (previousValue != null) {
            var inboundData = List.copyOf(inboundValue.getData());
            inboundValue.setData(previousValue.getData());
            inboundValue.syncData(inboundData);
        }
        return inboundValue;
    }
}