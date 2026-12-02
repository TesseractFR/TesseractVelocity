package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.service.admin.History;
import onl.tesseract.tesseractVelocity.utils.IpUtil;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static com.mojang.brigadier.arguments.StringArgumentType.word;

public final class ListCommands {
    private final ProxyServer proxy;
    private final AdminService adminService;

    private final int pageSize = 10;

    public ListCommands(ProxyServer proxy, AdminService adminService) {
        this.proxy = proxy;
        this.adminService = adminService;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("banlist").build(),
                new BrigadierCommand(buildBanList())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("mutelist").build(),
                new BrigadierCommand(buildMuteList())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("history").build(),
                new BrigadierCommand(buildHistory())
        );
    }

    /** Équivalent de {@code toIntOrNull() ?: 1} en Kotlin. */
    private static int parsePage(String pageStr) {
        try {
            return Integer.parseInt(pageStr);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private LiteralArgumentBuilder<CommandSource> buildBanList() {
        return LiteralArgumentBuilder.<CommandSource>literal("banlist")
                .requires(it -> it.hasPermission("tesseract.admin.list"))
                .executes(ctx -> {
                    sendBanList(ctx.getSource(), null, 1);
                    return 1;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("server", word())
                        .executes(ctx -> {
                            String server = ctx.getArgument("server", String.class);
                            sendBanList(ctx.getSource(), server, 1);
                            return 1;
                        })
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("page", word())
                                .executes(ctx -> {
                                    String server = ctx.getArgument("server", String.class);
                                    String pageStr = ctx.getArgument("page", String.class);
                                    int page = parsePage(pageStr);
                                    sendBanList(ctx.getSource(), server, page < 1 ? 1 : page);
                                    return 1;
                                })
                        )
                )
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("page", word())
                        .executes(ctx -> {
                            String pageStr = ctx.getArgument("page", String.class);
                            int page = parsePage(pageStr);
                            sendBanList(ctx.getSource(), null, page < 1 ? 1 : page);
                            return 1;
                        })
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildMuteList() {
        return LiteralArgumentBuilder.<CommandSource>literal("mutelist")
                .requires(it -> it.hasPermission("tesseract.admin.list"))
                .executes(ctx -> {
                    sendMuteList(ctx.getSource(), null, 1);
                    return 1;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("server", word())
                        .executes(ctx -> {
                            String server = ctx.getArgument("server", String.class);
                            sendMuteList(ctx.getSource(), server, 1);
                            return 1;
                        })
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("page", word())
                                .executes(ctx -> {
                                    String server = ctx.getArgument("server", String.class);
                                    String pageStr = ctx.getArgument("page", String.class);
                                    int page = parsePage(pageStr);
                                    sendMuteList(ctx.getSource(), server, page < 1 ? 1 : page);
                                    return 1;
                                })
                        )
                )
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("page", word())
                        .executes(ctx -> {
                            String pageStr = ctx.getArgument("page", String.class);
                            int page = parsePage(pageStr);
                            sendMuteList(ctx.getSource(), null, page < 1 ? 1 : page);
                            return 1;
                        })
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildHistory() {
        return LiteralArgumentBuilder.<CommandSource>literal("history")
                .requires(it -> it.hasPermission("tesseract.admin.history"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .executes(ctx -> {
                            String input = ctx.getArgument("target", String.class);
                            handleHistory(ctx.getSource(), input, 1);
                            return 1;
                        })
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("page", word())
                                .executes(ctx -> {
                                    String input = ctx.getArgument("target", String.class);
                                    String pageStr = ctx.getArgument("page", String.class);
                                    int page = parsePage(pageStr);
                                    handleHistory(ctx.getSource(), input, page < 1 ? 1 : page);
                                    return 1;
                                })
                        )
                );
    }

    private static int coerceIn(int value, int min, int max) {
        if (min > max) throw new IllegalArgumentException("Cannot coerce value to an empty range: maximum " + max + " is less than minimum " + min + ".");
        return Math.max(min, Math.min(value, max));
    }

    /** Tri décroissant, nulls en dernier, stable : identique à {@code sortedByDescending} Kotlin. */
    private static <T> List<T> sortedByDescending(List<T> list, java.util.function.Function<T, Instant> selector) {
        List<T> copy = new ArrayList<>(list);
        copy.sort(Comparator.comparing(selector, Comparator.nullsFirst(Comparator.<Instant>naturalOrder())).reversed());
        return copy;
    }

    private void sendBanList(CommandSource source, String server, int page) {
        List<Ban> all = adminService.listActiveBans(server);
        if (all.isEmpty()) {
            source.sendMessage(Component.text("§7[LIST] §fAucun ban actif."));
            return;
        }
        int totalPages = ((all.size() - 1) / pageSize) + 1;
        int safePage = coerceIn(page, 1, totalPages);
        int from = (safePage - 1) * pageSize;
        int to = Math.min(from + pageSize, all.size());
        List<Ban> bans = sortedByDescending(all, Ban::getBegin).subList(from, to);
        source.sendMessage(Component.text("§7[LIST] §fBans actifs" + (server != null ? " (serveur: " + server + ")" : " (globaux+locaux)") + " §7— page §f" + safePage + "/" + totalPages));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withLocale(Locale.FRANCE);
        for (Ban b : bans) {
            String scope = b.getServer() == null ? "global" : b.getServer();
            String who = b.getPlayerId() != null ? b.getPlayerId().toString() : (b.getIp() != null ? b.getIp() : "?");
            String end = b.getEnd() != null ? b.getEnd().toString() : "permanent";
            source.sendMessage(Component.text("§8- §f" + who + " §7| §f" + scope + " §7| §f" + (b.getReason() != null ? b.getReason() : "-") + " §7| fin: §f" + end));
        }
    }

    private void sendMuteList(CommandSource source, String server, int page) {
        List<Mute> all = adminService.listActiveMutes(server);
        if (all.isEmpty()) {
            source.sendMessage(Component.text("§7[LIST] §fAucun mute actif."));
            return;
        }
        int totalPages = ((all.size() - 1) / pageSize) + 1;
        int safePage = coerceIn(page, 1, totalPages);
        int from = (safePage - 1) * pageSize;
        int to = Math.min(from + pageSize, all.size());
        List<Mute> mutes = sortedByDescending(all, Mute::getMuteBegin).subList(from, to);
        source.sendMessage(Component.text("§7[LIST] §fMutes actifs" + (server != null ? " (serveur: " + server + ")" : " (globaux+locaux)") + " §7— page §f" + safePage + "/" + totalPages));
        for (Mute m : mutes) {
            String scope = m.getMuteServer() != null ? m.getMuteServer() : "global";
            String who = m.getPlayerId() != null ? m.getPlayerId().toString() : (m.getMuteIp() != null ? m.getMuteIp() : "?");
            String end = m.getMuteEnd() != null ? m.getMuteEnd().toString() : "permanent";
            source.sendMessage(Component.text("§8- §f" + who + " §7| §f" + scope + " §7| §f" + (m.getMuteReason() != null ? m.getMuteReason() : "-") + " §7| fin: §f" + end));
        }
    }

    private record HistoryLine(int kind, Instant date, String text) {
    }

    private void handleHistory(CommandSource source, String input) {
        handleHistory(source, input, 1);
    }

    private void handleHistory(CommandSource source, String input, int page) {
        PlayerId playerId;
        String ip;
        if (IpUtil.isValidIPv4(input)) {
            playerId = null;
            ip = input;
        } else {
            PlayerInfo info = adminService.getPlayerInfo(input);
            if (info == null) {
                source.sendMessage(Component.text("§cCible inconnue. Utilisez un pseudo connu (vu en base) ou une IP valide."));
                return;
            }
            playerId = info.getPlayerId();
            ip = null;
        }
        History history = adminService.getHistory(playerId, ip);
        List<Ban> bansAll = history.bans();
        List<Mute> mutesAll = history.mutes();
        if (bansAll.isEmpty() && mutesAll.isEmpty()) {
            source.sendMessage(Component.text("§7[HISTORY] §fAucune sanction trouvée."));
            return;
        }
        List<HistoryLine> merged = new ArrayList<>();
        for (Ban it : bansAll) {
            merged.add(new HistoryLine(0, it.getBegin(), "§8- §cBAN §7| §f" + (it.getServer() == null ? "global" : it.getServer()) + " §7| §f" + (it.getReason() != null ? it.getReason() : "-") + " §7| du: §f" + it.getBegin() + " §7au: §f" + (it.getEnd() != null ? it.getEnd() : "permanent")));
        }
        for (Mute it : mutesAll) {
            merged.add(new HistoryLine(1, it.getMuteBegin(), "§8- §6MUTE §7| §f" + (it.getMuteServer() != null ? it.getMuteServer() : "global") + " §7| §f" + (it.getMuteReason() != null ? it.getMuteReason() : "-") + " §7| du: §f" + it.getMuteBegin() + " §7au: §f" + (it.getMuteEnd() != null ? it.getMuteEnd() : "permanent")));
        }
        List<HistoryLine> sorted = sortedByDescending(merged, HistoryLine::date);
        int totalPages = ((sorted.size() - 1) / pageSize) + 1;
        int safePage = coerceIn(page, 1, totalPages);
        int from = (safePage - 1) * pageSize;
        int to = Math.min(from + pageSize, sorted.size());
        source.sendMessage(Component.text("§7[HISTORY] §fSanctions pour §b" + input + "§f — page §f" + safePage + "/" + totalPages + ":"));
        for (int i = from; i < to; i++) {
            source.sendMessage(Component.text(sorted.get(i).text()));
        }
    }
}
