package com.tuplugin.mcmmonahue.command.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import com.tuplugin.mcmmonahue.util.item.BookUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

public class AbilityBookCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final BookGuiService guiService;

    private static final Set<String> VALID = Set.of(
            "LIFESTEAL","THOR","CRITICAL_STRIKE","BLEEDING","ARMOR_BREAK",
            "IGNITION","WIND_SLASH","EXECUTION",
            "PIERCING_ARROW","EXPLOSIVE_ARROW","SLOW_ARROW","POISON_ARROW",
            "KNOCKBACK_SHOT","FIRE_ARROW","HEADSHOT_MULTIPLIER",
            "DAMAGE_REDUCTION","REGENERATION","BLOCK_SHIELD","REFLECT_DAMAGE",
            "ICE_ARMOR","DODGE","SECOND_CHANCE",
            "SPEED_BOOST","ADRENALINE","XP_MULTIPLIER",
            "BLACK_HOLE","LIGHTNING_STORM","SOUL_DRAIN","EXPLOSIVE_STRIKE",
            "BOSS_MODE","VAMPIRIC_AURA","RAGE_MODE"
    );

    public AbilityBookCommand(JavaPlugin plugin, BookGuiService guiService) {
        this.plugin = plugin;
        this.guiService = guiService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) return true;

        // =========================
        // SIN ARGUMENTOS → ABRIR CATEGORÍAS
        // =========================
        if (args.length == 0) {
            player.sendMessage("§eUsa: /abilitybook <habilidad>");
            guiService.openCategories(player); // ✅ FIX REAL
            return true;
        }

        String abilityName = args[0].toUpperCase();

        if (!VALID.contains(abilityName)) {
            player.sendMessage("§cHabilidad inválida.");
            return true;
        }

        AbilityType ability = AbilityType.from(abilityName).orElse(null);

        if (ability == null) {
            player.sendMessage("§cHabilidad inválida.");
            return true;
        }

        // =========================
        // BLACK HOLE (CASO ESPECIAL)
        // =========================
        if (ability == AbilityType.BLACK_HOLE) {

            player.getInventory().addItem(
                    BookUtil.create(
                            plugin,
                            ability,
                            BookRarity.LEGENDARY
                    )
            );

            player.sendMessage("§6¡Libro LEGENDARIO obtenido!");
            return true;
        }

        // =========================
        // GUI CORRECTO
        // =========================
        guiService.openSkillsByCategory(player, ability.getCategory());

        player.sendMessage("§eSelecciona la habilidad en el menú.");
        return true;
    }
}