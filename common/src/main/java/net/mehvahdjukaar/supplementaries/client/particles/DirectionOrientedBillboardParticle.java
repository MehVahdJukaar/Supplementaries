package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DirectionOrientedBillboardParticle extends SingleQuadParticle {

    protected DirectionOrientedBillboardParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    protected DirectionOrientedBillboardParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, TextureAtlasSprite sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        Quaternionf quaternionf = new Quaternionf();
        Vec3 dir = new Vec3(this.xd, this.yd, this.zd).normalize();

        Vec3 cameraLook = new Vec3(renderInfo.forwardVector());
        Vec3 cross = dir.cross(cameraLook);

        double pitch = MthUtils.getPitch(dir);
        double yaw = MthUtils.getYaw(dir);

        Vector3f dirUp = new Vector3f(0, 1, 0).rotate(quaternionf);
        float roll = dirUp.angleSigned(cross.toVector3f(), dir.toVector3f());

        quaternionf.rotateY((float) (-Mth.DEG_TO_RAD * yaw));

        quaternionf.rotateX((float) (Mth.DEG_TO_RAD * (pitch - 90)));
        //vanilla quad faces the other way
        quaternionf.rotateY(-roll - Mth.HALF_PI);

        this.extractRotatedQuad(state, renderInfo, quaternionf, partialTicks);
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

}
