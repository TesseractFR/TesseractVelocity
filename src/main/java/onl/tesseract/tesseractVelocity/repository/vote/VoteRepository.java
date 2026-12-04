package onl.tesseract.tesseractVelocity.repository.vote;

import onl.tesseract.tesseractVelocity.Hibernate;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteBufferEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VotePointEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteSiteEntity;

import java.util.List;

public final class VoteRepository {
    public List<VoteBufferEntity> getPlayerBuffer(String playerName) {
        return Hibernate.inTransaction(session ->
                session.createQuery("FROM VoteBufferEntity ve JOIN FETCH ve.serviceName WHERE ve.pseudo = :playerName", VoteBufferEntity.class)
                        .setParameter("playerName", playerName)
                        .list());
    }

    public List<VoteEntity> getPlayerVotes(PlayerId playerId) {
        return Hibernate.inTransaction(session ->
                session.createQuery("FROM VoteEntity WHERE playerUuid = :playerUuid", VoteEntity.class)
                        .setParameter("playerUuid", playerId.value())
                        .list());
    }

    public List<VoteEntity> getPlayerLastVotes(PlayerId playerId) {
        return Hibernate.inTransaction(session ->
                session.createQuery(
                                "SELECT v FROM VoteEntity v JOIN FETCH v.service WHERE v.playerUuid = :playerUuid AND v.date = (" +
                                        "SELECT MAX(v2.date) FROM VoteEntity v2 WHERE v2.playerUuid = v.playerUuid AND v2.service = v.service" +
                                        ")", VoteEntity.class)
                        .setParameter("playerUuid", playerId.value())
                        .list());
    }

    public void registerVote(VoteEntity vote) {
        Hibernate.inTransactionVoid(session -> session.persist(vote));
    }

    public void clearBuffer(String playerName) {
        Hibernate.inTransactionVoid(session -> {
            for (VoteBufferEntity entry : getPlayerBuffer(playerName)) {
                session.remove(entry);
            }
        });
    }

    public void addPoint(PlayerId playerId) {
        Hibernate.inTransaction(session ->
                session.createNativeQuery("INSERT INTO t_vote_points (player_uuid, amount) VALUES (:playerUuid, 1) " +
                                "ON DUPLICATE KEY UPDATE amount = amount + 1", VotePointEntity.class)
                        .setParameter("playerUuid", playerId.toString())
                        .executeUpdate());
    }

    public VoteSiteEntity getVoteService(String serviceName) {
        return Hibernate.inTransaction(session ->
                session.createQuery("FROM VoteSiteEntity WHERE serviceName = :service", VoteSiteEntity.class)
                        .setParameter("service", serviceName)
                        .getSingleResult());
    }

    public void registerBufferVote(VoteBufferEntity voteBuffer) {
        Hibernate.inTransactionVoid(session -> session.persist(voteBuffer));
    }
}
