package com.tsomain;

import net.minecraft.util.math.Vec3d;

public record Shot(Vec3d pos, float yaw, float pitch, double fov) {
    private static Vec3d lerp(Vec3d a, Vec3d b, double p) {
        p = Math.max(0, Math.min(1, p));
        p = p * p * (3 - 2 * p);
        return a.lerp(b, p);
    }

    private static Shot look(Vec3d from, Vec3d to, double fov) {
        Vec3d d = to.subtract(from);
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        return new Shot(from, yaw, pitch, fov);
    }

    private static Vec3d at(double f, double r, double u) {
        return Trailer.at(f, r, u);
    }

    public static Shot now(float delta) {
        double t = Trailer.t + delta;
        Vec3d head = at(0, 0, 1.6);
        Shot s;
        if (t < 60) {
            s = look(lerp(at(-6, 3, 3.5), at(-4, 1, 2.3), t / 60), head, 70);
        } else if (t < 180) {
            s = look(lerp(at(-3.5, -1.5, 1.2), at(-1.8, -0.9, 1.7), (t - 60) / 120), at(10, 0, 1.8), 70);
        } else if (t < 230) {
            s = look(lerp(at(2.2, 0, 1.65), at(0.8, 0, 1.65), (t - 180) / 15), head, 35);
        } else if (t < 270) {
            s = look(lerp(at(2.5, 1.2, 1.2), at(2.0, -0.6, 1.4), (t - 230) / 40), at(0, 0, 1.3), 60);
        } else if (t < 330) {
            s = look(lerp(at(3, 0, 1.5), at(-8, 0, 6), (t - 270) / 60), at(4, 0, 1.5), 80);
        } else if (t < 390) {
            double a = (t - 330) / 60 * Math.PI * 0.8 - 1.2;
            s = look(at(5 + Math.cos(a) * 11, Math.sin(a) * 11, 5), at(4, 0, 1.2), 75);
        } else if (t < 450) {
            s = look(lerp(at(1, 1, 2), at(5, -0.5, 2.4), (t - 390) / 60), at(9, -0.8, 2.2), 55);
        } else if (t < 520) {
            s = look(lerp(at(0, -9, 3), at(2, 9, 3), (t - 450) / 70), at(8, 0, 1.3), 75);
        } else {
            s = look(lerp(at(4, 0, 1.3), at(2.6, 0, 1.4), (t - 520) / 28), at(0, 0, 1.3), 55);
        }
        double shake = 0;
        if (t > 60 && t < 180 && t % 20 < 6) shake = 0.05;
        if (t > 270 && t < 290) shake = 0.12;
        if (t > 450 && t < 548 && t % 7 < 3) shake = 0.14;
        if (shake > 0) {
            Vec3d jitter = new Vec3d(Math.sin(t * 17), Math.cos(t * 23), Math.sin(t * 29)).multiply(shake);
            s = new Shot(s.pos.add(jitter), s.yaw, s.pitch, s.fov);
        }
        return s;
    }
}
