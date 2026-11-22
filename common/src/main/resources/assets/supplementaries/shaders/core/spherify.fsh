#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:light.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>


uniform sampler2D Sampler0;

in vec4 lightMapColor;

in vec3 spherePos;
flat in mat3 sphereRot;
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec3 vertexPos;

out vec4 fragColor;

const float Radius = 0.25;

// Returns intersection distance 't' along ray or -1 if no hit
float intersectSphere(vec3 rayOrigin, vec3 rayDir, vec3 center, float radius) {
    vec3 oc = rayOrigin - center;
    float b = dot(oc, rayDir);
    float c = dot(oc, oc) - radius * radius;
    float disc = b * b - c;
    if (disc < 0.0) return -1.0;
    float t = -b - sqrt(disc);
    return (t >= 0.0) ? t : (-b + sqrt(disc) >= 0.0 ? -b + sqrt(disc) : -1.0);
}

// maps a direction vector to UV coordinates on a cubemap atlas
vec2 cubeMapUV(vec3 direction) {
    float x = direction.x;
    float y = direction.y;
    float z = direction.z;

    float abs_x = abs(x);
    float abs_y = abs(y);
    float abs_zf = abs(-z);// north = -z

    float max_axis;
    float uc, vc;
    float u, v;
    vec2 base_uv;

    if (abs_x >= abs_y && abs_x >= abs_zf) {
        max_axis = abs_x;
        if (x < 0.0) {
            // West → leftmost cell in bottom row
            uc = z;
            vc = -y;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(2.0 / 4.0, 1.0 / 2.0);
        } else {
            // East → 3rd cell in bottom row
            uc = -z;
            vc = -y;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(0.0 / 4.0, 1.0 / 2.0);
        }
    } else if (abs_y >= abs_x && abs_y >= abs_zf) {
        max_axis = abs_y;
        if (y > 0.0) {
            // Up → 2nd cell in top row
            uc = -x;
            vc = -z;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(1.0 / 4.0, 0.0 / 2.0);
        } else {
            // Down → 3rd cell in top row
            uc = -x;
            vc = -z;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(2.0 / 4.0, 0.0 / 2.0);
        }
    } else {
        max_axis = abs_zf;
        if (-z > 0.0) {
            // North → 2nd cell in bottom row
            uc = -x;
            vc = -y;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(1.0 / 4.0, 1.0 / 2.0);
        } else {
            // South → 4th cell in bottom row
            uc = x;
            vc = -y;
            u = 0.5 * (uc / max_axis + 1.0);
            v = 0.5 * (vc / max_axis + 1.0);
            base_uv = vec2(3.0 / 4.0, 1.0 / 2.0);
        }
    }

    // Scale u,v from local face space (0–1) to global atlas space
    vec2 final_uv = base_uv + vec2(u, v) * vec2(1.0 / 4.0, 1.0 / 2.0);
    return final_uv;
}

void main() {
    // The quad is a camera-facing billboard, so in view space the camera sits at the
    // origin and vertexPos (interpolated per-fragment) is already the point on the quad
    // the ray passes through. This avoids reconstructing the ray from gl_FragCoord/ScreenSize,
    // which broke under Iris since its internal framebuffers aren't always window-sized.
    vec3 rayOrigin = vec3(0.0);
    vec3 rayDir = normalize(vertexPos);

    float t = intersectSphere(rayOrigin, rayDir, spherePos, Radius);
    if (t < 0.0){
        discard;
    }

    vec3 intersect = rayOrigin + t * rayDir;
    vec3 normal_view = normalize(intersect - spherePos);

    // Convert normal to world space by inverse rotation of ModelView
    vec3 normal_world = normalize(inverse(mat3(ModelViewMat)) * normal_view);

    vec3 rotatedNormal = sphereRot *  normal_world;

    vec2 uv = cubeMapUV(rotatedNormal);
    vec4 baseColor = texture(Sampler0, uv);

    baseColor *= minecraft_mix_light(Light0_Direction, Light1_Direction, normal_world, vec4(1.0, 1.0, 1.0, 1.0));
    baseColor *= ColorModulator;
    baseColor *= lightMapColor;
    baseColor = apply_fog(baseColor, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);

    fragColor = baseColor;
    // Optional fog, comment in if you want

    //distance from sphere = color
    //fragColor = fragColor+ vec4(1.0 - length(vertexPos - spherePos) / Radius, 0.0, 0.0, 1.0);

    // Project the intersection point into clip space
    vec4 clipSpacePos = ProjMat * vec4(intersect, 1.0);

    // Perform perspective divide to get normalized device coordinates (NDC)
    vec3 ndc2 = clipSpacePos.xyz / clipSpacePos.w;
    // Convert from NDC z (-1 to 1) to window-space depth (0 to 1)
    gl_FragDepth = 0.5 * ndc2.z + 0.5;


}
