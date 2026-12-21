package com.truong.shards;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public final class ShardCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final TruongShards plugin;
    private final ShardManager manager;

    public ShardCommand(TruongShards plugin, ShardManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    private String c() { return "<" + plugin.color() + ">"; }

    private void msg(CommandSender s, String mini) {
        s.sendMessage(MM.deserialize(c() + "<bold>[Shards]</bold> <gray>" + mini));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase(Locale.ROOT);

        if (name.equals("topshards")) {
            showTop(sender);
            return true;
        }

        if (name.equals("top")) {
            if (args.length >= 1 && args[0].equalsIgnoreCase("shards")) {
                showTop(sender);
            } else {
                msg(sender, "Dung: " + c() + "/top shards");
            }
            return true;
        }

        if (args.length == 0) {
            if (sender instanceof Player p) {
                msg(sender, "Ban co " + c() + "<bold>" + manager.get(p.getUniqueId()) + "</bold> <gray>shards.");
            } else {
                msg(sender, "Dung: /shard <give|take> <player> <amount>");
            }
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("top")) {
            showTop(sender);
            return true;
        }
        if (!sub.equals("give") && !sub.equals("take")) {
            msg(sender, "Dung: " + c() + "/shard <give|take> <player> <amount>");
            return true;
        }
        if (!sender.hasPermission("truongshards.admin")) {
            msg(sender, "<red>Ban khong co quyen dung lenh nay.");
            return true;
        }
        if (args.length < 3) {
            msg(sender, "Dung: " + c() + "/shard " + sub + " <player> <amount>");
            return true;
        }

        UUID target = manager.find(args[1]);
        if (target == null) {
            msg(sender, "<red>Khong tim thay nguoi choi '" + args[1] + "' (phai tung vao server).");
            return true;
        }

        long amount;
        try {
            amount = Long.parseLong(args[2]);
        } catch (NumberFormatException e) {
            msg(sender, "<red>So luong khong hop le.");
            return true;
        }
        if (amount <= 0) {
            msg(sender, "<red>So luong phai lon hon 0.");
            return true;
        }

        String targetName = manager.nameOf(target);
        Player online = Bukkit.getPlayer(target);

        if (sub.equals("give")) {
            if (!manager.give(target, amount)) {
                msg(sender, "<red>Vuot qua gioi han shards toi da.");
                return true;
            }
            msg(sender, "Da give " + c() + "<bold>" + amount + "</bold> <gray>shards cho <white>" + targetName
                    + "<gray>. Hien co: " + c() + manager.get(target));
            if (online != null) {
                msg(online, "Ban nhan duoc " + c() + "<bold>" + amount + "</bold> <gray>shards.");
            }
        } else {
            if (!manager.take(target, amount)) {
                msg(sender, "<red>" + targetName + " khong du shards (hien co " + manager.get(target) + ").");
                return true;
            }
            msg(sender, "Da tru " + c() + "<bold>" + amount + "</bold> <gray>shards cua <white>" + targetName
                    + "<gray>. Con lai: " + c() + manager.get(target));
            if (online != null) {
                msg(online, "Ban bi tru " + c() + "<bold>" + amount + "</bold> <gray>shards.");
            }
        }
        return true;
    }

    private void showTop(CommandSender sender) {
        int size = Math.max(1, plugin.getConfig().getInt("top-size", 10));
        List<Map.Entry<UUID, Long>> top = manager.top(size);

        if (sender instanceof Player p && dialogSupported()) {
            try {
                TopDialog.show(p, plugin, manager, top);
                return;
            } catch (Throwable t) {
                plugin.getLogger().warning("Khong mo duoc Dialog, chuyen sang chat: " + t.getMessage());
            }
        }
        sendChatTop(sender, top);
    }

    private static boolean dialogSupported() {
        try {
            Class.forName("io.papermc.paper.dialog.Dialog");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private void sendChatTop(CommandSender s, List<Map.Entry<UUID, Long>> top) {
        s.sendMessage(MM.deserialize(c() + "<bold>===== TOP SHARDS ====="));
        if (top.isEmpty()) {
            s.sendMessage(MM.deserialize("<gray>Chua co ai co shards."));
            return;
        }
        int i = 1;
        for (Map.Entry<UUID, Long> e : top) {
            s.sendMessage(MM.deserialize("<yellow>" + i + ". <white>" + manager.nameOf(e.getKey())
                    + " <dark_gray>- " + c() + "<bold>" + e.getValue() + "</bold> <gray>shards"));
            i++;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        if (name.equals("top")) {
            if (args.length == 1) out.add("shards");
        } else if (name.equals("shard")) {
            if (args.length == 1) {
                out.add("top");
                if (sender.hasPermission("truongshards.admin")) { out.add("give"); out.add("take"); }
            } else if (args.length == 2 && sender.hasPermission("truongshards.admin")) {
                for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
            } else if (args.length == 3 && sender.hasPermission("truongshards.admin")) {
                out.addAll(List.of("1", "10", "100", "1000"));
            }
        }
        String last = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}
