package team.lodestar.enchmod.common.data.attachment.sync;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.common.data.attachment.HeadStomperData;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;

public class HeadStomperDataSyncHandler implements AttachmentSyncHandler<HeadStomperData> {

    @Override
    public void write(@NotNull RegistryFriendlyByteBuf buf, @NotNull HeadStomperData attachment, boolean b) {
        HeadStomperData.STREAM_CODEC.encode(buf, attachment);
    }

    @Override
    public @Nullable HeadStomperData read(@NotNull IAttachmentHolder holder, @NotNull RegistryFriendlyByteBuf buf, @Nullable HeadStomperData previousValue) {
        HeadStomperData data = HeadStomperData.STREAM_CODEC.decode(buf);
        if (previousValue != null) {
            data.squish = previousValue.squish;
            data.oldSquish = previousValue.oldSquish;
        }
        return data;
    }
}