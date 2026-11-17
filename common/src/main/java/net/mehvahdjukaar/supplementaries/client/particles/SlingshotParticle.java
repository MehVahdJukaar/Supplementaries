package net.mehvahdjukaar.supplementaries.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlingshotParticle extends SingleQuadParticle {

    private SlingshotParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;

        this.quadSize *= 1F;
        //longer
        this.lifetime = (int) (8.0D / (this.random.nextFloat() * 0.3D + 0.7D));
        this.hasPhysics = false;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        float d = (this.age + partialTicks) / (float) this.lifetime;
        return Mth.lerp(d, this.quadSize, this.quadSize * 5.2f);
    }

    @Override
    public void tick() {
        super.tick();
        //crazy hyperbole instead of normal line. idk
        float d = this.age / (float) this.lifetime;
        //final float p = MthUtils.PHI;
        //this.alpha = p + 1 / (d - p);
        this.alpha = 1 - d;

        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        VoxelShape shape = this.level.getBlockState(pos)
                .getCollisionShape(level, pos);
        if (!shape.isEmpty() && shape.toAabbs().contains(this.getBoundingBox())) {
            this.remove();
        }
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Factory(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            //  return new SlingshotParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, sprite.first());
            return new SlingshotParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, sprite.get(random));
        }
    }

}