package net.mehvahdjukaar.supplementaries.client.particles;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class WindSwirlParticle extends Particle {

    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType("SUPPLEMENTARIES_WIND_SWIRL");

    private static final float WIDTH = 4 / 16f;
    private static final float BOX_HEIGHT = 3 / 16f;
    private static final float STREAK_THICKNESS = 1 / 16f;
    private static final float STREAK_LENGTH = 0.5f;
    private static final float LAPS = 1.35f;

    private final TextureAtlasSprite sprite;
    private final Vector3f axisDir;
    private final Vector3f[] sideNormals;
    private final float startOffset;

    private WindSwirlParticle(ClientLevel level, double x, double y, double z, Direction.Axis rodAxis, TextureAtlasSprite sprite) {
        super(level, x, y, z);
        this.sprite = sprite;

        Vector3f right;
        Vector3f forward;
        switch (rodAxis) {
            case X -> {
                this.axisDir = new Vector3f(1, 0, 0);
                right = new Vector3f(0, 1, 0);
                forward = new Vector3f(0, 0, 1);
            }
            case Z -> {
                this.axisDir = new Vector3f(0, 0, 1);
                right = new Vector3f(1, 0, 0);
                forward = new Vector3f(0, 1, 0);
            }
            default -> {
                this.axisDir = new Vector3f(0, 1, 0);
                right = new Vector3f(1, 0, 0);
                forward = new Vector3f(0, 0, 1);
            }
        }
        if (this.random.nextBoolean()) {
            Vector3f swap = right;
            right = forward;
            forward = swap;
        }
        this.sideNormals = new Vector3f[]{forward.mul(-1, new Vector3f()), right, forward, right.mul(-1, new Vector3f())};

        this.startOffset = this.random.nextFloat();
        this.lifetime = 18 + this.random.nextInt(13);
        this.gravity = 0;
        this.friction = 1;
        this.hasPhysics = false;
        this.setSize(0.01f, 0.01f);

        float drift = 0.002f + this.random.nextFloat() * 0.004f;
        this.xd = this.axisDir.x() * drift;
        this.yd = this.axisDir.y() * drift;
        this.zd = this.axisDir.z() * drift;
    }

    @Override
    public ParticleRenderType getGroup() {
        return RENDER_TYPE;
    }

    private static float fadeEnvelope(float progress) {
        float in = Mth.clamp(progress / 0.25f, 0, 1);
        float out = Mth.clamp((1 - progress) / 0.4f, 0, 1);
        return in * out;
    }

    private void extract(List<Vertex> vertices, Camera camera, float partialTicks) {
        float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0, 1);
        float a = fadeEnvelope(progress);
        if (a <= 0.005f) return;

        Vec3 camPos = camera.position();
        Vector3f center = new Vector3f(
                (float) (Mth.lerp(partialTicks, this.xo, this.x) - camPos.x),
                (float) (Mth.lerp(partialTicks, this.yo, this.y) - camPos.y),
                (float) (Mth.lerp(partialTicks, this.zo, this.z) - camPos.z));

        //head and tail as a position along the perimeter, 1 unit is a full lap
        float head = this.startOffset + progress * LAPS;
        float tail = head - STREAK_LENGTH;
        float wrap = Mth.floor(tail);
        tail -= wrap;
        head -= wrap;

        float climb = (progress - 0.5f) * (BOX_HEIGHT - STREAK_THICKNESS);

        int light = this.getLightCoords(partialTicks);
        int color = ARGB.white(a);

        //the streak never spans more than a lap so it can only hit a side twice
        for (int side = 0; side < 4; side++) {
            for (int lap = 0; lap < 2; lap++) {
                float sideStart = side * 0.25f + lap;
                float from = Math.max(tail, sideStart);
                float to = Math.min(head, sideStart + 0.25f);
                if (to <= from) continue;
                addSegment(vertices, center, side,
                        (from - sideStart) * 4, (to - sideStart) * 4,
                        (from - tail) / STREAK_LENGTH, (to - tail) / STREAK_LENGTH,
                        climb, color, light);
            }
        }
    }

    private void addSegment(List<Vertex> vertices, Vector3f center, int side,
                            float from, float to, float u0, float u1, float climb, int color, int light) {
        Vector3f normal = this.sideNormals[side];
        Vector3f tangent = this.sideNormals[(side + 1) & 3];

        float su0 = this.sprite.getU(u0);
        float su1 = this.sprite.getU(u1);
        float sv0 = this.sprite.getV(0);
        float sv1 = this.sprite.getV(1);
        float top = climb + STREAK_THICKNESS / 2;
        float bottom = climb - STREAK_THICKNESS / 2;

        Vector3f p0 = this.ringPos(center, normal, tangent, from, top);
        Vector3f p1 = this.ringPos(center, normal, tangent, to, top);
        Vector3f p2 = this.ringPos(center, normal, tangent, to, bottom);
        Vector3f p3 = this.ringPos(center, normal, tangent, from, bottom);

        //both windings so the far sides of the ring show up too
        vertices.add(new Vertex(p0, su0, sv0, color, light));
        vertices.add(new Vertex(p1, su1, sv0, color, light));
        vertices.add(new Vertex(p2, su1, sv1, color, light));
        vertices.add(new Vertex(p3, su0, sv1, color, light));
        vertices.add(new Vertex(p3, su0, sv1, color, light));
        vertices.add(new Vertex(p2, su1, sv1, color, light));
        vertices.add(new Vertex(p1, su1, sv0, color, light));
        vertices.add(new Vertex(p0, su0, sv0, color, light));
    }

    private Vector3f ringPos(Vector3f center, Vector3f normal, Vector3f tangent, float alongSide, float alongAxis) {
        return new Vector3f(center)
                .fma(WIDTH / 2, normal)
                .fma((alongSide - 0.5F) * WIDTH, tangent)
                .fma(alongAxis, this.axisDir);
    }

    private record Vertex(Vector3f pos, float u, float v, int color, int light) {
    }

    public static class Group extends ParticleGroup<WindSwirlParticle> {

        public Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTicks) {
            List<Vertex> vertices = new ArrayList<>();
            for (var p : this.particles) {
                p.extract(vertices, camera, partialTicks);
            }
            return new State(vertices);
        }
    }

    private record State(List<Vertex> vertices) implements ParticleGroupRenderState {

        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            if (vertices.isEmpty()) return;
            collector.submitCustomGeometry(new PoseStack(), RenderUtil.getTranslucentParticleRenderType(), (pose, buffer) -> {
                for (Vertex v : vertices) {
                    buffer.addVertex(pose, v.pos).setUv(v.u, v.v).setColor(v.color).setLight(v.light);
                }
            });
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double axisOrdinal, double unusedY, double unusedZ, RandomSource random) {
            return new WindSwirlParticle(level, x, y, z, Direction.Axis.values()[(int) axisOrdinal], this.sprites.get(random));
        }
    }
}
