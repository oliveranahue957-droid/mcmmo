package com.tuplugin.mcmmonahue.service.ui;

import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.service.social.PartyService;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class GuiService {

    private final SkillManager skillManager;
    private final PartyService partyService;
    private final JavaPlugin plugin;

    private final NamespacedKey GUI_KEY;

    public GuiService(SkillManager skillManager, PartyService partyService, JavaPlugin plugin) {
        this.skillManager = skillManager;
        this.partyService = partyService;
        this.plugin = plugin;
        this.GUI_KEY = new NamespacedKey(plugin, "gui_id");
    }

    // =========================
    // 🧠 MARK GUI (ID SYSTEM)
    // =========================
    private void markGui(Inventory inv, String id) {

        ItemStack marker = new ItemStack(Material.BARRIER);
        ItemMeta meta = marker.getItemMeta();

        meta.getPersistentDataContainer().set(
                GUI_KEY,
                PersistentDataType.STRING,
                id
        );

        marker.setItemMeta(meta);
        inv.setItem(0, marker);
    }

    private String getGuiId(InventoryView view) {

        if (view == null) return "";

        ItemStack item = view.getTopInventory().getItem(0);
        if (item == null || !item.hasItemMeta()) return "";

        return item.getItemMeta()
                .getPersistentDataContainer()
                .getOrDefault(
                        GUI_KEY,
                        PersistentDataType.STRING,
                        ""
                );
    }

    // =========================
    // 🧠 SKILLS GUI
    // =========================
    public void openSkills(Player player) {

        Inventory inventory = Bukkit.createInventory(null, 36, "§8Skills");

        markGui(inventory, "skills");

        inventory.setItem(4, createItem(Material.NETHER_STAR, "Resumen",
                "&7Poder: &e" + NumberFormatter.format(skillManager.getPowerLevel(player))));

        int slot = 10;

        for (SkillType skillType : List.of(
                SkillType.MINERIA,
                SkillType.TALA,
                SkillType.EXCAVACION,
                SkillType.HERBORISTERIA,
                SkillType.ESPADAS,
                SkillType.HACHAS,
                SkillType.ARQUERIA,
                SkillType.ACROBACIA,
                SkillType.PESCA
        )) {

            inventory.setItem(slot, createItem(
                    getSkillIcon(skillType),
                    skillType.getDisplayName(),
                    "&7Nivel: &f" + NumberFormatter.format(skillManager.getLevel(player, skillType))
            ));

            slot++;

            if (slot == 17) {
                slot = 19;
            }
        }

        // =========================
        // 💀 ABILITIES SECTION
        // =========================
        int abilitySlot = 28;

        for (AbilityType ability : AbilityType.values()) {

            inventory.setItem(abilitySlot, createItem(
                    Material.BLAZE_POWDER,
                    ability.getDisplayName(),
                    "&7Habilidad especial"
            ));

            abilitySlot++;

            if (abilitySlot == 34) break;
        }

        player.openInventory(inventory);
    }

    // =========================
    // 🧠 PARTY GUI
    // =========================
    public void openParty(Player player) {

        Inventory inventory = Bukkit.createInventory(null, 27, "§8Party");

        markGui(inventory, "party");

        inventory.setItem(11, createItem(
                Material.PLAYER_HEAD,
                "Información",
                partyService.describe(player)
        ));

        inventory.setItem(13, createItem(
                Material.EMERALD,
                "Bonus XP",
                "&a+" + NumberFormatter.format((partyService.getXpBonus(player) - 1D) * 100D) + "%"
        ));

        inventory.setItem(15, createItem(
                Material.BARRIER,
                "Salir",
                "&7Usa /party leave"
        ));

        player.openInventory(inventory);
    }

    // =========================
    // 🧠 CHECKS (PRO SYSTEM)
    // =========================
    public boolean isManagedTitle(String title) {
        return false; // ❌ YA NO SE USA
    }

    public boolean isSkillsGui(InventoryView view) {
        return "skills".equals(getGuiId(view));
    }

    public boolean isPartyGui(InventoryView view) {
        return "party".equals(getGuiId(view));
    }

    // =========================
    // 🧠 ITEM CREATION
    // =========================
    private ItemStack createItem(Material material, String name, String loreLine) {

        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§e" + name);
            meta.setLore(List.of(Text.color(loreLine)));
            itemStack.setItemMeta(meta);
        }

        return itemStack;
    }

    // =========================
    // 🧠 SKILL ICONS
    // =========================
    private Material getSkillIcon(SkillType skillType) {
        return switch (skillType) {
            case MINERIA -> Material.DIAMOND_PICKAXE;
            case TALA -> Material.DIAMOND_AXE;
            case EXCAVACION -> Material.DIAMOND_SHOVEL;
            case HERBORISTERIA -> Material.GOLDEN_HOE;
            case ESPADAS -> Material.DIAMOND_SWORD;
            case HACHAS -> Material.DIAMOND_AXE;
            case ARQUERIA -> Material.BOW;
            case ACROBACIA -> Material.FEATHER;
            case PESCA -> Material.FISHING_ROD;
        };
    }
}