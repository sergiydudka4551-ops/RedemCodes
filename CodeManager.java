package me.server.redeemcodes;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CodeManager {

    private final RedeemCodes plugin;
    private final Map<String, RedeemCode> codes = new LinkedHashMap<>();
    private File codesFile;
    private FileConfiguration codesConfig;

    public CodeManager(RedeemCodes plugin) {
        this.plugin = plugin;
    }

    public void load() {
        codesFile = new File(plugin.getDataFolder(), "codes.yml");
        if (!codesFile.exists()) {
            try { codesFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        codesConfig = YamlConfiguration.loadConfiguration(codesFile);

        codes.clear();
        ConfigurationSection section = codesConfig.getConfigurationSection("codes");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection cs = section.getConfigurationSection(key);
            if (cs == null) continue;

            List<String> commands = cs.getStringList("commands");
            int maxUses = cs.getInt("max-uses", -1);
            int usedCount = cs.getInt("used-count", 0);
            boolean enabled = cs.getBoolean("enabled", true);
            String description = cs.getString("description", "");

            Set<UUID> usedBy = new HashSet<>();
            for (String uuidStr : cs.getStringList("used-by")) {
                try { usedBy.add(UUID.fromString(uuidStr)); } catch (Exception ignored) {}
            }

            codes.put(key.toUpperCase(), new RedeemCode(key.toUpperCase(), commands, maxUses,
                    usedCount, enabled, description, usedBy));
        }
        plugin.getLogger().info("Завантажено " + codes.size() + " кодів.");
    }

    public void save() {
        codesConfig.set("codes", null);
        for (Map.Entry<String, RedeemCode> entry : codes.entrySet()) {
            RedeemCode rc = entry.getValue();
            String path = "codes." + rc.getCode();
            codesConfig.set(path + ".commands", rc.getCommands());
            codesConfig.set(path + ".max-uses", rc.getMaxUses());
            codesConfig.set(path + ".used-count", rc.getUsedCount());
            codesConfig.set(path + ".enabled", rc.isEnabled());
            codesConfig.set(path + ".description", rc.getDescription());
            List<String> usedByList = new ArrayList<>();
            for (UUID uuid : rc.getUsedBy()) usedByList.add(uuid.toString());
            codesConfig.set(path + ".used-by", usedByList);
        }
        try { codesConfig.save(codesFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public void addCode(RedeemCode code) {
        codes.put(code.getCode().toUpperCase(), code);
        save();
    }

    public boolean removeCode(String code) {
        boolean removed = codes.remove(code.toUpperCase()) != null;
        if (removed) save();
        return removed;
    }

    public RedeemCode getCode(String code) {
        return codes.get(code.toUpperCase());
    }

    public Map<String, RedeemCode> getAllCodes() {
        return Collections.unmodifiableMap(codes);
    }

    public void reload() {
        load();
    }
}
