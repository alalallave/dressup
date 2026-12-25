package dressup.client;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Draws plain colored boxes in model pixels (1/16 block), lit like the mob they sit on. */
final class Vox {
    private final VertexConsumer v;
    private final int light, overlay;

    Vox(VertexConsumer v, int light, int overlay) {
        this.v = v;
        this.light = light;
        this.overlay = overlay;
    }

    void box(MatrixStack ms, float x0, float y0, float z0, float x1, float y1, float z1, int rgb) {
        x0 /= 16; y0 /= 16; z0 /= 16; x1 /= 16; y1 /= 16; z1 /= 16;
        Matrix4f p = ms.peek().getPositionMatrix();
        Matrix3f n = ms.peek().getNormalMatrix();
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        quad(p, n, r, g, b, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(p, n, r, g, b, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(p, n, r, g, b, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
        quad(p, n, r, g, b, 0, 0, 1, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1);
        quad(p, n, r, g, b, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1);
        quad(p, n, r, g, b, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
    }

    /** A box centered on (x, y, z) with the given half sizes. */
    void cube(MatrixStack ms, float x, float y, float z, float hx, float hy, float hz, int rgb) {
        box(ms, x - hx, y - hy, z - hz, x + hx, y + hy, z + hz, rgb);
    }

    private void quad(Matrix4f p, Matrix3f n, int r, int g, int b, float nx, float ny, float nz, float... q) {
        for (int i = 0; i < 12; i += 3) {
            v.vertex(p, q[i], q[i + 1], q[i + 2]).color(r, g, b, 255).texture(0.5f, 0.5f).overlay(overlay).light(light).normal(n, nx, ny, nz).next();
        }
    }
}
