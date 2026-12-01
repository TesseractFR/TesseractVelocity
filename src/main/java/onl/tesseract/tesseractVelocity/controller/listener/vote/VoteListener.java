package onl.tesseract.tesseractVelocity.controller.listener.vote;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.proxy.Player;
import com.vexsoftware.votifier.model.Vote;
import com.vexsoftware.votifier.velocity.event.VotifierEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.tesseractVelocity.TesseractVelocity;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.service.vote.VoteService;

import java.time.Instant;
import java.util.Optional;

public final class VoteListener {
    private final VoteService voteService;

    public VoteListener(VoteService voteService) {
        this.voteService = voteService;
    }

    @Subscribe
    public void onLogin(PostLoginEvent event) {
        System.out.println("[VOTE] LoginEvent capté pour " + event.getPlayer().getUsername());
        Player player = event.getPlayer();
        notifyBuffered(player);
        int votes = voteService.getCanVoteNumber(player);
        player.sendMessage(
                Component.text("[Vote] ", NamedTextColor.GOLD)
                        .append(Component.text("Vous pouvez de nouveau voter sur ", NamedTextColor.YELLOW))
                        .append(Component.text(votes, NamedTextColor.GREEN))
                        .append(Component.text(" sites de vote.", NamedTextColor.YELLOW)));
    }

    @Subscribe
    public void onVote(VotifierEvent event) {
        Vote vote = event.getVote();
        System.out.println("Received vote from " + vote.getUsername() + ", " + vote.getServiceName());
        Optional<Player> playerOpt = TesseractVelocity.getInstance().getServer().getPlayer(vote.getUsername());
        if (playerOpt.isEmpty()) {
            System.out.println("Player is offline, buffering 1 vote for player " + vote.getUsername());
            voteService.registerBufferVote(vote.getUsername(), vote.getServiceName());
            return;
        }
        Player player = playerOpt.get();
        System.out.println("Adding 1 vote key to player " + vote.getUsername());
        voteService.registerVote(
                new onl.tesseract.tesseractVelocity.domain.vote.Vote(PlayerId.of(player.getUniqueId()), Instant.now(), voteService.getVoteService(vote.getServiceName())));
        voteService.addPoint(PlayerId.of(player.getUniqueId()));
        sendMessage(player, 1);
    }

    private void notifyBuffered(Player player) {
        int votesNumber = voteService.consumeVoteBuffer(player);
        System.out.println("Found " + votesNumber + " buffered vote for player " + player.getUsername() + ".");
        if (votesNumber > 0)
            sendMessage(player, votesNumber);
    }

    private void sendMessage(Player player, int count) {
        player.sendMessage(
                Component.text("[Vote] ", NamedTextColor.GOLD)
                        .append(Component.text("Merci de votre vote ! Vous avez reçu ", NamedTextColor.YELLOW))
                        .append(Component.text(count, NamedTextColor.GREEN))
                        .append(Component.text(" point(s) de vote !", NamedTextColor.YELLOW)));
    }
}
