package com.tuplugin.mcmmonahue;

import com.tuplugin.mcmmonahue.command.admin.*;
import com.tuplugin.mcmmonahue.command.books.AbilityBookCommand;
import com.tuplugin.mcmmonahue.command.skills.*;
import com.tuplugin.mcmmonahue.command.social.PartyCommand;

import com.tuplugin.mcmmonahue.listener.books.*;
import com.tuplugin.mcmmonahue.listener.skills.*;
import com.tuplugin.mcmmonahue.listener.system.PlayerConnectionListener;
import com.tuplugin.mcmmonahue.listener.system.UtilityListener;
import com.tuplugin.mcmmonahue.listener.ui.GuiListener;

import com.tuplugin.mcmmonahue.placeholder.MCMMONahueExpansion;
import com.tuplugin.mcmmonahue.registry.AbilityRegistry;

import com.tuplugin.mcmmonahue.service.books.*;
import com.tuplugin.mcmmonahue.service.core.*;
import com.tuplugin.mcmmonahue.service.skills.*;
import com.tuplugin.mcmmonahue.service.social.*;
import com.tuplugin.mcmmonahue.service.ui.*;

import org.bukkit.command.PluginCommand;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class MCMMONahuePlugin extends JavaPlugin {

    // =========================
    // CORE
    // =========================
    private PlayerDataStore playerDataStore;
    private SkillManager skillManager;
    private AbilityManager abilityManager;
    private AbilityService abilityService;
    private RankService rankService;
    private PartyService partyService;
    private PlaceholderService placeholderService;
    private DailyMissionService dailyMissionService;

    // =========================
    // UI
    // =========================
    private GuiService guiService;
    private LeaderboardService leaderboardService;
    private ScoreboardService scoreboardService;

    // =========================
    // BOOK SYSTEM
    // =========================
    private BookService bookService;
    private BookGuiService bookGuiService;
    private BookApplyService bookApplyService;
    private BookSessionManager sessionManager;

    private BukkitTask autoSaveTask;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        // =========================
        // CORE INIT
        // =========================
        playerDataStore = new PlayerDataStore(this);
        skillManager = new SkillManager(this, playerDataStore);

        rankService = new RankService(this);
        partyService = new PartyService(this);

        abilityManager = new AbilityManager(this);
        abilityService = new AbilityService(this);

        dailyMissionService = new DailyMissionService(this, skillManager);

        // =========================
        // BOOK SYSTEM (SIN DUPLICADOS)
        // =========================
        bookService = new BookService(this);
        bookGuiService = new BookGuiService(this, bookService);
        sessionManager = new BookSessionManager();
        bookApplyService = new BookApplyService(this, abilityService);

        // =========================
        // UI / SOCIAL
        // =========================
        guiService = new GuiService(skillManager, partyService);

        leaderboardService = new LeaderboardService(this, skillManager);

        scoreboardService = new ScoreboardService(
                this,
                skillManager,
                abilityManager,
                rankService,
                partyService
        );

        placeholderService = new PlaceholderService(
                skillManager,
                abilityManager,
                rankService,
                partyService
        );

        skillManager.setPartyService(partyService);

        // =========================
        // REGISTRY
        // =========================
        AbilityRegistry.register();

        // =========================
        // LOAD DATA
        // =========================
        skillManager.loadOnlinePlayers();
        leaderboardService.refreshAndSave();

        // =========================
        // LISTENERS
        // =========================
        registerListeners();

        // =========================
        // COMMANDS
        // =========================
        registerCommands();

        scoreboardService.start();
        startAutoSave();
        registerPlaceholderExpansion();

        getLogger().info("MCMMONahue ENABLED ✔");
    }

    @Override
    public void onDisable() {

        if (skillManager != null) skillManager.saveAll();
        if (scoreboardService != null) scoreboardService.stop();
        if (autoSaveTask != null) autoSaveTask.cancel();
        if (partyService != null) partyService.save();
        if (leaderboardService != null) leaderboardService.refreshAndSave();
    }

    // =========================
    // LISTENERS
    // =========================
    private void registerListeners() {

        var pm = getServer().getPluginManager();

        // =========================
        // COMBAT / SKILLS
        // =========================
        pm.registerEvents(new CombatListener(
                skillManager,
                abilityManager,
                dailyMissionService,
                abilityService,
                this
        ), this);

        pm.registerEvents(new GatheringListener(
                skillManager,
                abilityManager,
                dailyMissionService,
                this
        ), this);

        pm.registerEvents(new RightClickAbilityListener(abilityManager, this), this);

        pm.registerEvents(new CombatAbilityListener(abilityService), this);

        // =========================
        // BOOK SYSTEM
        // =========================
        pm.registerEvents(new BookApplyListener(bookApplyService), this);

        pm.registerEvents(new BookPreviewGuiListener(
                this,
                bookApplyService,
                sessionManager
        ), this);

        pm.registerEvents(new BookGuiListener(
                bookGuiService,
                this,
                sessionManager
        ), this);

        // =========================
        // UI / SYSTEM
        // =========================
        pm.registerEvents(new GuiListener(guiService), this);

        pm.registerEvents(new PlayerConnectionListener(
                skillManager,
                scoreboardService
        ), this);

        pm.registerEvents(new UtilityListener(
                skillManager,
                dailyMissionService
        ), this);
    }

    // =========================
    // COMMANDS
    // =========================
    private void registerCommands() {

        registerCommand("mcmmo", new McMMOCommand(skillManager, abilityManager, guiService));
        registerCommand("skill", new SkillCommand(skillManager));
        registerCommand("skills", new McMMOCommand(skillManager, abilityManager, guiService));

        registerCommand("ability", new AbilityCommand(abilityManager, bookGuiService, this));

        registerCommand("party", new PartyCommand(partyService, guiService));
        registerCommand("daily", new DailyCommand(dailyMissionService));
        registerCommand("prestige", new PrestigeCommand(skillManager));
        registerCommand("mcmmoadmin", new McMMOAdminCommand(skillManager));
        registerCommand("mctop", new TopCommand(skillManager, leaderboardService));

        // BOOK COMMAND
        getCommand("abilitybook").setExecutor(
                new AbilityBookCommand(this, bookGuiService)
        );

        // ✔ FALTANTES AGREGADOS
        registerCommand("abilitygui", new AbilityGuiCommand(this, bookGuiService));
        registerCommand("abilitypreview", new AbilityPreviewCommand(this, bookGuiService));
        registerCommand("giveabilitybook", new GiveAbilityBookCommand(this, bookService));
    }

    // =========================
    // AUTO SAVE
    // =========================
    private void startAutoSave() {

        long period = Math.max(
                20L * 60L,
                getConfig().getLong("autosave.interval-ticks", 20L * 300L)
        );

        autoSaveTask = getServer().getScheduler().runTaskTimer(
                this,
                () -> {
                    skillManager.saveAll();
                    leaderboardService.refreshAndSave();
                },
                period,
                period
        );
    }

    // =========================
    // PLACEHOLDER
    // =========================
    private void registerPlaceholderExpansion() {

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new MCMMONahueExpansion(this, placeholderService).register();
        }
    }

    // =========================
    // COMMAND HELPER
    // =========================
    private void registerCommand(String name, Object executor) {

        PluginCommand command = getCommand(name);
        if (command == null) return;

        if (executor instanceof CommandExecutor ce) {
            command.setExecutor(ce);
        }

        if (executor instanceof TabCompleter tc) {
            command.setTabCompleter(tc);
        }
    }

    // =========================
    // GETTERS
    // =========================
    public BookService getBookService() {
        return bookService;
    }

    public AbilityService getAbilityService() {
        return abilityService;
    }
}