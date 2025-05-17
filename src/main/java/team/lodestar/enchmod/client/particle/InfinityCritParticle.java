package team.lodestar.enchmod.client.particle;

import net.minecraft.client.multiplayer.*;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.*;
import net.neoforged.api.distmarker.*;

@OnlyIn(Dist.CLIENT)
public class InfinityCritParticle extends CritParticle {
    protected InfinityCritParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        float f = (float)(Math.random() * 0.2F + 0.8F);
        this.rCol = f;
        this.gCol = f;
        this.bCol = f;
    }


    @Override
    public void tick() {
        float gColCache = gCol;
        float bColCache = bCol;
        super.tick();
        rCol = rCol * 0.94f;
        gCol = gColCache * 0.96f;
        bCol = bColCache;
    }


    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed
        ) {
            InfinityCritParticle particle = new InfinityCritParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprite);
            return particle;
        }
    }
}
