package me.server.redeemcodes;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RedeemAdminTabCompleter implements TabCompleter {

    private final RedeemCodes plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "create", "generate", "delete", "list", "info", "toggle", "reset", "reload"
    );
    private static final List<String> NEED_CODE = Arrays.asList("delete", "info", "toggle", "reset");

    public RedeemAdminTabCompleter(RedeemCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("redeemcodes.admin")) return new ArrayList<>();

        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }

        if (args.length == 2 && NEED_CODE.contains(args[0].toLowerCase())) {
            return filter(new ArrayList<>(plugin.getCodeManager().getAllCodes().keySet()), args[1]);
        }

        return new ArrayList<>();
    }

    private List<String> filter(List<String> list, String input) {
        List<String> result = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase().startsWith(input.toLowerCase())) result.add(s);
        }
        return result;
    }
}
