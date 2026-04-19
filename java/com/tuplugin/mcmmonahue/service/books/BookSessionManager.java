package com.tuplugin.mcmmonahue.service.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BookSessionManager {

    // =========================
    // 📦 SESSION DATA (FULL)
    // =========================
    public static class Session {

        private AbilityType ability;
        private BookRarity rarity;
        private int chance;

        private ItemStack book;
        private ItemStack targetItem;

        public AbilityType getAbility() { return ability; }
        public BookRarity getRarity() { return rarity; }
        public int getChance() { return chance; }
        public ItemStack getBook() { return book; }
        public ItemStack getTargetItem() { return targetItem; }

        private void setAbility(AbilityType ability) { this.ability = ability; }
        private void setRarity(BookRarity rarity) { this.rarity = rarity; }
        private void setChance(int chance) { this.chance = chance; }
        private void setBook(ItemStack book) { this.book = book; }
        private void setTargetItem(ItemStack targetItem) { this.targetItem = targetItem; }
    }

    private final Map<UUID, Session> sessions = new HashMap<>();

    // =========================
    // 🚀 START SESSION
    // =========================
    public void start(UUID uuid,
                      AbilityType ability,
                      ItemStack book,
                      ItemStack targetItem,
                      int chance) {

        Session s = new Session();
        s.setAbility(ability);
        s.setBook(book);
        s.setTargetItem(targetItem);
        s.setChance(chance);

        sessions.put(uuid, s);
    }

    // =========================
    // 🎯 UPDATE RARITY
    // =========================
    public void setRarity(UUID uuid, BookRarity rarity) {
        Session s = sessions.get(uuid);
        if (s != null) s.setRarity(rarity);
    }

    // =========================
    // 📦 GET SESSION
    // =========================
    public Session get(UUID uuid) {
        return sessions.get(uuid);
    }

    // =========================
    // ❌ CLEAR
    // =========================
    public void clear(UUID uuid) {
        sessions.remove(uuid);
    }

    public void remove(UUID uuid) {
        sessions.remove(uuid);
    }
}