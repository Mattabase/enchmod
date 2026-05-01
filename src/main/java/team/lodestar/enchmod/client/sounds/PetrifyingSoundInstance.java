package team.lodestar.enchmod.client.sounds;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.ModMobEffectTypes;

@OnlyIn(Dist.CLIENT)
public class PetrifyingSoundInstance extends AbstractTickableSoundInstance {

    protected final LivingEntity target;
    private boolean isFadingOut = false;

    public PetrifyingSoundInstance(LivingEntity target, SoundEvent soundEvent, SoundSource source) {
        super(soundEvent, source, SoundInstance.createUnseededRandom());
        this.target = target;
        this.x = target.getX();
        this.y = target.getY();
        this.z = target.getZ();
        this.looping = true;
        this.delay = 0;
        this.pitch = 1.0f;
        this.volume = 0.0f;
    }

    @Override
    public void tick() {
        boolean has_effect = target.hasEffect(ModMobEffectTypes.PETRIFYING_GAZE);

        if ((!isFadingOut) && (!has_effect)) {
            isFadingOut = true;
        }

        if ((target.isRemoved()) || ((isFadingOut) && (volume <= 0.0f))) {
            stop();
        }

        x = target.getX();
        y = target.getY();
        z = target.getZ();

        volume = Math.clamp(!isFadingOut ? volume + 0.1f : volume - 0.05f, 0.0f, 1.0f);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}