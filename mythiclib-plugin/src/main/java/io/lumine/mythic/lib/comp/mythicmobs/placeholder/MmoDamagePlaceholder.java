package io.lumine.mythic.lib.comp.mythicmobs.placeholder;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.core.skills.placeholders.PlaceholderContext;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholder;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholderTypes.StringPlaceholder;
import io.lumine.mythic.core.utils.annotations.MythicPlaceholder;
import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.damage.AttackMetadata;
import io.lumine.mythic.lib.damage.DamageType;
import io.lumine.mythic.lib.util.lang3.Validate;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * {@code <mmodamage>} / {@code <mmodamage.<type>>} — current MythicLib attack damage.
 */
@MythicPlaceholder(placeholder = "mmodamage", usedPlaceholderArguments = 1)
public class MmoDamagePlaceholder extends GenericPlaceholder<String> implements StringPlaceholder {

    public MmoDamagePlaceholder(GenericPlaceholderArguments arguments) {
        super(arguments);
    }

    @Nullable
    @Override
    public String applyWithMetaKeywords(PlaceholderContext context) {
        if (context.getSkillMetadata().isEmpty()) return null;

        Optional<AbstractEntity> damagedOpt = context.getSkillMetadata().get().getEntityTargets().stream().findFirst();
        Validate.isTrue(damagedOpt.isPresent(), "Could not find target entity");
        Entity damaged = damagedOpt.get().getBukkitEntity();

        AttackMetadata attackMeta = MythicLib.plugin.getDamage().findAttack(new EntityDamageEvent(damaged, EntityDamageEvent.DamageCause.CUSTOM, 0));
        Validate.notNull(attackMeta, "Entity not being attacked");

        var extraArgs = getPlaceholderSegmentsManager().getExtraArgs();
        String arg = extraArgs.isEmpty() ? "" : extraArgs.get(0).key();
        if (!arg.isEmpty()) {
            DamageType type = DamageType.valueOf(UtilityMethods.enumName(arg));
            return String.valueOf(attackMeta.getDamage().getDamage(type));
        }

        return String.valueOf(attackMeta.getDamage().getDamage());
    }
}
