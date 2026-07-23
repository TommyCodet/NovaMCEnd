package de.txmmy.novamc;

import de.txmmy.novamc.afk.AfkCommand;
import de.txmmy.novamc.afk.AfkManager;
import de.txmmy.novamc.astra.AstraCommand;
import de.txmmy.novamc.astra.AstraItems;
import de.txmmy.novamc.astra.AstraManager;
import de.txmmy.novamc.astra.AstraShop;
import de.txmmy.novamc.astra.ArmorListener;
import de.txmmy.novamc.crates.CrateCommand;
import de.txmmy.novamc.crates.CrateManager;
import de.txmmy.novamc.economy.EconomyManager;
import de.txmmy.novamc.economy.MoneyCommand;
import de.txmmy.novamc.economy.PayCommand;
import de.txmmy.novamc.economy.VaultEconomyProvider;
import de.txmmy.novamc.placeholder.NovaPlaceholderExpansion;
import de.txmmy.novamc.sell.SellGui;
import de.txmmy.novamc.shop.ShopGui;
import de.txmmy.novamc.spawners.SpawnerListener;
import de.txmmy.novamc.storage.ConfigFiles;
import de.txmmy.novamc.storage.Database;
import de.txmmy.novamc.tools.AstraPickaxeListener;

import net.milkbowl.vault.economy.Economy;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Objects;

public final class NovaMCPlugin extends JavaPlugin {

    private Database db;
    private EconomyManager economy;
    private AstraManager astra;
    private AfkManager afk;
    private ArmorListener armor;

    private String symbol;

    private NamespacedKey itemId;
    private NamespacedKey spawnerType;
    private NamespacedKey keyType;
    private NamespacedKey reward;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        copyResources();

        symbol = getConfig().getString("economy.symbol", "€");

        itemId = new NamespacedKey(this, "item_id");
        spawnerType = new NamespacedKey(this, "spawner_type");
        keyType = new NamespacedKey(this, "key_type");
        reward = new NamespacedKey(this, "crate_reward");

        try {
            db = new Database(this);
            db.open();
        } catch (Exception exception) {
            getLogger().severe(
                "SQLite konnte nicht geöffnet werden: " + exception.getMessage()
            );
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        economy = new EconomyManager(db);
        astra = new AstraManager(db);

        getServer().getServicesManager().register(
            Economy.class,
            new VaultEconomyProvider(economy, symbol),
            this,
            ServicePriority.Highest
        );

        ConfigFiles files = new ConfigFiles(this);
        AstraItems items = new AstraItems(this);

        afk = new AfkManager(this, astra, files);
        afk.start();

        armor = new ArmorListener(this);
        armor.start();

        AstraShop astraShop = new AstraShop(this, astra, items, files);
        SellGui sellGui = new SellGui(economy, files);
        ShopGui shopGui = new ShopGui(economy, files);
        CrateManager crateManager = new CrateManager(this, files);

        registerListeners(
            astraShop,
            sellGui,
            shopGui,
            crateManager,
            new SpawnerListener(this, items),
            new AstraPickaxeListener(this)
        );

        registerCommand("money", new MoneyCommand(economy, symbol));
        registerCommand("pay", new PayCommand(economy));
        registerCommand("astra", new AstraCommand(astra));
        registerCommand("afk", new AfkCommand(afk));

        registerCommand("sell", (sender, command, label, args) -> {
            if (sender instanceof Player player) {
                sellGui.open(player);
            } else {
                sender.sendMessage("Dieser Befehl kann nur von Spielern verwendet werden.");
            }
            return true;
        });

        registerCommand("shop", (sender, command, label, args) -> {
            if (sender instanceof Player player) {
                shopGui.open(player);
            } else {
                sender.sendMessage("Dieser Befehl kann nur von Spielern verwendet werden.");
            }
            return true;
        });

        registerCommand("astrashop", (sender, command, label, args) -> {
            if (sender instanceof Player player) {
                astraShop.open(player);
            } else {
                sender.sendMessage("Dieser Befehl kann nur von Spielern verwendet werden.");
            }
            return true;
        });

        CrateCommand crateCommand = new CrateCommand(crateManager);

        registerCommand("crate", crateCommand);
        registerCommand("key", crateCommand);
        registerCommand("keyall", crateCommand);

        registerCommand("crates", (sender, command, label, args) -> {
            sender.sendMessage("§dPremium, Elite und Legend Crates");
            return true;
        });

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new NovaPlaceholderExpansion(this).register();
        }

        getLogger().info("NovaMC 6.1.0 aktiviert.");
    }

    @Override
    public void onDisable() {
        if (afk != null) {
            afk.stop();
        }

        if (armor != null) {
            armor.stop();
        }

        if (db != null) {
            db.close();
        }
    }

    private void copyResources() {
        String[] resources = {
            "messages.yml",
            "economy/config.yml",
            "sell/config.yml",
            "sell/prices.yml",
            "shop/config.yml",
            "shop/building.yml",
            "shop/overworld.yml",
            "shop/nether.yml",
            "shop/end.yml",
            "astra/config.yml",
            "astra/prices.yml",
            "astra/armor.yml",
            "afk/config.yml",
            "crates/config.yml",
            "crates/premium.yml",
            "crates/elite.yml",
            "crates/legend.yml",
            "tools/astra-pickaxe.yml"
        };

        for (String resource : resources) {
            File targetFile = new File(getDataFolder(), resource);

            if (!targetFile.exists()) {
                saveResource(resource, false);
            }
        }
    }

    private void registerListeners(Listener... listeners) {
        for (Listener listener : listeners) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
    }

    private void registerCommand(String name, CommandExecutor executor) {
        Objects.requireNonNull(
            getCommand(name),
            "Befehl fehlt in plugin.yml: " + name
        ).setExecutor(executor);
    }

    public EconomyManager economy() {
        return economy;
    }

    public AstraManager astra() {
        return astra;
    }

    public AfkManager afk() {
        return afk;
    }

    public ArmorListener armor() {
        return armor;
    }

    public String symbol() {
        return symbol;
    }

    public NamespacedKey itemIdKey() {
        return itemId;
    }

    public NamespacedKey spawnerTypeKey() {
        return spawnerType;
    }

    public NamespacedKey keyTypeKey() {
        return keyType;
    }

    public NamespacedKey rewardKey() {
        return reward;
    }
}