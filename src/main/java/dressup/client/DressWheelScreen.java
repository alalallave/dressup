package dressup.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dressup.DressUp;
import dressup.Outfit;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

/** The radial menu: six parts of the zombie around a "Surprise!" button in the middle. */
public class DressWheelScreen extends Screen {
    private static final int NONE = -2, CENTER = -1;
    private static final float OUTER = 92, INNER = 30;
    private int hovered = NONE;

    public DressWheelScreen() {
        super(Text.literal("Dress Up"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        if (client.player == null || DressUp.held(client.player) == null) close();
    }

    /** Segment i is centered at -90 + 60 i degrees: Head on top, then clockwise. */
    private int pick(double mx, double my) {
        double dx = mx - width / 2.0, dy = my - height / 2.0, d = Math.sqrt(dx * dx + dy * dy);
        if (d < INNER) return CENTER;
        if (d > OUTER + 40) return NONE;
        double a = Math.toDegrees(Math.atan2(dy, dx)) + 90 + 30;
        return (int) Math.floor(((a % 360) + 360) % 360 / 60) % Outfit.SLOTS;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        hovered = pick(mx, my);
        float cx = width / 2f, cy = height / 2f;
        ZombieEntity z = client.player == null ? null : DressUp.held(client.player);
        byte[] o = z == null ? null : OutfitCache.get(z.getId());
        Matrix4f m = ctx.getMatrices().peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < Outfit.SLOTS; i++) {
            int col = i == hovered ? 0xE0E85A9B : 0xB0201A2A;
            float a0 = -120 + i * 60 + 1.5f, a1 = a0 + 57;
            ring(b, m, cx, cy, INNER + 3, i == hovered ? OUTER + 6 : OUTER, a0, a1, col);
        }
        ring(b, m, cx, cy, 0, INNER, 0, 360, hovered == CENTER ? 0xE0FFB627 : 0xC0352C48);
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.disableBlend();

        for (int i = 0; i < Outfit.SLOTS; i++) {
            double a = Math.toRadians(-90 + i * 60);
            int lx = (int) (cx + Math.cos(a) * (INNER + OUTER) / 2 * 1.05), ly = (int) (cy + Math.sin(a) * (INNER + OUTER) / 2 * 1.05);
            int cur = o == null ? 0 : o[i];
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(Outfit.SLOT_NAMES[i]).styled(s -> s.withBold(true)), lx, ly - 9, 0xFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, cur == 0 ? "-" : Outfit.name(i, cur), lx, ly + 2, cur == 0 ? 0xA0A0A0 : 0xFFE36B);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Surprise!").styled(s -> s.withBold(true)), (int) cx, (int) cy - 4, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("DRESS UP").styled(s -> s.withBold(true)), (int) cx, (int) (cy - OUTER - 22), 0xFF8AD0);
        if (hovered >= 0) {
            int next = ((o == null ? 0 : o[hovered]) + 1) % (Outfit.ITEMS[hovered].length + 1);
            ctx.drawCenteredTextWithShadow(textRenderer, next == 0 ? "Next: take it off" : "Next: " + Outfit.name(hovered, next), (int) cx, (int) (cy + OUTER + 14), 0xFFFFFF);
        } else if (hovered == CENTER) {
            ctx.drawCenteredTextWithShadow(textRenderer, "A random funny outfit", (int) cx, (int) (cy + OUTER + 14), 0xFFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Let go of R over a part, or click it", (int) cx, (int) (cy + OUTER + 28), 0xB8B8B8);
    }

    private static void ring(BufferBuilder b, Matrix4f m, float cx, float cy, float r0, float r1, float a0, float a1, int argb) {
        int a = argb >>> 24, r = argb >> 16 & 255, g = argb >> 8 & 255, bl = argb & 255;
        int steps = Math.max(6, (int) ((a1 - a0) / 5));
        for (int s = 0; s < steps; s++) {
            double t0 = Math.toRadians(a0 + (a1 - a0) * s / steps), t1 = Math.toRadians(a0 + (a1 - a0) * (s + 1) / steps);
            float x00 = cx + (float) Math.cos(t0) * r0, y00 = cy + (float) Math.sin(t0) * r0;
            float x01 = cx + (float) Math.cos(t0) * r1, y01 = cy + (float) Math.sin(t0) * r1;
            float x10 = cx + (float) Math.cos(t1) * r0, y10 = cy + (float) Math.sin(t1) * r0;
            float x11 = cx + (float) Math.cos(t1) * r1, y11 = cy + (float) Math.sin(t1) * r1;
            b.vertex(m, x00, y00, 0).color(r, g, bl, a).next();
            b.vertex(m, x11, y11, 0).color(r, g, bl, a).next();
            b.vertex(m, x01, y01, 0).color(r, g, bl, a).next();
            b.vertex(m, x00, y00, 0).color(r, g, bl, a).next();
            b.vertex(m, x10, y10, 0).color(r, g, bl, a).next();
            b.vertex(m, x11, y11, 0).color(r, g, bl, a).next();
        }
    }

    public static void apply(int choice) {
        if (choice == NONE) return;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(choice);
        ClientPlayNetworking.send(DressUp.DRESS, buf);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        apply(pick(mx, my));
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (DressUpClient.WHEEL.matchesKey(keyCode, scanCode)) {
            apply(hovered);
            close();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }
}
