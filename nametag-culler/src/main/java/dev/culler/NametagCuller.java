package dev.culler;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Nametag-Culling: Einmal pro Tick wird berechnet, welche Spieler ein Nametag
 * bekommen dürfen. Der Renderer fragt dann nur noch per O(1)-Lookup nach.
 */
public class NametagCuller implements ClientModInitializer {

    // ---- Einstellungen (hier anpassen) ----
    public static final int MAX_TAGS = 20;
    public static final double MAX_DISTANCE = 48.0;
    public static final double MIN_VIEW_DOT = 0.10;
    public static final double ALWAYS_SHOW_DIST = 6.0;
    // ---------------------------------------

    private static volatile IntOpenHashSet allowed = new IntOpenHashSet();

    private record Candidate(int id, double distSq) {}

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(NametagCuller::update);
    }

    public static boolean isAllowed(int entityId) {
        return allowed.contains(entityId);
    }

    private static void update(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            allowed = new IntOpenHashSet();
            return;
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        Vector3f fwd = camera.getHorizontalPlane();
        double maxSq = MAX_DISTANCE * MAX_DISTANCE;
        double nearSq = ALWAYS_SHOW_DIST * ALWAYS_SHOW_DIST;

        List<Candidate> list = new ArrayList<>(64);
        for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
            if (p == client.player) continue;

            double dx = p.getX() - camPos.x;
            double dy = p.getY() + p.getHeight() - camPos.y;
            double dz = p.getZ() - camPos.z;
            double dSq = dx * dx + dy * dy + dz * dz;
            if (dSq > maxSq) continue;

            if (dSq > nearSq) {
                double len = Math.sqrt(dSq);
                double dot = (dx * fwd.x + dy * fwd.y + dz * fwd.z) / len;
                if (dot < MIN_VIEW_DOT) continue;
            }
            list.add(new Candidate(p.getId(), dSq));
        }

        list.sort((a, b) -> Double.compare(a.distSq, b.distSq));

        IntOpenHashSet result = new IntOpenHashSet(MAX_TAGS * 2);
        for (int i = 0; i < list.size() && i < MAX_TAGS; i++) {
            result.add(list.get(i).id);
        }
        allowed = result;
    }
}
