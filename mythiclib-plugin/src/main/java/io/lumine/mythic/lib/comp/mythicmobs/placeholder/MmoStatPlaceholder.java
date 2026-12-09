package io.lumine.mythic.lib.comp.mythicmobs.placeholder;

import io.lumine.mythic.api.skills.SkillCaster;
import io.lumine.mythic.core.skills.placeholders.PlaceholderContext;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholder;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholderTypes.StringPlaceholder;
import io.lumine.mythic.core.skills.variables.Variable;
import io.lumine.mythic.core.utils.annotations.MythicPlaceholder;
import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.manager.StatManager;
import io.lumine.mythic.lib.player.PlayerMetadata;
import io.lumine.mythic.lib.skill.result.MythicMobsSkillResult;
import org.jetbrains.annotations.Nullable;

/**
 * {@code <mmostat.<stat>>} — MythicLib stat value of the caster.
 * Uses the stat map cached at cast time when available (see MythicMobsSkillResult).
 */
@MythicPlaceholder(placeholder = "mmostat", usedPlaceholderArguments = 1)
public class MmoStatPlaceholder extends GenericPlaceholder<String> implements StringPlaceholder {

    public MmoStatPlaceholder(GenericPlaceholderArguments arguments) {
        super(arguments);
    }

    @Nullable
    @Override
    public String applyWithMetaKeywords(PlaceholderContext context) {
        var extraArgs = getPlaceholderSegmentsManager().getExtraArgs();
        String arg = extraArgs.isEmpty() ? "" : extraArgs.get(0).key();

        if (context.getSkillMetadata().isPresent()
                && context.getSkillMetadata().get().getVariables().has(MythicMobsSkillResult.MMO_SKILLMETADATA_TAG)) {
            Variable variable = context.getSkillMetadata().get().getVariables().get(MythicMobsSkillResult.MMO_SKILLMETADATA_TAG);
            var mmoMetadata = (io.lumine.mythic.lib.skill.SkillMetadata) variable.get();
            PlayerMetadata caster = mmoMetadata.getCaster();
            String statName = arg.toUpperCase();
            return StatManager.format(statName, caster.getStat(statName));
        }

        if (context.meta() == null) return null;
        SkillCaster caster = context.meta().getCaster();
        if (caster == null || !caster.getEntity().isPlayer()) return "0";

        MMOPlayerData playerData = MMOPlayerData.get(caster.getEntity().getUniqueId());
        return MythicLib.inst().getMMOConfig().decimals.format(playerData.getStatMap().getStat(arg.toUpperCase()));
    }
}
