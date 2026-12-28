package com.baymax.fflspell;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.casting.SpellCaster;

/**
 * Releases a held Pack Command once its 10-second charge window has elapsed.
 * Spell Engine charge casts otherwise stay held indefinitely at full charge until the key is released.
 */
@EventBusSubscriber(modid = FflSpellMod.MOD_ID)
public final class PackCommandCastTicker {
    private PackCommandCastTicker() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            var interactor = ((SpellCaster.Player) player).getInteractor();
            var process = interactor.process();
            if (process == null || !process.id().equals(PackCommandImpact.SPELL_ID)) {
                continue;
            }
            var spell = process.spell().value();
            if (spell.active == null
                    || spell.active.cast == null
                    || spell.active.cast.type != Spell.Active.Cast.Type.CHARGE) {
                continue;
            }
            long elapsed = process.spellCastTicksSoFar(player.level().getGameTime());
            if (elapsed >= process.length()) {
                var snapshot = interactor.latestSnapshot(PackCommandImpact.SPELL_ID);
                interactor.requestEnd(
                        PackCommandImpact.SPELL_ID,
                        snapshot != null ? snapshot : SpellCast.TargetSnapshot.EMPTY
                );
            }
        }
    }
}
