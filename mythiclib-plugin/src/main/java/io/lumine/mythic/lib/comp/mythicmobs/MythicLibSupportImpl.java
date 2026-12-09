package io.lumine.mythic.lib.comp.mythicmobs;

import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.skills.CustomComponentRegistry;
import io.lumine.mythic.bukkit.compatibility.MythicLibSupport;
import io.lumine.mythic.bukkit.events.MythicConditionLoadEvent;
import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;
import io.lumine.mythic.bukkit.utils.Events;
import io.lumine.mythic.bukkit.utils.plugin.ReloadableModule;
import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.comp.mythicmobs.condition.CanTargetCondition;
import io.lumine.mythic.lib.comp.mythicmobs.mechanic.MMODamageMechanic;
import io.lumine.mythic.lib.comp.mythicmobs.mechanic.MultiplyDamageMechanic;
import io.lumine.mythic.lib.comp.mythicmobs.mechanic.SetMMODamageSplits;
import io.lumine.mythic.lib.skill.result.MythicMobsSkillResult;
import io.lumine.mythic.lib.util.lang3.Validate;


public class MythicLibSupportImpl extends ReloadableModule<MythicBukkit> implements MythicLibSupport {
    public MythicLibSupportImpl() {
        super(MythicBukkit.inst());
    }

    @Override
    public void load(MythicBukkit plugin) {

        Events.subscribe(MythicMechanicLoadEvent.class).handler(event -> {

            // MMO damage mechanic
            if (event.getMechanicName().equalsIgnoreCase("mmodamage") || event.getMechanicName().equalsIgnoreCase("mmod"))
                event.register(new MMODamageMechanic(event.getContainer().getManager(), event.getContainer().getFile(), event.getMechanicName(), event.getConfig()));

            // Multiply damage mechanic
            if (event.getMechanicName().equalsIgnoreCase("multiplydamage"))
                event.register(new MultiplyDamageMechanic(event.getConfig()));

            // Set MMO damage types
            if (event.getMechanicName().equalsIgnoreCase("setmmodamagesplits"))
                event.register(new SetMMODamageSplits(event.getConfig()));

        });

        Events.subscribe(MythicConditionLoadEvent.class).handler(event -> {

            // Can Target condition
            if (event.getConditionName().equalsIgnoreCase("canTarget"))
                event.register(new CanTargetCondition(event.getConditionName(), event.getConfig()));

        });

        // Register MythicMobs placeholders ({@code @MythicPlaceholder} classes
        // in the placeholder subpackage) through the component registry.
        // The registry re-injects them on every MythicMobs reload event.
        new CustomComponentRegistry(MythicBukkit.inst(), "io.lumine.mythic.lib.comp.mythicmobs.placeholder");
    }

    @Override
    public void unload() {
    }

}
