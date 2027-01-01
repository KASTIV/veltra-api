package eu.veltra.api;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public interface Addon {
    int VERSION = 1;
    int apiVersion();
    void onLoad(Context context);
    default void onReload() {}
    default void onUnload() {}

    enum Category { COMBAT, MOVEMENT, PLAYER, OTHER, RENDER }

    interface Context {
        String id();
        Path data();
        RotationManager rotations();
        default Identifier asset(String path) { return Identifier.of(id(), path); }
        Module module(String name, String description, Category category);
        void command(String name, String usage, String description, Consumer<String[]> handler);
        void message(String text);
    }

    interface Module {
        boolean enabled();
        void enabled(boolean value);
        Supplier<org.joml.Vector2f> drag(String label, float x, float y, float width, float height);
        Supplier<Boolean> toggle(String label, boolean initial);
        Supplier<Float> slider(String label, float initial, float min, float max, float step);
        Supplier<Integer> color(String label, int argb);
        Supplier<String> mode(String label, String... choices);
        Supplier<String> text(String label, String initial);
        void onEnable(Runnable action);
        void onDisable(Runnable action);
        void onTick(Runnable action);
        void onKey(Consumer<Integer> action);
        void onHud(Consumer<Hud> action);
        void onWorld(Consumer<World> action);
    }

    interface Hud {
        DrawContext draw();
        float delta();
        void rect(float x, float y, float width, float height, int argb, float radius);
        void msdf(Identifier font, String text, float x, float y, float size, int argb);
        void blur(float x, float y, float width, float height, float alpha, int tint);
        void texture(Identifier id, int x, int y, int width, int height, int tint);
    }

    interface World {
        MatrixStack matrices();
        float delta();
        Vec3d camera();
        void quad(Identifier shader, Vec3d a, Vec3d b, Vec3d c, Vec3d d, int argb);
        void line(Vec3d from, Vec3d to, int argb, float width);
    }
}


