package team.lodestar.enchmod.registry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.rendering.shader.LodestoneShaderRegistry;
import team.lodestar.lodestone.systems.rendering.shader.ShaderHolder;

@EventBusSubscriber(value = Dist.CLIENT, modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModShaders {
    public static final LodestoneShaderRegistry SHADERS = new LodestoneShaderRegistry(EnchMod.MOD_ID);

    public static ShaderHolder CAMERA_OFFSET_TEXTURE = SHADERS.register("camera_displacement_texture", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
    public static ShaderHolder ORTHO_BOOK = SHADERS.register("book/book", DefaultVertexFormat.POSITION_TEX);

    @SubscribeEvent
    public static void shaderRegistry(RegisterShadersEvent event) {
        SHADERS.init(event);
    }
}
