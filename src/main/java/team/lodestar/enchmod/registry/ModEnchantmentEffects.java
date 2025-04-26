package team.lodestar.enchmod.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.effects.networked.ForwardStrikeAttackParticleEffect;
import team.lodestar.enchmod.enchantment.effects.LaunchForward;

public class ModEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> LAUNCH_FORWARD = register("launch_forward", LaunchForward.CODEC);

    public static DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> register(String name, MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        return ENCHANTMENT_ENTITY_EFFECTS.register(name, () -> entityEffect);
    }
}
