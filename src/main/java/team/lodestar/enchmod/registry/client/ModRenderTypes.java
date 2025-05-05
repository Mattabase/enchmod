package team.lodestar.enchmod.registry.client;

import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.StateShards;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeProvider;

public class ModRenderTypes extends LodestoneRenderTypes {
    public ModRenderTypes(String p_110161_, Runnable p_110162_, Runnable p_110163_) {
        super(p_110161_, p_110162_, p_110163_);
    }

    public static final RenderTypeProvider CAMERA_OFFSET_ADDITIVE_TEXTURE = new RenderTypeProvider((token) ->
            createGenericRenderType("camera_offset_additive_texture",
                    builder(token, StateShards.ADDITIVE_TRANSPARENCY, ModShaders.CAMERA_OFFSET_TEXTURE, CULL, LIGHTMAP, COLOR_WRITE)));

}
