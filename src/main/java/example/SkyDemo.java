package example;

import eu.veltra.api.Addon;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class SkyDemo implements Addon {
    public int apiVersion() { return VERSION; }

    public void onLoad(Context ctx) {
        var hud = ctx.module("SkyPanel", "Shows a custom HUD", Category.RENDER);
        var icon = hud.toggle("Icon", true);
        var position = hud.drag("Position", 12, 32, 75, 20);
        var color = hud.color("Tint", 0xff78dfff);
        var label = hud.mode("Label", "Sky", "Veltra");
        var star = ctx.asset("textures/star.png");
        hud.onHud(frame -> {
            var pos = position.get();
            int left = (int) pos.x, top = (int) pos.y;
            frame.rect(left, top, 75, 20, 0xce16233a, 5);
            if (icon.get()) frame.texture(star, left + 4, top + 4, 12, 12, color.get());
            var mc = MinecraftClient.getInstance();
            frame.draw().drawText(mc.textRenderer, label.get(), left + 21, top + 6, color.get(), true);
        });
        var world = ctx.module("SkyRing", "Draws a ring at your feet", Category.RENDER);
        var radius = world.slider("Radius", 1.5f, .5f, 4, .1f);
        var glow = world.toggle("Glow", true);
        var shader = ctx.asset("core/halo");
        world.onWorld(frame -> {
            var player = MinecraftClient.getInstance().player;
            if (player == null) return;
            var center = player.getLerpedPos(frame.delta()).add(0, .08, 0);
            double r = radius.get() / 0.82;
            if (glow.get()) frame.quad(shader, center.add(-r,0,-r), center.add(r,0,-r),
                    center.add(r,0,r), center.add(-r,0,r), 0x9978dfff);
            for (int i = 0; i < 48; i++) {
                frame.line(point(center, radius.get(), i), point(center, radius.get(), i + 1), 0xff78dfff, 2);
            }
        });
        ctx.command("skyview", "skyview", "Show camera angles", args -> {
            var view = ctx.rotations().camera();
            ctx.message("Yaw " + Math.round(view.yaw()) + " / Pitch " + Math.round(view.pitch()));
        });
        ctx.command("sky", "sky", "Toggle SkyPanel", args -> {
            hud.enabled(!hud.enabled());
            ctx.message("SkyPanel " + hud.enabled());
        });
    }

    private static Vec3d point(Vec3d center, float radius, int i) {
        double angle = Math.PI * i / 24;
        return center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
    }
}


