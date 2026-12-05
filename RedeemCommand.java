package me.server.redeemcodes;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RedeemCommand implements CommandExecutor {

    private final RedeemCodes plugin;

    public RedeemCommand(RedeemCodes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = Messages.prefix();

        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix + Messages.playerOnly());
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(prefix + Messages.color("&eВикористання: &f/redeem <код>"));
            return true;
        }

        String codeStr = args[0].toUpperCase();
        RedeemCode code = plugin.getCodeManager().getCode(codeStr);

        if (code == null) {
            player.sendMessage(prefix + Messages.notFound());
            return true;
        }

        if (!code.isEnabled()) {
            player.sendMessage(prefix + Messages.disabled());
            return true;
        }

        if (code.isExpired()) {
            player.sendMessage(prefix + Messages.expired());
            return true;
        }

        if (code.getUsedBy().contains(player.getUniqueId())) {
            player.sendMessage(prefix + Messages.alreadyUsed());
            return true;
        }

        // Activate!
        code.use(player.getUniqueId());
        plugin.getCodeManager().save();

        for (String cmd : code.getCommands()) {
            String finalCmd = cmd
                    .replace("%player%", player.getName())
                    .replace("{player}", player.getName());
            plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), finalCmd);
        }

        player.sendMessage(prefix + Messages.success(codeStr, code.getDescription()));

        // Log
        plugin.getLogger().info(player.getName() + " активував код: " + codeStr);
        return true;
    }
}
