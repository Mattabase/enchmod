package team.lodestar.enchmod.registry;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.*;

import java.util.function.Supplier;

public class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EnchMod.MOD_ID);

    public static final Supplier<AttachmentType<RicochetArrowData>> RICOCHET_ARROW_DATA = ATTACHMENT_TYPES.register(
            "ricochet_arrow_data", () -> AttachmentType.builder(RicochetArrowData::new).serialize(RicochetArrowData.CODEC).build());

    public static final Supplier<AttachmentType<BubbleItemData>> BUBBLE_ITEM_DATA = ATTACHMENT_TYPES.register(
            "bubble_item_data", () -> AttachmentType.builder(BubbleItemData::new).serialize(BubbleItemData.CODEC).build());
}
