package onl.tesseract.tesseractVelocity.service.vote;

import com.velocitypowered.api.proxy.Player;
import onl.tesseract.tesseractVelocity.domain.vote.Vote;
import onl.tesseract.tesseractVelocity.domain.vote.VoteBuffer;
import onl.tesseract.tesseractVelocity.domain.vote.VoteSite;
import onl.tesseract.tesseractVelocity.repository.vote.VoteRepository;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteBufferEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class VoteService {
    private final VoteRepository voteRepository;

    public VoteService(VoteRepository voteRepository) {
        this.voteRepository = voteRepository;
    }

    public int getCanVoteNumber(Player player) {
        int availableSite = 0;
        for (VoteEntity it : voteRepository.getPlayerLastVotes(player.getUniqueId())) {
            VoteSite voteSite = it.getService().toDomain();
            if (!Duration.between(it.getDate().plusSeconds(voteSite.delayMinutes() * 60L), Instant.now()).isNegative()) {
                availableSite++;
            }
        }
        return availableSite;
    }

    public int consumeVoteBuffer(Player player) {
        List<VoteBufferEntity> buffer = voteRepository.getPlayerBuffer(player.getUsername());
        for (VoteBufferEntity entry : buffer) {
            registerVote(new Vote(player.getUniqueId(), entry.getDate(), entry.getServiceName().toDomain()));
            addPoint(player.getUniqueId());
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

    public void addPoint(UUID playerUUID) {
        voteRepository.addPoint(playerUUID);
    }

    public void registerBufferVote(String username, String serviceName) {
        voteRepository.registerBufferVote(new VoteBuffer(username, Instant.now(), getVoteService(serviceName)).toEntity());
    }

    public VoteSite getVoteService(String serviceName) {
        return voteRepository.getVoteService(serviceName).toDomain();
    }
}
