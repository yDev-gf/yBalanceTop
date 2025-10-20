 package com.whyme.ydev.balancetop;

 import org.bukkit.Bukkit;
 import org.bukkit.command.Command;
 import org.bukkit.command.CommandExecutor;
 import org.bukkit.command.CommandSender;
 import org.bukkit.command.TabCompleter;
 import org.bukkit.entity.Player;


 import java.util.*;

 public class CommandManager implements CommandExecutor, TabCompleter {

     private final Main plugin;
     private final DataManager dataManager;
     private final InvestmentManager investmentManager;
     private final EconomyManager economyManager;
     private final PlaceholderManager placeholderManager;


     public CommandManager(Main plugin, DataManager dataManager, InvestmentManager investmentManager, EconomyManager economyManager, PlaceholderManager placeholderManager) {
         this.plugin = plugin;
         this.dataManager = dataManager;
         this.investmentManager = investmentManager;
         this.economyManager = economyManager;
         this.placeholderManager = placeholderManager;
     }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "invest":
                return handleInvest(sender, args);
            case "top":
                return handleTop(sender, args);
            case "finish":
                return handleFinish(sender);
            case "reload":
                return handleReload(sender);
            default:
                sendHelp(sender);
                return true;
        }
    }

    private boolean handleInvest(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(getMessage("general.player-only"));
            return true;
        }

        if (!sender.hasPermission("ybalancetop.invest")) {
            sender.sendMessage(getMessage("general.no-permission"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(getMessage("help.invest"));
            return true;
        }

        Player player = (Player) sender;

        try {
            long amount = Long.parseLong(args[1]);

            InvestmentManager.InvestmentResult result = investmentManager.invest(player, amount);

            switch (result) {
                 case SUCCESS:
                     sender.sendMessage(getMessage("invest.success", String.valueOf(amount)));
                     break;
                case INSUFFICIENT_FUNDS:
                    sender.sendMessage(getMessage("invest.insufficient-funds"));
                    break;
                 case MIN_AMOUNT_EXCEEDED:
                     sender.sendMessage(getMessage("invest.min-amount", String.valueOf(investmentManager.getMinAmount())));
                     break;
                 case MAX_AMOUNT_EXCEEDED:
                     sender.sendMessage(getMessage("invest.max-amount", String.valueOf(investmentManager.getMaxAmount())));
                     break;
                 case COOLDOWN_ACTIVE:
                     long remaining = investmentManager.getCooldownRemaining(player.getUniqueId());
                     sender.sendMessage(getMessage("invest.cooldown", String.valueOf(remaining)));
                     break;
            }

        } catch (NumberFormatException e) {
            sender.sendMessage(getMessage("general.invalid-number"));
        }

        return true;
    }

    private boolean handleTop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ybalancetop.top")) {
            sender.sendMessage(getMessage("general.no-permission"));
            return true;
        }

        int page = 1;
        if (args.length >= 2) {
            try {
                page = Integer.parseInt(args[1]);
                if (page < 1) page = 1;
            } catch (NumberFormatException e) {
                sender.sendMessage(getMessage("general.invalid-number"));
                return true;
            }
        }

        int entriesPerPage = plugin.getConfig().getInt("top.entries-per-page", 10);
        List<Map.Entry<UUID, Long>> topInvestors = dataManager.getTopInvestors(-1);

        if (topInvestors.isEmpty()) {
            sender.sendMessage(getMessage("top.no-data"));
            return true;
        }

        int totalPages = (int) Math.ceil((double) topInvestors.size() / entriesPerPage);
        if (page > totalPages) page = totalPages;

        int startIndex = (page - 1) * entriesPerPage;
        int endIndex = Math.min(startIndex + entriesPerPage, topInvestors.size());

        sender.sendMessage(getMessage("top.header", String.valueOf(page)));

        for (int i = startIndex; i < endIndex; i++) {
            Map.Entry<UUID, Long> entry = topInvestors.get(i);
            String playerName = Bukkit.getOfflinePlayer(entry.getKey()).getName();
            if (playerName == null) playerName = "Неизвестный";

            String place = String.valueOf(i + 1);
            String rawMessage = getMessage("top.entry", place, playerName, String.valueOf(entry.getValue()));
            sender.sendMessage(applyPlaceholders(rawMessage, entry.getKey(), place, entry.getValue()));
        }

        sender.sendMessage(getMessage("top.footer", String.valueOf(page), String.valueOf(totalPages)));

        if (sender instanceof Player) {
            Player player = (Player) sender;
            int position = dataManager.getPlayerPosition(player.getUniqueId());
            long invested = dataManager.getInvestment(player.getUniqueId());

            if (invested > 0) {
                String rawMessage = getMessage("top.your-position", String.valueOf(position), String.valueOf(invested));
                sender.sendMessage(applyPlaceholders(rawMessage, player.getUniqueId(), String.valueOf(position), invested));
            }
        }

        return true;
    }

    private boolean handleFinish(CommandSender sender) {
        if (!sender.hasPermission("ybalancetop.admin.finish")) {
            sender.sendMessage(getMessage("general.no-permission"));
            return true;
        }

        List<Map.Entry<UUID, Long>> topInvestors = dataManager.getTopInvestors(-1);

        if (topInvestors.isEmpty()) {
            sender.sendMessage(getMessage("admin.finish-no-data"));
            return true;
        }

        int prizeCount = Math.min(plugin.getConfig().getInt("prizes.count", 3), topInvestors.size());

        for (int i = 0; i < prizeCount; i++) {
            Map.Entry<UUID, Long> entry = topInvestors.get(i);
            Player player = Bukkit.getPlayer(entry.getKey());

            List<String> commands = plugin.getConfig().getStringList("prizes.commands." + (i + 1));

            for (String cmd : commands) {
                String preparedCommand = cmd
                        .replace("{place}", String.valueOf(i + 1))
                        .replace("{invested}", String.valueOf(entry.getValue()));

                String dispatchedCommand = applyPlaceholders(preparedCommand, entry.getKey(), String.valueOf(i + 1), entry.getValue());

                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), dispatchedCommand
                        .replace("{player}", player != null ? player.getName() : "")
                        .replace("%player%", player != null ? player.getName() : ""));
            }
        }

        dataManager.resetData();

        sender.sendMessage(getMessage("admin.finish-success"));
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("ybalancetop.admin.reload")) {
            sender.sendMessage(getMessage("general.no-permission"));
            return true;
        }

        plugin.reloadConfig();
        investmentManager.loadConfig();

        sender.sendMessage(getMessage("admin.reload-success"));
        return true;
    }



    private void sendHelp(CommandSender sender) {
        sender.sendMessage(getMessage("help.header"));
        sender.sendMessage(getMessage("help.invest"));
        sender.sendMessage(getMessage("help.top"));
        if (sender.hasPermission("ybalancetop.admin.reload")) {
            sender.sendMessage(getMessage("help.finish"));
            sender.sendMessage(getMessage("help.reload"));
        }
        sender.sendMessage(getMessage("help.footer"));
    }

     private String getMessage(String path) {
         return getMessage(path, null, null);
     }

     private String getMessage(String path, String... replacements) {
         String message = null;

         if (plugin.getConfig().contains("messages." + path)) {
             message = plugin.getConfig().getString("messages." + path);
         }

         if (message == null) {
             message = getDefaultMessage(path);
         }

         String prefix = "";
         if (plugin.getConfig().contains("messages.prefix")) {
             prefix = plugin.getConfig().getString("messages.prefix");
         }

          String processedPrefix = ColorUtils.processMiniMessage(prefix);
          processedPrefix = ColorUtils.processLegacyColors(processedPrefix);

          if (replacements != null) {
               for (int i = 0; i < replacements.length; i++) {
                   if (replacements[i] != null) {
                       message = message.replace("%" + (i + 1), replacements[i]);
                   }
               }
           }

          String processedMessage = ColorUtils.processMiniMessage(message);
          processedMessage = processedMessage.replace("&", "§");
          processedMessage = ColorUtils.processHexColors(processedMessage);

         return processedPrefix + processedMessage;
     }

    private String applyPlaceholders(String message, UUID uuid, String place, long investedAmount) {
        if (message == null) {
            return null;
        }

        String processed = message
                .replace("{place}", place)
                .replace("{invested}", String.valueOf(investedAmount))
                .replace("{invested_total}", String.valueOf(dataManager.getTotalInvestments()))
                .replace("{invested_players}", String.valueOf(dataManager.getInvestorCount()));

        if (uuid != null) {
            processed = placeholderManager.replacePlaceholders(processed, uuid);
        } else {
            processed = placeholderManager.replaceBasicPlaceholders(processed);
        }

        return processed;
    }

    private String getDefaultMessage(String path) {
        switch (path) {
            case "general.player-only":
                return "&c&l✘&f Эту команду можно использовать только в игре!";
            case "general.no-permission":
                return "&c&l✘&f У вас недостаточно прав для выполнения этой команды!";
            case "general.invalid-number":
                return "&c&l✘&f Неверное число!";
            case "invest.success":
                return "&a&l✓&f Вы успешно инвестировали#00AEFF %1&f монет!";
            case "invest.insufficient-funds":
                return "&c&l✘&f У вас недостаточно средств для инвестиций!";
            case "invest.min-amount":
                return "&c&l✘&f Минимальная сумма инвестиций:#00AEFF %1";
            case "invest.max-amount":
                return "&c&l✘&f Максимальная сумма инвестиций:#00AEFF %1";
            case "invest.cooldown":
                return "&c&l✘&f Вы не можете инвестировать так часто. Подождите еще#00AEFF %1&f секунд";
            case "invest.already-invested":
                return "&c&l✘&f Вы уже инвестировали максимальную сумму в этом раунде!";
            case "top.header":
                return "&f Топ инвесторов";
            case "top.entry":
                return "&f%1. %2 &7- &f%3 монет";
            case "top.footer":
                return "&f%1&7 /&f %2";
            case "top.no-data":
                return "&c&l✘ &fПока никто не инвестировал.";
            case "top.your-position":
                return "&fВаше место: %1 &7(&f%2 монет&7)";
            case "stats.header":
                return "&fВаша статистика:";
            case "stats.invested":
                return "&f Вы инвестировали:#00AEFF %1 монет";
            case "stats.position":
                return "&f Ваше место в рейтинге:#00AEFF %1";
            case "stats.no-data":
                return "&c Вы еще не инвестировали в этом раунде";
            case "admin.finish-success":
                return "&a&l✓&f Призы выданы победителям.";
            case "admin.finish-no-data":
                return "&c&l✘&f Нет данных для завершения раунда";
            case "admin.reload-success":
                return "&a&l✓&f Конфигурация перезагружена!";
            case "help.header":
                return "&7 ";
            case "help.invest":
                return "&f/ybt invest <сумма>&7 -&f Инвестировать деньги";
            case "help.top":
                return "&f/ybt top [страница]&7 -&f Показать топ инвесторов";
            case "help.finish":
                return "&f/ybt finish&7 -&f Завершить раунд&7 (админ)";
            case "help.reload":
                return "&f/ybt reload&7 -&f Перезагрузить конфиг&7 (админ)";
            case "help.footer":
                return "&7 ";
            default:
                return "&cСообщение не найдено: " + path;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("invest", "top", "finish", "reload"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("top")) {
            completions.add("1");
            completions.add("2");
            completions.add("3");
        }

        return completions;
    }
}
