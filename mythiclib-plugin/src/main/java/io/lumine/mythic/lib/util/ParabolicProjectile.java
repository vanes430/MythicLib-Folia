package io.lumine.mythic.lib.util;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.version.VParticle;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.util.Vector;

import java.util.function.Consumer;

public class ParabolicProjectile implements Runnable {
    private ScheduledTask task;
    private final Location target;
    private final Consumer<Location> display;
    private final Vector vec;
    private final Runnable end;
    private final int speed;

    // Calculation
    private final Location loc;
    private int j;

    public ParabolicProjectile(Location source, Location target, Color color) {
        this(source, target, VParticle.REDSTONE.get(), () -> {
        }, 1, color, 1);
    }

    public ParabolicProjectile(Location source, Location target, Particle particle, Runnable end, int speed, Color color, float size) {
        this(source, target, target.clone().subtract(source).toVector().multiply(.1).setY(6).normalize().multiply(.3), end, speed,
                (loc) -> loc.getWorld().spawnParticle(particle, loc, 1, new Particle.DustOptions(color, size)));
    }

    public ParabolicProjectile(Location source, Location target, Runnable end, Color color) {
        this(source, target, target.clone().subtract(source).toVector().multiply(.1).setY(6).normalize().multiply(.3), end, 1,
                (loc) -> loc.getWorld().spawnParticle(VParticle.REDSTONE.get(), loc, 1, new Particle.DustOptions(color, 1f)));
    }

    public ParabolicProjectile(Location source, Location target, Particle particle) {
        this(source, target, target.clone().subtract(source).toVector().multiply(.1).setY(6).normalize().multiply(.3), () -> {
        }, 1, (loc) -> loc.getWorld().spawnParticle(particle, loc, 0));
    }

    public ParabolicProjectile(Location source, Location target, Runnable end, int speed, VParticle spellParticle) {
        this(source, target, target.clone().subtract(source).toVector().multiply(.1).setY(6).normalize().multiply(.3), end, speed,
                spellParticle::spawnSafeSpell);
    }

    public ParabolicProjectile(Location source, Location target, Vector vec, Runnable end, int speed, Particle particle) {
        this(source, target, vec, end, speed, (loc) -> loc.getWorld().spawnParticle(particle, loc, 0));
    }

    private ParabolicProjectile(Location source, Location target, Vector vec, Runnable end, int speed, Consumer<Location> display) {
        loc = source.clone();
        this.target = target;
        this.display = display;
        this.end = end;
        this.vec = vec;
        this.speed = Math.max(1, speed);

        this.task = Bukkit.getRegionScheduler().runAtFixedRate(MythicLib.plugin, loc, scheduled -> run(), 1, 1);
    }

    @Override
    public void run() {
        for (int k = 0; k < speed; k++) {
            if (j++ > 100 || loc.distanceSquared(target) < .8) {
                end.run();
                if (task != null) task.cancel();
            }

            double c = Math.min(1, (double) j / 40);
            display.accept(loc.add(target.clone().subtract(loc).toVector().normalize().multiply(c).add(vec.clone().multiply(1 - c))));
        }
    }
}
