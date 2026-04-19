package com.tuplugin.mcmmonahue.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface Ability {
    void onHit(Player attacker, Player target, EntityDamageByEntityEvent event);
}