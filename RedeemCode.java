package me.server.redeemcodes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class RedeemCode {

    private final String code;
    private List<String> commands;
    private int maxUses;          // -1 = необмежено
    private int usedCount;
    private boolean enabled;
    private String description;
    private final Set<UUID> usedBy; // хто вже використав

    public RedeemCode(String code, List<String> commands, int maxUses, String description) {
        this.code = code;
        this.commands = new ArrayList<>(commands);
        this.maxUses = maxUses;
        this.usedCount = 0;
        this.enabled = true;
        this.description = description;
        this.usedBy = new HashSet<>();
    }

    // Full constructor for loading from file
    public RedeemCode(String code, List<String> commands, int maxUses, int usedCount,
                      boolean enabled, String description, Set<UUID> usedBy) {
        this.code = code;
        this.commands = new ArrayList<>(commands);
        this.maxUses = maxUses;
        this.usedCount = usedCount;
        this.enabled = enabled;
        this.description = description;
        this.usedBy = new HashSet<>(usedBy);
    }

    public boolean canUse(UUID uuid) {
        if (!enabled) return false;
        if (maxUses != -1 && usedCount >= maxUses) return false;
        if (usedBy.contains(uuid)) return false;
        return true;
    }

    public void use(UUID uuid) {
        usedBy.add(uuid);
        usedCount++;
    }

    public String getCode() { return code; }
    public List<String> getCommands() { return commands; }
    public int getMaxUses() { return maxUses; }
    public int getUsedCount() { return usedCount; }
    public boolean isEnabled() { return enabled; }
    public String getDescription() { return description; }
    public Set<UUID> getUsedBy() { return usedBy; }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setMaxUses(int maxUses) { this.maxUses = maxUses; }
    public void setDescription(String description) { this.description = description; }
    public void setCommands(List<String> commands) { this.commands = new ArrayList<>(commands); }

    public boolean isExpired() {
        return maxUses != -1 && usedCount >= maxUses;
    }

    public String getUsesDisplay() {
        if (maxUses == -1) return usedCount + "/∞";
        return usedCount + "/" + maxUses;
    }
}
