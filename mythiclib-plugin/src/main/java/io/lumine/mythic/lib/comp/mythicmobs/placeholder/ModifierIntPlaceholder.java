package io.lumine.mythic.lib.comp.mythicmobs.placeholder;

import io.lumine.mythic.core.skills.placeholders.PlaceholderContext;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholder;
import io.lumine.mythic.core.skills.placeholders.types.GenericPlaceholderTypes.StringPlaceholder;
import io.lumine.mythic.core.skills.variables.Variable;
import io.lumine.mythic.core.utils.annotations.MythicPlaceholder;
import io.lumine.mythic.lib.skill.result.MythicMobsSkillResult;
import org.jetbrains.annotations.Nullable;

/**
 * {@code <modifier.int.<param>>} — MythicLib skill parameter cast to int.
 */
@MythicPlaceholder(placeholder = "modifier.int", usedPlaceholderArguments = 1)
public class ModifierIntPlaceholder extends GenericPlaceholder<String> implements StringPlaceholder {

    public ModifierIntPlaceholder(GenericPlaceholderArguments arguments) {
        super(arguments);
    }

    @Nullable
    @Override
    public String applyWithMetaKeywords(PlaceholderContext context) {
        if (context.getSkillMetadata().isEmpty()) return null;

        Variable variable = context.getSkillMetadata().get().getVariables().get(MythicMobsSkillResult.MMO_SKILLMETADATA_TAG);
        if (variable == null) return null;

        var mmoMetadata = (io.lumine.mythic.lib.skill.SkillMetadata) variable.get();
        var extraArgs = getPlaceholderSegmentsManager().getExtraArgs();
        String arg = extraArgs.isEmpty() ? "" : extraArgs.get(0).key();
        return String.valueOf((int) mmoMetadata.getParameter(arg));
    }
}
