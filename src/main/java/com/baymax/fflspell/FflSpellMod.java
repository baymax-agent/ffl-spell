package com.baymax.fflspell;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.Mod;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.api.spell.event.SpellHandlers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(FflSpellMod.MOD_ID)
public final class FflSpellMod {
    public static final String MOD_ID = "ffl_spell";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public FflSpellMod() {
        SpellHandlers.registerCustomImpact(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "pack_command"),
                PackCommandImpact::onSpellImpact
        );
        SpellEvents.CASTING_ATTEMPT.PRE.register(PackCommandImpact::onCastingAttempt);
    }
}
