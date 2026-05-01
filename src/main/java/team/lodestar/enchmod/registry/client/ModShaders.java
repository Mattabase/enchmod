package team.lodestar.enchmod.registry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.rendering.shader.*;
import team.lodestar.lodestone.systems.rendering.shader.ShaderRegister;

@EventBusSubscriber(value = Dist.CLIENT, modid = EnchMod.MODID)
public class ModShaders {
    public static final ShaderRegister SHADERS = new ShaderRegister(EnchMod.MODID);

    public static ShaderHolder CAMERA_OFFSET_TEXTURE = SHADERS.register("camera_displacement_texture", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
    public static ShaderHolder ORTHO_BOOK = SHADERS.register("book/book", DefaultVertexFormat.POSITION_TEX);
    public static ShaderHolder DECAL = SHADERS.register("book/decal/decal", DefaultVertexFormat.POSITION_TEX_COLOR);

    @SubscribeEvent
    public static void shaderRegistry(RegisterShadersEvent event) {
        SHADERS.init(event);
    }
}
