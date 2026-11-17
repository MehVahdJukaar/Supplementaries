package net.mehvahdjukaar.supplementaries.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class BottlingXpParticle extends SingleQuadParticle {
    private final double xStart;
    private final double yStart;
    private final double zStart;

    protected BottlingXpParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xStart = this.x;
        this.yStart = this.y;
        this.zStart = this.z;
        this.quadSize = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
        if (this.random.nextInt(3) != 0) {
            this.setColor(0.65F + this.random.nextFloat() * 0.25F, 0.85F + this.random.nextFloat() * 0.15F, this.random.nextFloat() * 0.2F);
        } else {
            this.setColor(0.3F + this.random.nextFloat() * 0.2F, 0.8F + this.random.nextFloat() * 0.2F, 0.1f + this.random.nextFloat() * 0.25F);
        }

        this.lifetime = (int) (Math.random() * 8.0D) + 5;
    }

    @Override
    public Layer getLayer() {
        return Layer.OPAQUE;
    }

    @Override
    public void move(double x, double y, double z) {
        this.setBoundingBox(this.getBoundingBox().move(x, y, z));
        this.setLocationFromBoundingbox();
    }

    @Override
    public float getQuadSize(float scaleFactor) {
        float f = (this.age + scaleFactor) / this.lifetime;
        f = 1.0F - f;
        f = f * f;
        f = 1.0F - f;
        return this.quadSize * f;
    }

    /*
    public int getLightColor(float p_189214_1_) {
        int i = super.getLightColor(p_189214_1_);
        float f = (float)this.age / (float)this.lifetime;
        f = f * f;
        f = f * f;
        int j = i & 255;
        int k = i >> 16 & 255;
        k = k + (int)(f * 15.0F * 16.0F);
        if (k > 240) {
            k = 240;
        }

        return j | k << 16;
    }*/

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            float f = (float) this.age / (float) this.lifetime;
            float f1 = -f + (f * f * 2.0F);
            float f2 = 1.0F - f1;
            this.x = this.xStart + this.xd * f2;
            this.y = this.yStart + this.yd * f2 + (1.0F - f);
            this.z = this.zStart + this.zd * f2;
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Factory(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            BottlingXpParticle particle = new BottlingXpParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, sprite.get(random));
            return particle;
        }
    }
}
