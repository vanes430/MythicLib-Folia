package io.lumine.mythic.lib.comp.mythicmobs.placeholder;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.core.skills.placeholders.PlaceholderContext;
import io.lumine.mythic.core.skills.placeholders.types.EntityScopedPlaceholder;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholderTypes.StringPlaceholder;
import io.lumine.mythic.core.utils.annotations.MythicPlaceholder;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.api.stat.StatMap;
import io.lumine.mythic.lib.manager.StatManager;
import org.jetbrains.annotations.Nullable;

/**
 * {@code <target.stat.<stat>>} — MythicLib stat value of the scoped target entity.
 */
@MythicPlaceholder(placeholder = "target.stat", usedPlaceholderArguments = 1)
public class TargetStatPlaceholder extends EntityScopedPlaceholder<String> implements StringPlaceholder {

    public TargetStatPlaceholder(EntityScopedPlaceholderArguments arguments) {
        super(arguments);
    }

    @Nullable
    @Override
    public String applyToScope(PlaceholderContext context) {
        AbstractEntity entity = getEntity.get(context);
        if (entity == null || !entity.isPlayer()) return "0";

        var extraArgs = getPlaceholderSegmentsManager().getExtraArgs();
        String arg = extraArgs.isEmpty() ? "" : extraArgs.get(0).key();

        StatMap statMap = MMOPlayerData.get(entity.getUniqueId()).getStatMap();
        String statName = arg.toUpperCase();
        return StatManager.format(statName, statMap.getStat(statName));
    }
}
