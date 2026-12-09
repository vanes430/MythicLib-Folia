package io.lumine.mythic.lib.comp.mythicmobs.placeholder;

import io.lumine.mythic.core.skills.placeholders.PlaceholderContext;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholder;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholderTypes.StringPlaceholder;
import io.lumine.mythic.core.utils.annotations.MythicPlaceholder;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.player.cooldown.CooldownInfo;
import io.lumine.mythic.lib.player.cooldown.CooldownMap;
import org.jetbrains.annotations.Nullable;

/**
 * {@code <cooldown.<key>>} — remaining MythicLib cooldown time in seconds.
 */
@MythicPlaceholder(placeholder = "cooldown", usedPlaceholderArguments = 1)
public class CooldownPlaceholder extends GenericPlaceholder<String> implements StringPlaceholder {

    public CooldownPlaceholder(GenericPlaceholderArguments arguments) {
        super(arguments);
    }

    @Nullable
    @Override
    public String applyWithMetaKeywords(PlaceholderContext context) {
        if (context.meta() == null || context.meta().getCaster() == null) return null;

        var extraArgs = getPlaceholderSegmentsManager().getExtraArgs();
        String arg = extraArgs.isEmpty() ? "" : extraArgs.get(0).key();

        CooldownMap cooldownMap = MMOPlayerData.get(context.meta().getCaster().getEntity().getUniqueId()).getCooldownMap();
        CooldownInfo info = cooldownMap.getInfo(arg);
        return String.valueOf(info == null ? 0 : info.getRemaining() / 1000d);
    }
}
