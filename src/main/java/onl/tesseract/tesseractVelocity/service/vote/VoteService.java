package onl.tesseract.tesseractVelocity.service.vote;

import com.velocitypowered.api.proxy.Player;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.domain.vote.Vote;
import onl.tesseract.tesseractVelocity.domain.vote.VoteBuffer;
import onl.tesseract.tesseractVelocity.domain.vote.VoteSite;
import onl.tesseract.tesseractVelocity.repository.vote.VoteRepository;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteBufferEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class VoteService {
    private final VoteRepository voteRepository;

    public VoteService(VoteRepository voteRepository) {
        this.voteRepository = voteRepository;
    }

    public int getCanVoteNumber(Player player) {
        int availableSite = 0;
        for (VoteEntity it : voteRepository.getPlayerLastVotes(PlayerId.of(player.getUniqueId()))) {
            VoteSite voteSite = it.getService().toDomain();
            if (!Duration.between(it.getDate().plusSeconds(voteSite.delayMinutes() * 60L), Instant.now()).isNegative()) {
                availableSite++;
            }
        }
        return availableSite;
    }

    public int consumeVoteBuffer(Player player) {
        List<VoteBufferEntity> buffer = voteRepository.getPlayerBuffer(player.getUsername());
        PlayerId playerId = PlayerId.of(player.getUniqueId());
        for (VoteBufferEntity entry : buffer) {
            registerVote(new Vote(playerId, entry.getDate(), entry.getServiceName().toDomain()));
            addPoint(playerId);
        }
        clearBuffer(player.getUsername());
        return buffer.size();
    }

    public void registerVote(Vote vote) {
        voteRepository.registerVote(vote.toEntity());
    }

    public void clearBuffer(String playerName) {
        voteRepository.clearBuffer(playerName);
    }

    public void addPoint(PlayerId playerId) {
        voteRepository.addPoint(playerId);
    }

    public void registerBufferVote(String username, String serviceName) {
        voteRepository.registerBufferVote(new VoteBuffer(username, Instant.now(), getVoteService(serviceName)).toEntity());
    }

    public VoteSite getVoteService(String serviceName) {
        return voteRepository.getVoteService(serviceName).toDomain();
    }
}
