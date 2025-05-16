package team.lodestar.enchmod.registry;

import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.neoforged.api.distmarker.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.client.renderer.*;
import team.lodestar.enchmod.common.entity.*;

import java.util.function.*;

public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<InfinityArrow>> INFINITY_ARROW = register("infinity_arrow",
            EntityType.Builder.<InfinityArrow>of(InfinityArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<RupturingSoul>> RUPTURING_SOUL = register("rupturing_soul",
            EntityType.Builder.<RupturingSoul>of(RupturingSoul::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITY_TYPES.register(name, () -> builder.build(EnchMod.path(name).toString()));
    }

    @EventBusSubscriber(modid = EnchMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class ClientOnly {
        @SubscribeEvent
        public static void bindEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            EntityRenderers.register(ModEntityTypes.INFINITY_ARROW.get(), InfinityArrowRenderer::new);
            EntityRenderers.register(ModEntityTypes.RUPTURING_SOUL.get(), RupturingSoulRenderer::new);
        }
    }
}