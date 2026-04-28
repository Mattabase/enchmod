package team.lodestar.enchmod.registry;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.CommonProjectileData;
import team.lodestar.enchmod.common.data.attachment.sync.HeadStomperDataSyncHandler;
import team.lodestar.enchmod.common.data.attachment.sync.SomersaultDataSyncHandler;

import java.util.function.Supplier;

public class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EnchMod.MODID);

    public static final Supplier<AttachmentType<CommonProjectileData>> COMMON_PROJECTILE_DATA = ATTACHMENT_TYPES.register(
            "common_projectile_data", () -> AttachmentType.builder(CommonProjectileData::new)
                    .serialize(CommonProjectileData.CODEC)
                    .sync(CommonProjectileData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<ArrowProjectileData>> ARROW_PROJECTILE_DATA = ATTACHMENT_TYPES.register(
            "arrow_projectile_data", () -> AttachmentType.builder(ArrowProjectileData::new)
                    .serialize(ArrowProjectileData.CODEC)
                    .sync(ArrowProjectileData.STREAM_CODEC).build());


    public static final Supplier<AttachmentType<EnchantedAspectData>> ASPECT_PROJECTILE_DATA = ATTACHMENT_TYPES.register(
            "aspect_projectile_data", () -> AttachmentType.builder(b -> new EnchantedAspectData())
                    .serialize(EnchantedAspectData.CODEC)
                    .sync(EnchantedAspectData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<BombArrowBombAttachmentData>> BOMB_ATTACHMENT_DATA = ATTACHMENT_TYPES.register(
            "bomb_attachment_data", () -> AttachmentType.builder(b -> new BombArrowBombAttachmentData())
                    .serialize(BombArrowBombAttachmentData.CODEC)
                    .sync(BombArrowBombAttachmentData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<BubbleItemData>> BUBBLE_ITEM_DATA = ATTACHMENT_TYPES.register(
            "bubble_item_data", () -> AttachmentType.builder(BubbleItemData::new)
                    .serialize(BubbleItemData.CODEC).build());

    public static final Supplier<AttachmentType<StunEffectData>> STUN_EFFECT_DATA = ATTACHMENT_TYPES.register(
            "stun_effect_data", () -> AttachmentType.builder(StunEffectData::new)
                    .serialize(StunEffectData.CODEC)
                    .sync(StunEffectData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<WhirlwindData>> WHIRLWIND_DATA = ATTACHMENT_TYPES.register(
            "whirlwind_data", () -> AttachmentType.builder(WhirlwindData::new)
                    .serialize(WhirlwindData.CODEC).build());

    public static final Supplier<AttachmentType<SuplexData>> SUPLEX_DATA = ATTACHMENT_TYPES.register(
            "suplex_data", () -> AttachmentType.builder(SuplexData::new)
                    .serialize(SuplexData.CODEC).build());

    public static final Supplier<AttachmentType<PullHopData>> PULL_HOP_DATA = ATTACHMENT_TYPES.register(
            "pull_hop_data", () -> AttachmentType.builder(PullHopData::new)
                    .serialize(PullHopData.CODEC).sync(PullHopData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<PirouetteData>> PIROUETTE_DATA = ATTACHMENT_TYPES.register(
            "pirouette_data", () -> AttachmentType.builder(PirouetteData::new)
                    .serialize(PirouetteData.CODEC).sync(PirouetteData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<OverdrawData>> OVERDRAW_DATA = ATTACHMENT_TYPES.register(
            "overdraw_data", () -> AttachmentType.builder(() -> new OverdrawData())
                    .serialize(OverdrawData.CODEC).build());

    public static final Supplier<AttachmentType<MarathonData>> MARATHON_DATA = ATTACHMENT_TYPES.register(
            "marathon_data", () -> AttachmentType.builder(MarathonData::new)
                    .serialize(MarathonData.CODEC).build());

    public static final Supplier<AttachmentType<ProtectionData>> PROTECTION_DATA = ATTACHMENT_TYPES.register(
            "protection_data", () -> AttachmentType.builder(ProtectionData::new)
                    .serialize(ProtectionData.CODEC).build());

    public static final Supplier<AttachmentType<MeditationData>> MEDITATION_DATA = ATTACHMENT_TYPES.register(
            "meditation_data", () -> AttachmentType.builder(() -> new MeditationData())
                    .serialize(MeditationData.CODEC).build());

    public static final Supplier<AttachmentType<SomersaultData>> SOMERSAULT_DATA = ATTACHMENT_TYPES.register(
            "somersault_data", () -> AttachmentType.builder(SomersaultData::new)
                    .serialize(SomersaultData.CODEC)
                    .sync(new SomersaultDataSyncHandler()).build());

    public static final Supplier<AttachmentType<HeadStomperData>> HEADSTOMPER_DATA = ATTACHMENT_TYPES.register(
            "headstomper_data", () -> AttachmentType.builder(() -> new HeadStomperData())
                    .serialize(HeadStomperData.CODEC)
                    .sync(new HeadStomperDataSyncHandler()).build());

    public static final Supplier<AttachmentType<VectorReadingData>> VECTOR_READING_DATA = ATTACHMENT_TYPES.register(
            "vector_reading_data", () -> AttachmentType.builder(VectorReadingData::new)
                    .serialize(VectorReadingData.CODEC)
                    .sync(VectorReadingData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<ProlongedSneakData>> PROLONGED_SNEAK_DATA = ATTACHMENT_TYPES.register(
            "prolonged_sneak_data", () -> AttachmentType.builder(() -> new ProlongedSneakData())
                    .serialize(ProlongedSneakData.CODEC).build());

    public static final Supplier<AttachmentType<PetrifyingGazeData>> PETRIFYING_GAZE_DATA = ATTACHMENT_TYPES.register(
            "petrifying_gaze_data", () -> AttachmentType.builder(() -> new PetrifyingGazeData())
                    .serialize(PetrifyingGazeData.CODEC)
                    .sync(PetrifyingGazeData.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<CooldownData>> COOLDOWN_DATA = ATTACHMENT_TYPES.register(
            "cooldown_data", () -> AttachmentType.builder(CooldownData::new)
                    .serialize(CooldownData.CODEC).sync(CooldownData.STREAM_CODEC).copyOnDeath().build());
}
