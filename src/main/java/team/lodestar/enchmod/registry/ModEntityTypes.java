package team.lodestar.enchmod.registry;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.renderer.InfinityArrowRenderer;
import team.lodestar.enchmod.client.renderer.RippedSoulRenderer;
import team.lodestar.enchmod.client.renderer.SoftAndWetBubbleRenderer;
import team.lodestar.enchmod.common.entity.AcidDroplet;
import team.lodestar.enchmod.common.entity.InfinityArrow;
import team.lodestar.enchmod.common.entity.RippedSoul;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;

public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<InfinityArrow>> INFINITY_ARROW = register("infinity_arrow",
            EntityType.Builder.<InfinityArrow>of(InfinityArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<RippedSoul>> RIPPED_SOUL = register("ripped_soul",
            EntityType.Builder.<RippedSoul>of(RippedSoul::new, MobCategory.MISC).sized(0.2F, 0.2F).eyeHeight(0.1F).fireImmune());

    public static final DeferredHolder<EntityType<?>, EntityType<SoftAndWetBubble>> SOFT_AND_WET_BUBBLE = register("soft_and_wet_bubble",
            EntityType.Builder.<SoftAndWetBubble>of(SoftAndWetBubble::new, MobCategory.MISC).sized(0.2F, 0.2F).eyeHeight(0.1F).fireImmune());

    public static final DeferredHolder<EntityType<?>, EntityType<AcidDroplet>> ACID_DROPLET = register("acid_droplet",
            EntityType.Builder.<AcidDroplet>of(AcidDroplet::new, MobCategory.MISC).sized(0.2F, 0.2F).eyeHeight(0.1F).clientTrackingRange(4));

    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITY_TYPES.register(name, () -> builder.build(EnchMod.path(name).toString()));
    }

    @EventBusSubscriber(modid = EnchMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class ClientOnly {
        @SubscribeEvent
        public static void bindEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            EntityRenderers.register(ModEntityTypes.SOFT_AND_WET_BUBBLE.get(), SoftAndWetBubbleRenderer::new);
            EntityRenderers.register(ModEntityTypes.INFINITY_ARROW.get(), InfinityArrowRenderer::new);
            EntityRenderers.register(ModEntityTypes.RIPPED_SOUL.get(), RippedSoulRenderer::new);
            EntityRenderers.register(ModEntityTypes.ACID_DROPLET.get(), NoopRenderer::new);
        }
    }
}