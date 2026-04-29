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
    private boolean is_fading_out = false;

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

    public void tick() {
        boolean has_effect = this.target.hasEffect(ModMobEffectTypes.PETRIFYING_GAZE);

        if ((!this.is_fading_out) && (!has_effect)) {
            is_fading_out = true;
        }

        if (
            (this.target.isRemoved()) ||
            ((is_fading_out) && (this.volume <= 0.0f))
        )
        {
            this.stop();
        }

        this.x = target.getX();
        this.y = target.getY();
        this.z = target.getZ();

        this.volume = Math.clamp(!is_fading_out ? this.volume + 0.1f : this.volume - 0.05f, 0.0f, 1.0f);
    }

    public boolean canStartSilent() {
        return true;
    }
}
