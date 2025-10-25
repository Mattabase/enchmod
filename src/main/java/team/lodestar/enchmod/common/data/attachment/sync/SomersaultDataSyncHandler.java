package team.lodestar.enchmod.common.data.attachment.sync;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;

public class SomersaultDataSyncHandler implements AttachmentSyncHandler<SomersaultData> {

    @Override
    public void write(@NotNull RegistryFriendlyByteBuf buf, @NotNull SomersaultData attachment, boolean b) {
        SomersaultData.STREAM_CODEC.encode(buf, attachment);
    }

    @Override
    public @Nullable SomersaultData read(@NotNull IAttachmentHolder holder, @NotNull RegistryFriendlyByteBuf buf, @Nullable SomersaultData previousValue) {
        SomersaultData data = SomersaultData.STREAM_CODEC.decode(buf);
        if (previousValue != null) {
            data.spinAngle = previousValue.spinAngle;
            data.oldSpinAngle = previousValue.oldSpinAngle;
        }
        return data;
    }
}