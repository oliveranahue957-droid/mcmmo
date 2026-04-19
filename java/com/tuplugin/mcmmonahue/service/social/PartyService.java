package com.tuplugin.mcmmonahue.service.social;

import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PartyService {
    private final JavaPlugin plugin;
    private final File storageFile;
    private final Map<UUID, Party> partiesByOwner = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> memberToOwner = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> invites = new ConcurrentHashMap<>();

    public PartyService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.storageFile = new File(plugin.getDataFolder(), "parties.yml");
        load();
    }

    public boolean createParty(Player owner) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            owner.sendMessage(Text.color("&cEl sistema de party esta desactivado."));
            return false;
        }
        if (memberToOwner.containsKey(owner.getUniqueId())) {
            owner.sendMessage(Text.color("&cYa estas en una party."));
            return false;
        }

        Party party = new Party(owner.getUniqueId());
        party.members().add(owner.getUniqueId());
        partiesByOwner.put(owner.getUniqueId(), party);
        memberToOwner.put(owner.getUniqueId(), owner.getUniqueId());
        save();
        owner.sendMessage(Text.color("&aParty creada."));
        return true;
    }

    public boolean invite(Player owner, Player target) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            owner.sendMessage(Text.color("&cEl sistema de party esta desactivado."));
            return false;
        }
        Party party = getParty(owner.getUniqueId());
        if (party == null || !party.owner().equals(owner.getUniqueId())) {
            owner.sendMessage(Text.color("&cDebes ser lider de una party."));
            return false;
        }
        if (memberToOwner.containsKey(target.getUniqueId())) {
            owner.sendMessage(Text.color("&cEse jugador ya esta en una party."));
            return false;
        }
        invites.put(target.getUniqueId(), owner.getUniqueId());
        save();
        owner.sendMessage(Text.color("&aInvitacion enviada a &e" + target.getName() + "&a."));
        target.sendMessage(Text.color("&6[Party] &e" + owner.getName() + " &ate invito. Usa &e/party join " + owner.getName()));
        return true;
    }

    public boolean join(Player player, Player owner) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            player.sendMessage(Text.color("&cEl sistema de party esta desactivado."));
            return false;
        }
        UUID invitedBy = invites.get(player.getUniqueId());
        if (invitedBy == null || !invitedBy.equals(owner.getUniqueId())) {
            player.sendMessage(Text.color("&cNo tienes invitacion de ese lider."));
            return false;
        }
        Party party = getParty(owner.getUniqueId());
        if (party == null) {
            player.sendMessage(Text.color("&cEsa party ya no existe."));
            return false;
        }
        if (memberToOwner.containsKey(player.getUniqueId())) {
            player.sendMessage(Text.color("&cYa estas en una party."));
            return false;
        }

        party.members().add(player.getUniqueId());
        memberToOwner.put(player.getUniqueId(), party.owner());
        invites.remove(player.getUniqueId());
        save();
        broadcast(party, "&6[Party] &e" + player.getName() + " &ase unio a la party.");
        return true;
    }

    public boolean leave(Player player) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            player.sendMessage(Text.color("&cEl sistema de party esta desactivado."));
            return false;
        }
        Party party = getParty(player.getUniqueId());
        if (party == null) {
            player.sendMessage(Text.color("&cNo estas en una party."));
            return false;
        }

        UUID ownerId = party.owner();
        party.members().remove(player.getUniqueId());
        memberToOwner.remove(player.getUniqueId());

        if (ownerId.equals(player.getUniqueId())) {
            disband(party, "&cLa party fue disuelta por su lider.");
            return true;
        }

        save();
        broadcast(party, "&e" + player.getName() + " &asalio de la party.");
        return true;
    }

    public double getXpBonus(Player player) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            return 1D;
        }
        Party party = getParty(player.getUniqueId());
        if (party == null) {
            return 1D;
        }

        long nearbyOnlineMembers = party.members().stream()
                .filter(uuid -> !uuid.equals(player.getUniqueId()))
                .map(Bukkit::getPlayer)
                .filter(other -> other != null && other.isOnline() && other.getWorld().equals(player.getWorld()))
                .filter(other -> other.getLocation().distanceSquared(player.getLocation()) <= Math.pow(plugin.getConfig().getDouble("party.share-radius", 25D), 2D))
                .count();

        double perMember = plugin.getConfig().getDouble("party.xp-bonus-per-nearby-member", 0.05D);
        double maxBonus = plugin.getConfig().getDouble("party.max-xp-bonus", 0.25D);
        return 1D + Math.min(maxBonus, nearbyOnlineMembers * perMember);
    }

    public String describe(Player player) {
        if (!plugin.getConfig().getBoolean("party.enabled", true)) {
            return Text.color("&7El sistema de party esta desactivado.");
        }
        Party party = getParty(player.getUniqueId());
        if (party == null) {
            return Text.color("&7No estas en una party.");
        }

        List<String> names = new ArrayList<>();
        for (UUID uuid : party.members()) {
            Player online = Bukkit.getPlayer(uuid);
            names.add(online != null ? online.getName() : uuid.toString().substring(0, 8));
        }
        names.sort(Comparator.naturalOrder());
        Player leader = Bukkit.getPlayer(party.owner());
        String leaderName = leader != null ? leader.getName() : "Desconocido";
        return Text.color("&6Leader: &e" + leaderName + " &8| &7Miembros: &f" + String.join(", ", names));
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        int index = 0;
        for (Party party : partiesByOwner.values()) {
            String base = "parties." + index++;
            yaml.set(base + ".owner", party.owner().toString());
            List<String> members = party.members().stream().map(UUID::toString).toList();
            yaml.set(base + ".members", members);
        }
        for (Map.Entry<UUID, UUID> entry : invites.entrySet()) {
            yaml.set("invites." + entry.getKey(), entry.getValue().toString());
        }

        try {
            yaml.save(storageFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("No se pudo guardar parties.yml: " + exception.getMessage());
        }
    }

    public void load() {
        partiesByOwner.clear();
        memberToOwner.clear();
        invites.clear();
        if (!storageFile.exists()) {
            return;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(storageFile);
        ConfigurationSection partiesSection = yaml.getConfigurationSection("parties");
        if (partiesSection != null) {
            for (String key : partiesSection.getKeys(false)) {
                String ownerRaw = yaml.getString("parties." + key + ".owner");
                if (ownerRaw == null) {
                    continue;
                }
                try {
                    UUID owner = UUID.fromString(ownerRaw);
                    Party party = new Party(owner);
                    List<String> members = yaml.getStringList("parties." + key + ".members");
                    for (String member : members) {
                        UUID memberUuid = UUID.fromString(member);
                        party.members().add(memberUuid);
                        memberToOwner.put(memberUuid, owner);
                    }
                    partiesByOwner.put(owner, party);
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Party invalida ignorada en parties.yml");
                }
            }
        }

        ConfigurationSection invitesSection = yaml.getConfigurationSection("invites");
        if (invitesSection != null) {
            for (String target : invitesSection.getKeys(false)) {
                try {
                    invites.put(UUID.fromString(target), UUID.fromString(invitesSection.getString(target)));
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Invitacion invalida ignorada en parties.yml");
                }
            }
        }
    }

    private Party getParty(UUID member) {
        UUID owner = memberToOwner.get(member);
        return owner == null ? null : partiesByOwner.get(owner);
    }

    private void disband(Party party, String message) {
        for (UUID uuid : party.members()) {
            memberToOwner.remove(uuid);
            Player online = Bukkit.getPlayer(uuid);
            if (online != null) {
                online.sendMessage(Text.color("&6[Party] " + message));
            }
        }
        partiesByOwner.remove(party.owner());
        save();
    }

    private void broadcast(Party party, String message) {
        for (UUID uuid : party.members()) {
            Player online = Bukkit.getPlayer(uuid);
            if (online != null) {
                online.sendMessage(Text.color(message));
            }
        }
    }

    private record Party(UUID owner, Set<UUID> members) {
        private Party(UUID owner) {
            this(owner, ConcurrentHashMap.newKeySet());
        }
    }
}
