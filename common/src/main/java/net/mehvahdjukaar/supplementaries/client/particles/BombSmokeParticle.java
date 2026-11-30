package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;


public class BombSmokeParticle extends SingleQuadParticle {
    private BombSmokeParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        this.scale(3.0F);
        this.setSize(0.35F, 0.35F);

        this.lifetime = this.random.nextInt(14) + 16;

        this.gravity = 3.0E-6F;
        this.xd = motionX;
        this.yd = motionY + 0.01 + (this.random.nextFloat() / 2000.0F);
        this.zd = motionZ;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ < this.lifetime && this.alpha > 0.0F) {
            this.xd += this.random.nextFloat() / 3500.0F * (this.random.nextBoolean() ? 1 : -1);
            this.zd += this.random.nextFloat() / 3500.0F * (this.random.nextBoolean() ? 1 : -1);
            this.yd -= this.gravity;
            Vec3 wind = WindHelper.getParticleWind(level, x, y, z, 0.008);

            this.xd += wind.x;
            this.zd += wind.z;
            this.move(this.xd, this.yd, this.zd);

            this.alpha = (1 - this.age / (float) this.lifetime);


        } else {
            this.remove();
        }
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            BombSmokeParticle particle = new BombSmokeParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet.get(random));
            particle.setAlpha(0.9F);
            return particle;
        }
    }

}