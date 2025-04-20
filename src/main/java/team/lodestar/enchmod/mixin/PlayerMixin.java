package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Player.class)
public class PlayerMixin {

    @ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private AABB enchMod$modifySweepingRadius(AABB aabb) {
        Player player = (Player)((Object)this);
        float scaleBonus = (float)player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO);
        return aabb.inflate(scaleBonus, scaleBonus*0.3f, scaleBonus);
    }
}
