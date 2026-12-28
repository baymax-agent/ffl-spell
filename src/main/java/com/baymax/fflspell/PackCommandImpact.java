package com.baymax.fflspell;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_power.api.SpellPower;
import org.jetbrains.annotations.Nullable;

public final class PackCommandImpact {
    public static final ResourceLocation SPELL_ID =
            ResourceLocation.fromNamespaceAndPath(FflSpellMod.MOD_ID, "pack_command");
    public static final TagKey<Item> COMMAND_WEAPONS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(FflSpellMod.MOD_ID, "command_weapons"));

    /** Dogs within this radius of the caster answer the call. */
    private static final double DOG_RANGE = 32.0;

    /** Commanded dogs gain Movement Speed II (+40%) for 10 seconds. */
    private static final int COMMAND_SPEED_DURATION_TICKS = 10 * 20;
    private static final int COMMAND_SPEED_AMPLIFIER = 1;

    private PackCommandImpact() {
    }

    @Nullable
    public static SpellCast.Attempt onCastingAttempt(SpellEvents.CastingAttemptEvent.Args args) {
        boolean isPackCommand = args.spell().unwrapKey()
                .map(key -> key.location().equals(SPELL_ID))
                .orElse(false);
        if (!isPackCommand) {
            return null;
        }
        Player caster = args.caster();
        if (isHoldingWeapon(caster)) {
            return null;
        }
        return SpellCast.Attempt.none();
    }

    private static boolean isHoldingWeapon(Player player) {
        return isWeapon(player.getMainHandItem()) || isWeapon(player.getOffhandItem());
    }

    private static boolean isWeapon(ItemStack stack) {
        return !stack.isEmpty() && stack.is(COMMAND_WEAPONS);
    }

    public static SpellHandlers.ImpactResult onSpellImpact(
            Holder<Spell> spellEntry,
            SpellPower.Result spellPower,
            LivingEntity caster,
            @Nullable Entity target,
            SpellExecution.ImpactContext context
    ) {
        if (caster.level().isClientSide() || !(caster instanceof Player player)) {
            return new SpellHandlers.ImpactResult(false, false);
        }
        if (!(target instanceof LivingEntity targetLiving)
                || !targetLiving.isAlive()
                || targetLiving == player
                || !(targetLiving instanceof Mob)) {
            return new SpellHandlers.ImpactResult(false, false);
        }
        if (targetLiving instanceof TamableAnimal tame && tame.isOwnedBy(player)) {
            return new SpellHandlers.ImpactResult(false, false);
        }

        var dogs = player.level().getEntitiesOfClass(
                Wolf.class,
                player.getBoundingBox().inflate(DOG_RANGE),
                wolf -> wolf.isAlive()
                        && wolf.isOwnedBy(player)
                        // Companion-mode Friends For Life dogs are invulnerable and
                        // cannot attack; leave them out of the pack.
                        && !wolf.isInvulnerable()
        );
        if (dogs.isEmpty()) {
            return new SpellHandlers.ImpactResult(false, false);
        }

        for (Wolf dog : dogs) {
            dog.setOrderedToSit(false);
            dog.setTarget(targetLiving);
            dog.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SPEED,
                    COMMAND_SPEED_DURATION_TICKS,
                    COMMAND_SPEED_AMPLIFIER,
                    false,
                    false,
                    true
            ));
        }
        return new SpellHandlers.ImpactResult(true, false);
    }
}
