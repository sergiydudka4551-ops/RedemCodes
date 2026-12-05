package me.server.redeemcodes;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class Messages {

    private static RedeemCodes plugin;

    public static void init(RedeemCodes p) { plugin = p; }

    private static String get(String path, String def) {
        FileConfiguration cfg = plugin.getConfig();
        String val = cfg.getString("messages." + path, def);
        return color(val);
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String prefix() {
        return get("prefix", "&8[&6Коди&8] &r");
    }

    public static String success(String code, String description) {
        return get("success", "&aКод &e{code} &aуспішно активовано! &7{desc}")
                .replace("{code}", code)
                .replace("{desc}", description.isEmpty() ? "" : "(" + description + ")");
    }

    public static String notFound() {
        return get("not-found", "&cКод не знайдено або вже недійсний.");
    }

    public static String alreadyUsed() {
        return get("already-used", "&cВи вже використовували цей код!");
    }

    public static String expired() {
        return get("expired", "&cЦей код більше не активний.");
    }

    public static String disabled() {
        return get("disabled", "&cЦей код відключений.");
    }

    public static String noPermission() {
        return get("no-permission", "&cНемає прав!");
    }

    public static String playerOnly() {
        return get("player-only", "&cТільки для гравців!");
    }

    public static String codeCreated(String code) {
        return get("code-created", "&aКод &e{code} &aстворено!")
                .replace("{code}", code);
    }

    public static String codeDeleted(String code) {
        return get("code-deleted", "&cКод &e{code} &cвидалено.")
                .replace("{code}", code);
    }

    public static String codeNotExist() {
        return get("code-not-exist", "&cКод не існує.");
    }

    public static String reloaded() {
        return get("reloaded", "&aПлагін перезавантажено!");
    }
}
