package me.server.redeemcodes;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class RedeemAdminCommand implements CommandExecutor {

    private final RedeemCodes plugin;

    public RedeemAdminCommand(RedeemCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = Messages.prefix();

        if (!sender.hasPermission("redeemcodes.admin")) {
            sender.sendMessage(prefix + Messages.noPermission());
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            // /ra create <code> <max-uses|-1> <description...> cmd: <command1> | <command2>
            case "create": {
                if (args.length < 2) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra create <код> [макс-використань] [опис] cmd: <команда1> | <команда2>"));
                    sender.sendMessage(prefix + Messages.color("&7Приклад: &f/ra create VIP2024 1 VIP на 30 днів cmd: lp user %player% parent set vip | give %player% diamond 5"));
                    return true;
                }

                String code = args[1].toUpperCase();

                if (plugin.getCodeManager().getCode(code) != null) {
                    sender.sendMessage(prefix + Messages.color("&cКод &e" + code + " &cвже існує!"));
                    return true;
                }

                // Parse the full string after code
                String remaining = String.join(" ", Arrays.copyOfRange(args, 2, args.length));

                // Split by "cmd:"
                String[] parts = remaining.split("(?i)cmd:", 2);
                String descPart = parts[0].trim();

                // Parse max-uses from start of desc
                int maxUses = -1;
                String description = descPart;
                if (!descPart.isEmpty()) {
                    String[] descWords = descPart.split(" ", 2);
                    try {
                        maxUses = Integer.parseInt(descWords[0]);
                        description = descWords.length > 1 ? descWords[1].trim() : "";
                    } catch (NumberFormatException ignored) {
                        // first word isn't a number, treat all as description
                    }
                }

                List<String> commands = new ArrayList<>();
                if (parts.length > 1 && !parts[1].trim().isEmpty()) {
                    for (String cmd : parts[1].split("\\|")) {
                        String trimmed = cmd.trim();
                        if (!trimmed.isEmpty()) commands.add(trimmed);
                    }
                }

                if (commands.isEmpty()) {
                    sender.sendMessage(prefix + Messages.color("&cВкажіть хоча б одну команду після &ecmd:"));
                    return true;
                }

                RedeemCode rc = new RedeemCode(code, commands, maxUses, description);
                plugin.getCodeManager().addCode(rc);

                sender.sendMessage(prefix + Messages.codeCreated(code));
                sender.sendMessage(Messages.color("  &7Опис: &f" + (description.isEmpty() ? "-" : description)));
                sender.sendMessage(Messages.color("  &7Макс використань: &f" + (maxUses == -1 ? "∞" : maxUses)));
                sender.sendMessage(Messages.color("  &7Команди (" + commands.size() + "):"));
                for (String cmd : commands) sender.sendMessage(Messages.color("    &8- &f" + cmd));
                return true;
            }

            // /ra delete <code>
            case "delete":
            case "remove": {
                if (args.length < 2) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra delete <код>"));
                    return true;
                }
                String code = args[1].toUpperCase();
                if (plugin.getCodeManager().removeCode(code)) {
                    sender.sendMessage(prefix + Messages.codeDeleted(code));
                } else {
                    sender.sendMessage(prefix + Messages.codeNotExist());
                }
                return true;
            }

            // /ra list [page]
            case "list": {
                Map<String, RedeemCode> all = plugin.getCodeManager().getAllCodes();
                if (all.isEmpty()) {
                    sender.sendMessage(prefix + Messages.color("&7Немає жодного коду."));
                    return true;
                }

                int page = 1;
                if (args.length >= 2) {
                    try { page = Integer.parseInt(args[1]); } catch (Exception ignored) {}
                }

                List<RedeemCode> list = new ArrayList<>(all.values());
                int perPage = 8;
                int maxPage = (int) Math.ceil(list.size() / (double) perPage);
                if (page < 1) page = 1;
                if (page > maxPage) page = maxPage;

                sender.sendMessage(Messages.color("&8&m          &r &6Список кодів &7(" + page + "/" + maxPage + ") &8&m          "));
                int start = (page - 1) * perPage;
                int end = Math.min(start + perPage, list.size());
                for (int i = start; i < end; i++) {
                    RedeemCode rc = list.get(i);
                    String status = rc.isEnabled() ? (rc.isExpired() ? "&7[ВИЧЕРПАНО]" : "&a[АКТИВНИЙ]") : "&c[ВИМКНЕНО]";
                    sender.sendMessage(Messages.color(
                            "  &e" + rc.getCode() + " " + status + " &7| " +
                                    rc.getUsesDisplay() + " використань" +
                                    (rc.getDescription().isEmpty() ? "" : " | " + rc.getDescription())
                    ));
                }
                sender.sendMessage(Messages.color("&8&m                                          "));
                return true;
            }

            // /ra info <code>
            case "info": {
                if (args.length < 2) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra info <код>"));
                    return true;
                }
                RedeemCode rc = plugin.getCodeManager().getCode(args[1].toUpperCase());
                if (rc == null) {
                    sender.sendMessage(prefix + Messages.codeNotExist());
                    return true;
                }
                sender.sendMessage(Messages.color("&8&m          &r &6Інфо: &e" + rc.getCode() + " &8&m          "));
                sender.sendMessage(Messages.color("  &7Статус: " + (rc.isEnabled() ? "&aАктивний" : "&cВимкнено")));
                sender.sendMessage(Messages.color("  &7Опис: &f" + (rc.getDescription().isEmpty() ? "-" : rc.getDescription())));
                sender.sendMessage(Messages.color("  &7Використань: &f" + rc.getUsesDisplay()));
                sender.sendMessage(Messages.color("  &7Хто використав: &f" + rc.getUsedBy().size() + " гравців"));
                sender.sendMessage(Messages.color("  &7Команди:"));
                for (String cmd : rc.getCommands()) sender.sendMessage(Messages.color("    &8- &f" + cmd));
                sender.sendMessage(Messages.color("&8&m                                          "));
                return true;
            }

            // /ra toggle <code>
            case "toggle": {
                if (args.length < 2) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra toggle <код>"));
                    return true;
                }
                RedeemCode rc = plugin.getCodeManager().getCode(args[1].toUpperCase());
                if (rc == null) { sender.sendMessage(prefix + Messages.codeNotExist()); return true; }
                rc.setEnabled(!rc.isEnabled());
                plugin.getCodeManager().save();
                sender.sendMessage(prefix + Messages.color("Код &e" + rc.getCode() + (rc.isEnabled() ? " &aввімкнено." : " &cвимкнено.")));
                return true;
            }

            // /ra reset <code>
            case "reset": {
                if (args.length < 2) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra reset <код>"));
                    return true;
                }
                RedeemCode rc = plugin.getCodeManager().getCode(args[1].toUpperCase());
                if (rc == null) { sender.sendMessage(prefix + Messages.codeNotExist()); return true; }
                rc.getUsedBy().clear();
                // Reset usedCount via reflection workaround — use new object
                RedeemCode fresh = new RedeemCode(rc.getCode(), rc.getCommands(), rc.getMaxUses(), rc.getDescription());
                fresh.setEnabled(rc.isEnabled());
                plugin.getCodeManager().addCode(fresh);
                sender.sendMessage(prefix + Messages.color("Код &e" + rc.getCode() + " &aскинуто."));
                return true;
            }

            // /ra generate <prefix> <count> <max-uses> [description] cmd: <commands>
            case "generate": {
                if (args.length < 4) {
                    sender.sendMessage(prefix + Messages.color("&eВикористання: &f/ra generate <префікс> <кількість> <макс-використань> [опис] cmd: <команди>"));
                    sender.sendMessage(prefix + Messages.color("&7Приклад: &f/ra generate VIP 10 1 VIP ранг cmd: lp user %player% parent set vip"));
                    return true;
                }
                String codePrefix = args[1].toUpperCase();
                int count;
                int maxUses;
                try {
                    count = Integer.parseInt(args[2]);
                    maxUses = Integer.parseInt(args[3]);
                } catch (NumberFormatException e) {
                    sender.sendMessage(prefix + Messages.color("&cНеправильні числа!"));
                    return true;
                }

                String remaining = String.join(" ", Arrays.copyOfRange(args, 4, args.length));
                String[] parts = remaining.split("(?i)cmd:", 2);
                String description = parts[0].trim();
                List<String> commands = new ArrayList<>();
                if (parts.length > 1) {
                    for (String cmd : parts[1].split("\\|")) {
                        String t = cmd.trim();
                        if (!t.isEmpty()) commands.add(t);
                    }
                }

                if (commands.isEmpty()) {
                    sender.sendMessage(prefix + Messages.color("&cВкажіть команди після &ecmd:"));
                    return true;
                }

                sender.sendMessage(prefix + Messages.color("&aГенерую &e" + count + " &aкодів..."));
                for (int i = 0; i < count; i++) {
                    String generated = codePrefix + "-" + randomString(8);
                    while (plugin.getCodeManager().getCode(generated) != null) {
                        generated = codePrefix + "-" + randomString(8);
                    }
                    plugin.getCodeManager().addCode(new RedeemCode(generated, commands, maxUses, description));
                    sender.sendMessage(Messages.color("  &8- &e" + generated));
                }
                sender.sendMessage(prefix + Messages.color("&aГотово! Збережено " + count + " кодів."));
                return true;
            }

            // /ra reload
            case "reload": {
                plugin.reloadConfig();
                plugin.getCodeManager().reload();
                sender.sendMessage(prefix + Messages.reloaded());
                return true;
            }

            default:
                sendHelp(sender);
        }
        return true;
    }

    private String randomString(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Messages.color("&8&m          &r &6RedeemCodes &7— Довідка &8&m          "));
        sender.sendMessage(Messages.color("  &e/ra create &f<код> [кіл-ть] [опис] cmd: <команди>"));
        sender.sendMessage(Messages.color("  &e/ra generate &f<префікс> <к-ть> <макс> [опис] cmd: <cmds>"));
        sender.sendMessage(Messages.color("  &e/ra delete &f<код>"));
        sender.sendMessage(Messages.color("  &e/ra list &f[сторінка]"));
        sender.sendMessage(Messages.color("  &e/ra info &f<код>"));
        sender.sendMessage(Messages.color("  &e/ra toggle &f<код> &7— ввімк/вимк"));
        sender.sendMessage(Messages.color("  &e/ra reset &f<код> &7— скинути використання"));
        sender.sendMessage(Messages.color("  &e/ra reload &7— перезавантажити"));
        sender.sendMessage(Messages.color("&8&m                                          "));
        sender.sendMessage(Messages.color("  &7Плейсхолдер у командах: &f%player%"));
        sender.sendMessage(Messages.color("  &7Розділювач команд: &f|"));
    }
}
