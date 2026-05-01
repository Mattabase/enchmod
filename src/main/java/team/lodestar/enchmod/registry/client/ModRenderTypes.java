package team.lodestar.enchmod.registry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.RenderType;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.renderer.BookRenderer;
import team.lodestar.lodestone.helpers.StateShardHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.StateShards;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeProvider;

import static com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;

public class ModRenderTypes extends LodestoneRenderTypes {
    public ModRenderTypes(String p_110161_, Runnable p_110162_, Runnable p_110163_) {
        super(p_110161_, p_110162_, p_110163_);
    }

    public static final RenderTypeProvider CAMERA_OFFSET_ADDITIVE_TEXTURE = new RenderTypeProvider((token) ->
            createGenericRenderType(token, "camera_offset_additive_texture", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                    QUADS, builder(token, StateShards.ADDITIVE_TRANSPARENCY, ModShaders.CAMERA_OFFSET_TEXTURE, CULL, LIGHTMAP, COLOR_WRITE)
            )
    );

    public static final RenderType ORTHO_BOOK = RenderType.create("orthographic_book",
            DefaultVertexFormat.POSITION_TEX, QUADS, 256,
            RenderType.CompositeState.builder()
                    .setTextureState(new TextureStateShard(EnchMod.path("textures/gui/sprites/book.png"), false, false))
                    .setShaderState(ModShaders.ORTHO_BOOK.getShard())
                    .setCullState(RenderType.CULL)
                    .setOutputState(StateShardHelper.createOutputState("book", () -> BookRenderer.getTarget().bindWrite(false)))
                    .createCompositeState(false));

    public static final RenderTypeProvider DECAL = new RenderTypeProvider((token) ->
            createGenericRenderType(token, "decal", DefaultVertexFormat.POSITION_TEX_COLOR,
                    QUADS, builder(token, ModShaders.DECAL, CULL, StateShards.NORMAL_TRANSPARENCY, StateShardHelper.createOutputState("book", () -> BookRenderer.getTarget().bindWrite(false)))
            )
    );
}
