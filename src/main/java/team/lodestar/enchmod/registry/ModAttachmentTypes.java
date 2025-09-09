package team.lodestar.enchmod.registry;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.data.attachment.projectile.*;

import java.util.function.Supplier;

public class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EnchMod.MOD_ID);

    public static final Supplier<AttachmentType<ArrowRicochetData>> PROJECTILE_RICOCHET_DATA = ATTACHMENT_TYPES.register(
            "projectile_ricochet_data", () -> AttachmentType.builder(ArrowRicochetData::new).serialize(ArrowRicochetData.CODEC).build());

    public static final Supplier<AttachmentType<ArrowGravityData>> ARROW_GRAVITY_DATA = ATTACHMENT_TYPES.register(
            "arrow_gravity_data", () -> AttachmentType.builder(() -> new ArrowGravityData()).serialize(ArrowGravityData.CODEC).build());

    public static final Supplier<AttachmentType<ArrowShapeData>> ARROW_SHAPE_DATA = ATTACHMENT_TYPES.register(
            "arrow_shape_data", () -> AttachmentType.builder(ArrowShapeData::new).serialize(ArrowShapeData.CODEC).build());

    public static final Supplier<AttachmentType<BubbleItemData>> BUBBLE_ITEM_DATA = ATTACHMENT_TYPES.register(
            "bubble_item_data", () -> AttachmentType.builder(BubbleItemData::new).serialize(BubbleItemData.CODEC).build());

    public static final Supplier<AttachmentType<StunEffectData>> STUN_EFFECT_DATA = ATTACHMENT_TYPES.register(
            "stun_effect_data", () -> AttachmentType.builder(StunEffectData::new).serialize(StunEffectData.CODEC).build());

    public static final Supplier<AttachmentType<SpinAttackData>> SPIN_ATTACK_DATA = ATTACHMENT_TYPES.register(
            "spin_attack_data", () -> AttachmentType.builder(() -> new SpinAttackData()).serialize(SpinAttackData.CODEC).build());
}
