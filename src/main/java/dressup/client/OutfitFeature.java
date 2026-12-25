package dressup.client;

import dressup.Outfit;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector4f;

/**
 * The clothes, built from little boxes on the zombie's own head, body, arms and legs, so they move with it.
 * Coordinates are model pixels of each part: the head spans x -4..4, y -8..0 (up is negative), z -4..4 (front is -z).
 */
public class OutfitFeature<T extends LivingEntity, M extends BipedEntityModel<T>> extends FeatureRenderer<T, M> {
    private static final RenderLayer LAYER = RenderLayer.getEntityCutoutNoCull(new Identifier("dressup", "textures/white.png"));

    public OutfitFeature(FeatureRendererContext<T, M> ctx) {
        super(ctx);
    }

    @Override
    public void render(MatrixStack ms, VertexConsumerProvider buffers, int light, T e, float limbAngle, float limbDistance,
                       float tickDelta, float t, float headYaw, float headPitch) {
        byte[] o = OutfitCache.get(e.getId());
        if (o == null || e.isInvisible() || !Outfit.any(o)) return;
        M m = getContextModel();
        Vox x = new Vox(buffers.getBuffer(LAYER), light, LivingEntityRenderer.getOverlay(e, 0));
        boolean child = m.child;
        if (o[Outfit.HEAD] != 0 || o[Outfit.FACE] != 0) {
            ms.push();
            if (child) {
                ms.scale(0.75f, 0.75f, 0.75f);
                ms.translate(0, 1, 0);
            }
            m.head.rotate(ms);
            head(x, ms, o[Outfit.HEAD], t);
            face(x, ms, o[Outfit.FACE]);
            ms.pop();
        }
        ms.push();
        if (child) {
            ms.scale(0.5f, 0.5f, 0.5f);
            ms.translate(0, 1.5f, 0);
        }
        if (o[Outfit.BODY] != 0 || o[Outfit.LEGS] == 1 || o[Outfit.LEGS] == 2) {
            ms.push();
            m.body.rotate(ms);
            body(x, ms, o[Outfit.BODY], t);
            waist(x, ms, o[Outfit.LEGS]);
            ms.pop();
        }
        if (o[Outfit.LEGS] == 3) {
            for (ModelPart leg : new ModelPart[] {m.rightLeg, m.leftLeg}) {
                ms.push();
                leg.rotate(ms);
                x.box(ms, -2.5f, 7, -2.5f, 2.5f, 12.2f, 2.5f, 0xFFD21F);
                x.box(ms, -2.6f, 11.4f, -3.4f, 2.6f, 12.4f, 2.6f, 0xE0A800);
                x.box(ms, -2.6f, 6.6f, -2.6f, 2.6f, 7.4f, 2.6f, 0xFFE46B);
                ms.pop();
            }
        }
        if (o[Outfit.RIGHT_HAND] == 1) balloon(x, ms, m.rightArm, t);
        else if (o[Outfit.RIGHT_HAND] != 0) {
            ms.push();
            m.rightArm.rotate(ms);
            rightHand(x, ms, o[Outfit.RIGHT_HAND], t);
            ms.pop();
        }
        if (o[Outfit.LEFT_HAND] != 0) {
            ms.push();
            m.leftArm.rotate(ms);
            leftHand(x, ms, o[Outfit.LEFT_HAND]);
            ms.pop();
        }
        ms.pop();
    }

    // ---- head ---------------------------------------------------------------------------------

    private static void head(Vox x, MatrixStack ms, int item, float t) {
        switch (item) {
            case 1 -> { // party hat, a little tilted
                ms.push();
                ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(10));
                x.box(ms, -3.2f, -10.5f, -3.2f, 3.2f, -8, 3.2f, 0xFF5FA2);
                x.box(ms, -2.3f, -13, -2.3f, 2.3f, -10.5f, 2.3f, 0xFFE14D);
                x.box(ms, -1.4f, -15.5f, -1.4f, 1.4f, -13, 1.4f, 0x5FD3FF);
                x.box(ms, -0.6f, -17, -0.6f, 0.6f, -15.5f, 0.6f, 0xFF5FA2);
                x.cube(ms, 0, -17.8f, 0, 1.3f, 1.3f, 1.3f, 0xFFFFFF);
                ms.pop();
            }
            case 2 -> { // top hat
                x.box(ms, -6, -9, -6, 6, -8, 6, 0x1E1E1E);
                x.box(ms, -4, -17, -4, 4, -9, 4, 0x262626);
                x.box(ms, -4.2f, -10.8f, -4.2f, 4.2f, -9, 4.2f, 0xC0392B);
            }
            case 3 -> { // propeller cap
                x.box(ms, -4.4f, -10, -4.4f, 0, -8, 0, 0xE74C3C);
                x.box(ms, 0, -10, -4.4f, 4.4f, -8, 0, 0x3498DB);
                x.box(ms, -4.4f, -10, 0, 0, -8, 4.4f, 0xF1C40F);
                x.box(ms, 0, -10, 0, 4.4f, -8, 4.4f, 0x2ECC71);
                x.box(ms, -4, -8.7f, -7.5f, 4, -8, -4.4f, 0xE74C3C);
                x.box(ms, -0.5f, -12.5f, -0.5f, 0.5f, -10, 0.5f, 0x9A9A9A);
                ms.push();
                ms.translate(0, -12.5f / 16, 0);
                ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 35));
                x.box(ms, -6, -0.6f, -1, 6, 0, 1, 0xF39C12);
                x.box(ms, -1, -0.6f, -6, 1, 0, 6, 0xE74C3C);
                ms.pop();
            }
            case 4 -> { // bunny ears that wobble
                for (int s = -1; s <= 1; s += 2) {
                    ms.push();
                    ms.translate(s * 2.2f / 16, -8f / 16, 0);
                    ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * (8 + 6 * MathHelper.sin(t * 0.2f + s))));
                    x.box(ms, -1.2f, -10, -0.6f, 1.2f, 0, 0.6f, 0xF7F7F7);
                    x.box(ms, -0.7f, -8.5f, -0.8f, 0.7f, -1.5f, -0.6f, 0xFFA6C9);
                    ms.pop();
                }
            }
            case 5 -> { // crown
                int gold = 0xF7C531, gem = 0xE0245E;
                x.box(ms, -4.5f, -10, -4.5f, 4.5f, -8, -3.9f, gold);
                x.box(ms, -4.5f, -10, 3.9f, 4.5f, -8, 4.5f, gold);
                x.box(ms, -4.5f, -10, -3.9f, -3.9f, -8, 3.9f, gold);
                x.box(ms, 3.9f, -10, -3.9f, 4.5f, -8, 3.9f, gold);
                for (float s : new float[] {-4.2f, 0, 4.2f}) {
                    x.box(ms, s - 0.6f, -12, -4.5f, s + 0.6f, -10, -3.9f, gold);
                    x.box(ms, s - 0.6f, -12, 3.9f, s + 0.6f, -10, 4.5f, gold);
                    x.box(ms, -4.5f, -12, s - 0.6f, -3.9f, -10, s + 0.6f, gold);
                    x.box(ms, 3.9f, -12, s - 0.6f, 4.5f, -10, s + 0.6f, gold);
                }
                x.box(ms, -0.7f, -9.6f, -4.8f, 0.7f, -8.4f, -4.4f, gem);
                x.box(ms, -3.2f, -9.4f, -4.7f, -2.2f, -8.6f, -4.4f, 0x2E86DE);
                x.box(ms, 2.2f, -9.4f, -4.7f, 3.2f, -8.6f, -4.4f, 0x2E86DE);
            }
            case 6 -> { // chef hat
                x.box(ms, -4.4f, -10.5f, -4.4f, 4.4f, -8, 4.4f, 0xEDEDED);
                x.box(ms, -5.2f, -15, -5.2f, 5.2f, -10.5f, 5.2f, 0xFFFFFF);
                x.box(ms, -3.5f, -16.5f, -3.5f, 3.5f, -15, 3.5f, 0xFAFAFA);
            }
            default -> {}
        }
    }

    private static void face(Vox x, MatrixStack ms, int item) {
        float f = -4.05f;
        switch (item) {
            case 1 -> { // cool shades
                x.box(ms, -3.8f, -5.2f, f - 0.6f, -0.6f, -3, f, 0x111111);
                x.box(ms, 0.6f, -5.2f, f - 0.6f, 3.8f, -3, f, 0x111111);
                x.box(ms, -0.6f, -4.9f, f - 0.5f, 0.6f, -4.3f, f, 0x111111);
                x.box(ms, -4.4f, -5, -4, -4.05f, -4.4f, 1, 0x111111);
                x.box(ms, 4.05f, -5, -4, 4.4f, -4.4f, 1, 0x111111);
                x.box(ms, -3.4f, -5, f - 0.7f, -2.4f, -4.4f, f - 0.6f, 0x6A6A6A);
                x.box(ms, 1, -5, f - 0.7f, 2, -4.4f, f - 0.6f, 0x6A6A6A);
            }
            case 2 -> { // funny nose glasses
                int fr = 0x151515;
                for (int s = -1; s <= 1; s += 2) {
                    float c = s * 2.1f;
                    x.box(ms, c - 1.9f, -6, f - 0.5f, c + 1.9f, -5.4f, f, fr);
                    x.box(ms, c - 1.9f, -3.2f, f - 0.5f, c + 1.9f, -2.6f, f, fr);
                    x.box(ms, c - 1.9f, -5.4f, f - 0.5f, c - 1.3f, -3.2f, f, fr);
                    x.box(ms, c + 1.3f, -5.4f, f - 0.5f, c + 1.9f, -3.2f, f, fr);
                    x.box(ms, c - 1.3f, -5.4f, f - 0.2f, c + 1.3f, -3.2f, f, 0xCDEBFF);
                    x.box(ms, c - 1.9f, -7.6f, f - 0.7f, c + 1.9f, -6.6f, f, fr);
                }
                x.box(ms, -1.2f, -4.2f, f - 2.4f, 1.2f, -1.6f, f, 0xF4A6A0);
                x.box(ms, -3.4f, -1.6f, f - 0.9f, 3.4f, -0.6f, f, 0x3B220F);
            }
            case 3 -> x.box(ms, -1.3f, -4.3f, f - 2.4f, 1.3f, -1.7f, f, 0xFF2A2A);
            case 4 -> { // heart glasses
                int pink = 0xFF4FA0;
                for (int s = -1; s <= 1; s += 2) {
                    float c = s * 2.2f;
                    x.box(ms, c - 1.9f, -5.8f, f - 0.6f, c - 0.1f, -4.4f, f, pink);
                    x.box(ms, c + 0.1f, -5.8f, f - 0.6f, c + 1.9f, -4.4f, f, pink);
                    x.box(ms, c - 1.6f, -4.4f, f - 0.6f, c + 1.6f, -3.6f, f, pink);
                    x.box(ms, c - 0.8f, -3.6f, f - 0.6f, c + 0.8f, -2.9f, f, pink);
                }
                x.box(ms, -0.4f, -5, f - 0.4f, 0.4f, -4.5f, f, pink);
            }
            case 5 -> { // big curly mustache
                int br = 0x3B220F;
                x.box(ms, -3, -2, f - 0.9f, 3, -0.9f, f, br);
                x.box(ms, -4.6f, -2.6f, f - 0.9f, -3, -1.4f, f, br);
                x.box(ms, 3, -2.6f, f - 0.9f, 4.6f, -1.4f, f, br);
                x.box(ms, -5.2f, -3.6f, f - 0.9f, -4.2f, -2.4f, f, br);
                x.box(ms, 4.2f, -3.6f, f - 0.9f, 5.2f, -2.4f, f, br);
            }
            default -> {}
        }
    }

    // ---- body ---------------------------------------------------------------------------------

    private static void body(Vox x, MatrixStack ms, int item, float t) {
        float f = -2.05f;
        switch (item) {
            case 1 -> { // bow tie
                x.box(ms, -0.9f, 0.4f, f - 0.7f, 0.9f, 2, f, 0xC81D3A);
                x.box(ms, -3.4f, -0.2f, f - 0.5f, -0.9f, 2.6f, f, 0xE8334F);
                x.box(ms, 0.9f, -0.2f, f - 0.5f, 3.4f, 2.6f, f, 0xE8334F);
            }
            case 2 -> { // hero cape, flapping
                ms.push();
                ms.translate(0, 0, 2.05f / 16);
                ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12 + 8 * MathHelper.sin(t * 0.3f)));
                x.box(ms, -4.6f, -0.2f, 0, 4.6f, 13, 0.6f, 0xD62828);
                x.box(ms, -1.6f, 3, 0.6f, 1.6f, 6, 0.75f, 0xFFD23F);
                ms.pop();
                x.box(ms, -4.6f, -0.4f, -2.3f, 4.6f, 0.6f, 2.3f, 0xB31E1E);
            }
            case 3 -> { // flower necklace
                int[] cols = {0xFF5FA2, 0xFFE14D, 0xFFFFFF, 0x9B59FF, 0xFF8C1A};
                int k = 0;
                for (float a = -3.6f; a <= 3.61f; a += 1.8f) x.cube(ms, a, 0.8f, f - 0.5f, 0.85f, 0.85f, 0.6f, cols[k++ % cols.length]);
                for (float a = -1.2f; a <= 1.21f; a += 1.2f) {
                    x.cube(ms, -4.4f, 0.6f, a, 0.6f, 0.8f, 0.6f, cols[k++ % cols.length]);
                    x.cube(ms, 4.4f, 0.6f, a, 0.6f, 0.8f, 0.6f, cols[k++ % cols.length]);
                }
                x.cube(ms, 0, 2.6f, f - 0.5f, 0.9f, 0.9f, 0.6f, 0xFF3B3B);
            }
            case 4 -> { // necktie
                x.box(ms, -0.9f, 0, f - 0.7f, 0.9f, 1.4f, f, 0x1F4FB5);
                x.box(ms, -1, 1.4f, f - 0.5f, 1, 7.5f, f, 0x2B63D9);
                for (float y = 2.4f; y < 7; y += 1.8f) x.box(ms, -1.05f, y, f - 0.55f, 1.05f, y + 0.5f, f - 0.05f, 0xFFD23F);
            }
            default -> {}
        }
    }

    private static void waist(Vox x, MatrixStack ms, int item) {
        if (item == 1) { // tutu
            x.box(ms, -5.6f, 9.6f, -3.6f, 5.6f, 11.6f, 3.6f, 0xFF8FC8);
            x.box(ms, -6.8f, 10.8f, -4.8f, 6.8f, 12.4f, 4.8f, 0xFFC2E2);
            x.box(ms, -6, 12.4f, -4, 6, 12.9f, 4, 0xFF8FC8);
        } else if (item == 2) { // duck swim ring
            int y = 0xFFD93B;
            x.box(ms, -6.5f, 9, -4.8f, 6.5f, 12, -2.6f, y);
            x.box(ms, -6.5f, 9, 2.6f, 6.5f, 12, 4.8f, y);
            x.box(ms, -6.5f, 9, -2.6f, -4.3f, 12, 2.6f, y);
            x.box(ms, 4.3f, 9, -2.6f, 6.5f, 12, 2.6f, y);
            x.box(ms, -1.8f, 5.6f, -6.6f, 1.8f, 9, -3.2f, y);
            x.box(ms, -1.1f, 7.2f, -8, 1.1f, 8.3f, -6.6f, 0xFF8C1A);
            x.box(ms, -1.5f, 6.4f, -6.7f, -0.8f, 7.1f, -6.6f, 0x111111);
            x.box(ms, 0.8f, 6.4f, -6.7f, 1.5f, 7.1f, -6.6f, 0x111111);
        }
    }

    // ---- hands: arm space, the hand is at y = 10 and "up" is -z while the arm points forward ----

    private static void rightHand(Vox x, MatrixStack ms, int item, float t) {
        if (item == 2) { // lollipop
            x.box(ms, -1.3f, 9.7f, -9, -0.7f, 10.3f, 0, 0xF5F5F5);
            x.box(ms, -3.8f, 9.6f, -14.5f, 1.8f, 10.4f, -9, 0xFF4F8B);
            x.box(ms, -2.8f, 9.5f, -13.5f, 0.8f, 10.5f, -10, 0xFFFFFF);
            x.box(ms, -2, 9.45f, -12.7f, 0, 10.55f, -10.8f, 0x7AD7FF);
        } else if (item == 3) { // pinwheel, spinning
            x.box(ms, -1.3f, 9.7f, -10, -0.7f, 10.3f, 0, 0x8E5A2B);
            ms.push();
            ms.translate(-1f / 16, 9.4f / 16, -10f / 16);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 25));
            int[] cols = {0xFF4F4F, 0x4FA8FF, 0xFFE14D, 0x5FE37A};
            for (int i = 0; i < 4; i++) {
                ms.push();
                ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 90));
                x.box(ms, 0, -0.4f, -0.6f, 4.5f, 0.4f, 1.8f, cols[i]);
                ms.pop();
            }
            x.cube(ms, 0, -0.5f, 0, 0.6f, 0.4f, 0.6f, 0xFFFFFF);
            ms.pop();
        }
    }

    private static void leftHand(Vox x, MatrixStack ms, int item) {
        switch (item) {
            case 1 -> { // sunflower
                x.box(ms, 0.7f, 9.7f, -10, 1.3f, 10.3f, 0, 0x3FA34D);
                x.box(ms, -1.8f, 9.6f, -15.5f, 3.8f, 10.4f, -9.9f, 0xFFD000);
                x.box(ms, -0.4f, 9.4f, -14.2f, 2.4f, 10.6f, -11.2f, 0x6B3E1E);
            }
            case 2 -> { // ice cream cone
                x.box(ms, 0.4f, 9.4f, -4, 1.6f, 10.6f, -0.5f, 0xD8A25E);
                x.box(ms, -0.2f, 8.8f, -6.5f, 2.2f, 11.2f, -4, 0xE3B273);
                x.box(ms, -0.9f, 8.1f, -9.5f, 2.9f, 11.9f, -6.5f, 0xFFB3D1);
                x.box(ms, -0.6f, 8.4f, -11.5f, 2.6f, 11.6f, -9.5f, 0xFFF4E0);
                x.box(ms, 0.6f, 9.6f, -12.6f, 1.4f, 10.4f, -11.5f, 0xE0102A);
            }
            case 3 -> { // rubber duck
                x.box(ms, -1, 8, -5, 3, 12.5f, -1, 0xFFD93B);
                x.box(ms, -0.2f, 9.6f, -8, 2.2f, 12, -5, 0xFFD93B);
                x.box(ms, 0.4f, 12, -6.8f, 1.6f, 13.3f, -6, 0xFF8C1A);
                x.box(ms, -0.3f, 11.6f, -7.6f, 0.3f, 12.05f, -7, 0x111111);
                x.box(ms, 1.7f, 11.6f, -7.6f, 2.3f, 12.05f, -7, 0x111111);
            }
            default -> {}
        }
    }

    /** A balloon on a string. The string starts at the hand, the balloon floats above the head. */
    private static void balloon(Vox x, MatrixStack ms, ModelPart arm, float t) {
        MatrixStack tmp = new MatrixStack();
        arm.rotate(tmp);
        Vector4f hand = tmp.peek().getPositionMatrix().transform(new Vector4f(-1f / 16, 10f / 16, 0, 1));
        float hx = hand.x * 16, hy = hand.y * 16, hz = hand.z * 16;
        float bx = hx - 1 + MathHelper.sin(t * 0.07f) * 0.8f, by = -22 + MathHelper.sin(t * 0.11f) * 0.8f, bz = hz + 3;
        int n = 10;
        for (int i = 0; i < n; i++) {
            float a = (i + 0.5f) / n;
            x.cube(ms, MathHelper.lerp(a, hx, bx), MathHelper.lerp(a, hy, by + 5), MathHelper.lerp(a, hz, bz), 0.18f, (by + 5 - hy) / n / 2 * -1 + 0.2f, 0.18f, 0xEEEEEE);
        }
        x.cube(ms, bx, by + 4.6f, bz, 0.8f, 0.6f, 0.8f, 0xC81D3A);
        x.cube(ms, bx, by, bz, 3.2f, 4, 3.2f, 0xE8334F);
        x.cube(ms, bx, by, bz, 4, 3, 2.4f, 0xE8334F);
        x.cube(ms, bx, by, bz, 2.4f, 3, 4, 0xE8334F);
        x.cube(ms, bx - 1.4f, by - 2, bz - 3.3f, 0.7f, 1, 0.2f, 0xFF9AA8);
    }
}
