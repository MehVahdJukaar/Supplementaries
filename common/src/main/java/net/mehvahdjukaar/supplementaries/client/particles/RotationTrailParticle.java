package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class RotationTrailParticle extends SimpleAnimatedParticle {

    public static final float SPEED = 11;//0.18f;//0.18/2;
    public static final int LIFE = 8;
    private static final float AL = 0.6f;
    private final Vec3 axis;
    private final Vec3 origin;
    private final double radius;
    private float angularVelocity;
    private float currentAngle;
    private float fadeR;
    private float fadeG;
    private float fadeB;

    private RotationTrailParticle(ClientLevel clientWorld, double x, double y, double z, Vec3 center, Vec3 rotationAxis,
                                  int ccw, double radius, double angle, SpriteSet sprite) {
        super(clientWorld, x, y, z, sprite, -5.0E-4F);
        this.origin = center;
        this.axis = rotationAxis;
        this.angularVelocity = ccw * SPEED * Mth.DEG_TO_RAD;
        this.radius = radius;
        this.currentAngle = (float) angle;
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;
        this.setSize(0.01F, 0.01F);
        this.quadSize *= 0.625F;
        this.lifetime = LIFE;
        this.setColor(ClientConfigs.Particles.TURN_INITIAL_COLOR.get());
        this.setFadeColor(ClientConfigs.Particles.TURN_FADE_COLOR.get());
        this.setSpriteFromAge(sprite);
        this.alpha = AL;
        this.hasPhysics = false;
    }

    public static float increment(float age, int step) {
        return SPEED * step * (1 - (step + 2 * (age - 1)) / (2 * LIFE));
    }

    @Override
    public void tick() {
        super.tick();
        this.setAlpha(AL - (this.age / (float) this.lifetime) * AL * 0.7f);
    }

    @Override
    public void setFadeColor(int pRgb) {
        this.fadeR = ((pRgb & 16711680) >> 16) / 255.0F;
        this.fadeG = ((pRgb & '\uff00') >> 8) / 255.0F;
        this.fadeB = (pRgb & 255) / 255.0F;
        super.setFadeColor(pRgb);
    }

    @Override
    public void move(double x, double y, double z) {
        //float speed = (float) angularVelocity;
        //float time = this.age + this.off;
        //float angle = time * speed - speed / 2.0F * (float) this.age *
        //        ((float) this.age / (float) this.lifetime);

        //double fade
        this.rCol += (this.fadeR - this.rCol) * 0.1F;
        this.gCol += (this.fadeG - this.gCol) * 0.1F;
        this.bCol += (this.fadeB - this.bCol) * 0.1F;

        //this.alpha *= 0.9F;

        this.currentAngle += this.angularVelocity;
        Vec3 rot = new Vec3(this.radius, 0, 0).yRot(currentAngle);

        Vec3 newPos = MthUtils.changeBasisN(this.axis, rot).add(this.origin);

        this.angularVelocity *= 0.75F;

        super.move(newPos.x - this.x, newPos.y - this.y, newPos.z - this.z);
    }

    @Override
    public int getLightCoords(float pPartialTick) {
        BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
        return (this.level.hasChunkAt(blockpos)) ? LevelRenderer.getLightCoords(this.level, blockpos) : 0;
    }


    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel world,
                                       double centerX, double centerY, double centerZ,
                                       double direction, double radius, double initialAngle, RandomSource random) {
            Vec3 center = new Vec3(centerX, centerY, centerZ);

            int ccw = 1;
            if (direction < 0) {
                ccw = -1;
                direction = -direction;
            }


            Direction dir = Direction.from3DDataValue((int) direction);


            float radAngle = (float) (initialAngle * Mth.DEG_TO_RAD);

            Vec3 axis = MthUtils.V3itoV3(dir.getUnitVec3i());

            Vec3 rot = new Vec3(radius, 0, 0).yRot(radAngle);
            Vec3 newPos = MthUtils.changeBasisN(axis, rot).add(center);


            return new RotationTrailParticle(world, newPos.x, newPos.y, newPos.z, center, axis, ccw,
                    radius, radAngle, this.sprites);
        }

    }
}
