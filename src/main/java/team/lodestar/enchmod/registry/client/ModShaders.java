package team.lodestar.enchmod.registry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.rendering.shader.ShaderHolder;

import static team.lodestar.lodestone.registry.client.LodestoneShaders.registerShader;

@EventBusSubscriber(value = Dist.CLIENT, modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModShaders {
    public static ShaderHolder CAMERA_OFFSET_TEXTURE = new ShaderHolder(EnchMod.path("camera_displacement_texture"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, "LumiTransparency");

    @SubscribeEvent
    public static void shaderRegistry(RegisterShadersEvent event) {
        registerShader(event, CAMERA_OFFSET_TEXTURE);
    }
}
