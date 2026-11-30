package net.mehvahdjukaar.supplementaries.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.List;

public class ConfettiParticle extends SingleQuadParticle {

    // yes we sample 36 perlin noises per tick per particle
    protected static final PerlinSimplexNoise X_NOISE = noise(58637214);
    protected static final PerlinSimplexNoise Z_NOISE = noise(823917);
    protected static final PerlinSimplexNoise YAW_NOISE = noise(28943157);
    protected static final PerlinSimplexNoise ROLL_NOISE = noise(80085);
    protected static final PerlinSimplexNoise PITCH_NOISE = noise(49715286);
    private final int particleRandom;
    private float pitch = 0;
    private float oPitch = 0;
    private float yaw = 0;
    private float oYaw = 0;
    private float dPitch = 0;
    private float dYaw = 0;
    private float dRoll = 0;

    private ConfettiParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);

        this.particleRandom = random.nextInt();
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;

        this.setSize(0.001F, 0.001F);
        this.gravity = 0.2F;
        this.friction = 0.94f;
        //longer
        this.lifetime = random.nextInt(400, 700);

        this.quadSize *= 1.25f;
        /*
        int col =  ColorHelper.getRandomBrightColor(this.random);

        this.rCol = ARGB.red(col) / 255f;
        this.gCol = ARGB.green(col) / 255f;
        this.bCol = ARGB.blue(col) / 255f;

         */
    }

    private static PerlinSimplexNoise noise(int seed) {
        return new PerlinSimplexNoise(new LegacyRandomSource(seed),
                List.of(-4 - 3, -2, -1, 0, 1, 2));
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        Vec3 vec3 = renderInfo.position();
        float f = (float) (Mth.lerp(partialTicks, this.xo, this.x) - vec3.x());
        float g = (float) (Mth.lerp(partialTicks, this.yo, this.y) - vec3.y());
        float h = (float) (Mth.lerp(partialTicks, this.zo, this.z) - vec3.z());
        Quaternionf quaternionf = new Quaternionf();
        quaternionf.rotateZ(Mth.lerp(partialTicks, this.oRoll, this.roll));
        quaternionf.rotateY(Mth.lerp(partialTicks, this.oYaw, this.yaw));
        quaternionf.rotateX(Mth.lerp(partialTicks, this.oPitch, this.pitch));

        float i = this.getQuadSize(partialTicks);

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int color = ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol);
        int light = this.getLightCoords(partialTicks);

        // one quad per side, particles get culled
        state.add(this.getLayer(), f, g, h, quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w,
                i, u1, u0, v0, v1, color, light);

        quaternionf.rotateY(Mth.PI);
        state.add(this.getLayer(), f, g, h, quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w,
                i, u0, u1, v0, v1, color, light);
    }

    @Override
    public void tick() {
        boolean still = this.x == this.xo && this.z == this.zo && this.y == this.yo && this.age != 0;

        boolean hasLanded = (onGround || still);

        float posChange = 0.01f;
        this.xd += posChange * X_NOISE.getValue(particleRandom, this.age, false);
        this.zd += posChange * Z_NOISE.getValue(particleRandom, this.age, false);
        this.oYaw = this.yaw;
        this.oPitch = this.pitch;
        this.oRoll = this.roll;

        if (!hasLanded) {

            float rotChange = 0.1f;
            this.dYaw += (float) (rotChange * YAW_NOISE.getValue(particleRandom, this.age, false));
            this.dRoll += (float) (rotChange * ROLL_NOISE.getValue(particleRandom, this.age, false));
            this.dPitch += (float) (rotChange * PITCH_NOISE.getValue(particleRandom, this.age, false));

            this.yaw += this.dYaw;
            this.pitch += this.dPitch;
            this.roll += this.dRoll;

            Vec3 wind = WindHelper.getParticleWind(level, x, y, z, 0.008);
            this.xd += wind.x;
            this.yd += wind.y;
            this.zd += wind.z;
        } else {
            this.age = Math.max(this.age, this.lifetime - 20);
        }

        float moment = 0.98f;
        this.dYaw *= moment;
        this.dRoll *= moment;
        this.dPitch *= moment;

        super.tick();
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Factory(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ConfettiParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, sprite.get(random));
        }
    }

    public static class DyeFactory implements ParticleProvider<ColorParticleOption> {
        private final SpriteSet sprite;

        public DyeFactory(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        @Override
        public Particle createParticle(ColorParticleOption opt, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            var p = new ConfettiParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, sprite.get(random));
            p.setColor(opt.getRed(), opt.getGreen(), opt.getBlue());
            return p;
        }
    }

}