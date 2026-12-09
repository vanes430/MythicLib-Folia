package io.lumine.mythic.lib.skill.handler.def.target;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.TargetSkillResult;
import io.lumine.mythic.lib.version.Sounds;
import io.lumine.mythic.lib.version.VParticle;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

@BuiltinSkillHandler(mods = {"duration"})
public class Shock extends SkillHandler<TargetSkillResult> {
    public Shock(ConfigurationSection config) {
        super(config);
    }

    @Override
    public @NotNull TargetSkillResult getResult(SkillMetadata meta) {
        return new TargetSkillResult(meta);
    }

    @Override
    public void whenCast(TargetSkillResult result, SkillMetadata skillMeta) {
        LivingEntity target = result.getTarget();
        Player caster = skillMeta.getCaster().getPlayer();

        double duration = skillMeta.getParameter("duration");

        target.getWorld().playSound(target.getLocation(), Sounds.ENTITY_ZOMBIE_PIGMAN_ANGRY, 1, 2);
        playParticleEffect(target.getLocation(), Math.toRadians(caster.getEyeLocation().getYaw() - 90));

        ScheduledTask[] task = new ScheduledTask[1];
        Runnable body = new Runnable() {
            int ti = 0;

            public void run() {
                if (ti++ > (duration * 10) || target.isDead()) {
                    if (task[0] != null) task[0].cancel();
                } else target.playEffect(EntityEffect.HURT);
            }
        };
        task[0] = target.getScheduler().runAtFixedRate(MythicLib.plugin, scheduled -> body.run(), () -> {
        }, 1, 2);
    }

    private void playParticleEffect(Location loc, double startingAngle) {
        ScheduledTask[] task = new ScheduledTask[1];
        Runnable body = new Runnable() {
            double ti = startingAngle;

            public void run() {
                for (int j = 0; j < 3; j++) {
                    ti += Math.PI / 15;
                    loc.getWorld().spawnParticle(VParticle.LARGE_SMOKE.get(), loc.clone().add(Math.cos(ti), 1, Math.sin(ti)), 0);
                }

                if (ti >= Math.PI * 2 + startingAngle && task[0] != null) task[0].cancel();
            }
        };
        task[0] = Bukkit.getRegionScheduler().runAtFixedRate(MythicLib.plugin, loc, scheduled -> body.run(), 1, 1);
    }
}
