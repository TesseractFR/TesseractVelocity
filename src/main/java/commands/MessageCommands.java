package commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.utils.StringUtil;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class MessageCommands {
    private final ProxyServer proxy;

    private final Map<PlayerId, PlayerId> replyMap = new ConcurrentHashMap<>();

    public MessageCommands(ProxyServer proxy) {
        this.proxy = proxy;
    }

    public void registerAll() {
        CommandMeta meta = proxy.getCommandManager().metaBuilder("message")
                .aliases("msg", "tell", "w", "whisper", "whisp")
                .build();
        proxy.getCommandManager().register(meta, new BrigadierCommand(buildMessage()));

        CommandMeta metaReply = proxy.getCommandManager().metaBuilder("r").aliases("reply").build();
        proxy.getCommandManager().register(metaReply, new BrigadierCommand(buildReply()));
    }

    private LiteralArgumentBuilder<CommandSource> buildMessage() {
        return LiteralArgumentBuilder.<CommandSource>literal("message")
                .requires(it -> it.hasPermission("tesseract.bungee.message"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("player", StringArgumentType.word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                            CommandSource src = ctx.getSource();
                            if (!(src instanceof Player sender)) return Command.SINGLE_SUCCESS;
                            String targetName = ctx.getArgument("player", String.class);
                            String message = ctx.getArgument("message", String.class);
                            Player target = proxy.getPlayer(targetName).orElse(null);
                            if (target == null || !target.isActive()) {
                                sender.sendMessage(Component.text("Joueur introuvable", NamedTextColor.RED));
                                return Command.SINGLE_SUCCESS;
                            }
                            sendPrivateMessage(sender, target, message);
                            return Command.SINGLE_SUCCESS;
                        })));
    }

    private LiteralArgumentBuilder<CommandSource> buildReply() {
        return LiteralArgumentBuilder.<CommandSource>literal("r")
                .requires(it -> it.hasPermission("tesseract.bungee.message"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                    CommandSource src = ctx.getSource();
                    if (!(src instanceof Player sender)) return Command.SINGLE_SUCCESS;
                    PlayerId last = replyMap.get(PlayerId.of(sender.getUniqueId()));
                    if (last == null) {
                        sender.sendMessage(Component.text("Aucun destinataire récent.", NamedTextColor.RED));
                        return Command.SINGLE_SUCCESS;
                    }
                    Player target = proxy.getPlayer(last.value()).orElse(null);
                    if (target == null || !target.isActive()) {
                        sender.sendMessage(Component.text("Le joueur n'est plus connecté.", NamedTextColor.RED));
                        return Command.SINGLE_SUCCESS;
                    }
                    String message = ctx.getArgument("message", String.class);
                    sendPrivateMessage(sender, target, message);
                    return Command.SINGLE_SUCCESS;
                }));
    }

    private void sendPrivateMessage(Player sender, Player receiver, String message) {
        // update reply map both ways
        replyMap.put(PlayerId.of(sender.getUniqueId()), PlayerId.of(receiver.getUniqueId()));
        replyMap.put(PlayerId.of(receiver.getUniqueId()), PlayerId.of(sender.getUniqueId()));

        TextComponent toText = Component.text()
                .append(Component.text("Envoyé à ", NamedTextColor.GOLD))
                .append(Component.text(receiver.getUsername(), NamedTextColor.RED))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.AQUA))
                .build()
                .hoverEvent(HoverEvent.showText(Component.text("Cliquez pour répondre à " + receiver.getUsername(), NamedTextColor.AQUA)))
                .clickEvent(ClickEvent.suggestCommand("/msg " + receiver.getUsername() + " "));

        TextComponent fromText = Component.text()
                .append(Component.text("Reçu de ", NamedTextColor.GOLD))
                .append(Component.text(sender.getUsername(), NamedTextColor.RED))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.AQUA))
                .build()
                .hoverEvent(HoverEvent.showText(Component.text("Cliquez pour répondre à " + sender.getUsername(), NamedTextColor.AQUA)))
                .clickEvent(ClickEvent.suggestCommand("/msg " + sender.getUsername() + " "));

        sender.sendMessage(toText);
        receiver.sendMessage(fromText);
    }

    private CompletableFuture<Suggestions> playerSuggestions(
            CommandContext<CommandSource> ctx,
            SuggestionsBuilder builder
    ) {
        proxy.getAllPlayers().stream()
                .map(Player::getUsername)
                .filter(it -> StringUtil.startsWithIgnoreCase(it, builder.getRemaining()))
                .forEach(builder::suggest);

        return builder.buildFuture();
    }
}
