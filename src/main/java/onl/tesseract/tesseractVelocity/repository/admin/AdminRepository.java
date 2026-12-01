package onl.tesseract.tesseractVelocity.repository.admin;

import onl.tesseract.tesseractVelocity.Hibernate;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.admin.Sanctions;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.repository.admin.entity.BanEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.KickEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.MuteEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.PlayerEntity;
import org.hibernate.query.Query;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import onl.tesseract.tesseractVelocity.utils.StringUtil;


public final class AdminRepository {

    public static final String GLOBAL_SERVER = "(global)";

    public AdminRepository() {
    }

    /**
     * Mute actif sur ce serveur (ou global) visant le joueur <b>ou</b> son IP.
     * Si un seul des deux critères est fourni, seul celui-ci est utilisé.
     */
    public Mute getActiveMute(PlayerId playerId, String ip, String server) {
        String target = targetClause(playerId, ip, "uuid", "muteIp");
        if (target == null) return null;
        return Hibernate.inTransaction(session -> {
            Query<MuteEntity> query = session.createQuery(
                    "FROM MuteEntity WHERE " + target + " AND (muteServer = :server OR muteServer = '" + GLOBAL_SERVER + "') AND muteState = true",
                    MuteEntity.class
            );
            bindTarget(query, playerId, ip);
            query.setParameter("server", server != null ? server : GLOBAL_SERVER);

            for (MuteEntity entity : query.getResultList()) {
                Mute model = entity.toModel();
                if (model != null && model.isActive()) {
                    return model;
                }
            }
            return null;
        });
    }

    /**
     * Premier mute actif visant le joueur ou son IP, quel que soit le serveur (local ou global).
     */
    public Mute getActiveMuteOnAnyServer(PlayerId playerId, String ip) {
        String target = targetClause(playerId, ip, "uuid", "muteIp");
        if (target == null) return null;
        return Hibernate.inTransaction(session -> {
            Query<MuteEntity> query = session.createQuery(
                    "FROM MuteEntity WHERE " + target + " AND muteState = true",
                    MuteEntity.class
            );
            bindTarget(query, playerId, ip);

            for (MuteEntity entity : query.getResultList()) {
                Mute model = entity.toModel();
                if (model != null && model.isActive()) {
                    return model;
                }
            }
            return null;
        });
    }

    /**
     * Condition HQL sur la cible : joueur, IP, ou joueur OU IP si les deux sont fournis.
     * Renvoie {@code null} si aucun critère n'est fourni.
     */
    private static String targetClause(PlayerId playerId, String ip, String uuidField, String ipField) {
        if (playerId != null && ip != null) return "(" + uuidField + " = :uuid OR " + ipField + " = :ip)";
        if (playerId != null) return uuidField + " = :uuid";
        if (ip != null) return ipField + " = :ip";
        return null;
    }

    private static void bindTarget(Query<?> query, PlayerId playerId, String ip) {
        if (playerId != null) query.setParameter("uuid", playerId.toString());
        if (ip != null) query.setParameter("ip", ip);
    }

    public boolean updateMute(Mute mute) {
        try {
            return Hibernate.inTransaction(session -> {
                MuteEntity entity = MuteEntity.fromModel(mute);
                if (entity.getId() != null) {
                    session.merge(entity);
                    return true;
                } else {
                    return false;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Ban> listActiveBans(String server) {
        return Hibernate.inTransaction(session -> {
            Query<BanEntity> query;
            if (server == null) {
                query = session.createQuery(
                        "FROM BanEntity WHERE state = true",
                        BanEntity.class
                );
            } else {
                query = session.createQuery(
                        "FROM BanEntity WHERE state = true AND (server = :server OR server = '" + GLOBAL_SERVER + "')",
                        BanEntity.class
                );
                query.setParameter("server", server);
            }
            return query.list().stream()
                    .map(BanEntity::toModel)
                    .filter(Objects::nonNull)
                    .filter(Ban::isActive)
                    .toList();
        });
    }

    public List<Mute> listActiveMutes(String server) {
        return Hibernate.inTransaction(session -> {
            Query<MuteEntity> query;
            if (server == null) {
                query = session.createQuery(
                        "FROM MuteEntity WHERE muteState = true",
                        MuteEntity.class
                );
            } else {
                query = session.createQuery(
                        "FROM MuteEntity WHERE muteState = true AND (muteServer = :server OR muteServer = '" + GLOBAL_SERVER + "')",
                        MuteEntity.class
                );
                query.setParameter("server", server);
            }
            return query.list().stream()
                    .map(MuteEntity::toModel)
                    .filter(Objects::nonNull)
                    .filter(Mute::isActive)
                    .toList();
        });
    }

    public boolean insertKick(PlayerId playerId, String staff, String reason, String server) {
        try {
            Hibernate.inTransactionVoid(session -> {
                KickEntity entity = new KickEntity(
                        null,
                        playerId.toString(),
                        staff,
                        reason,
                        server,
                        Instant.now()
                );
                session.persist(entity);
            });
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Ban> findBansByPlayerIdOrIp(PlayerId playerId, String ip) {
        return Hibernate.inTransaction(session -> {
            Query<BanEntity> query;
            if (playerId != null) {
                query = session.createQuery(
                        "FROM BanEntity WHERE uuid = :uuid",
                        BanEntity.class
                );
                query.setParameter("uuid", playerId.toString());
            } else if (ip != null) {
                query = session.createQuery(
                        "FROM BanEntity WHERE ip = :ip",
                        BanEntity.class
                );
                query.setParameter("ip", ip);
            } else {
                return Collections.<Ban>emptyList();
            }
            return query.list().stream()
                    .map(BanEntity::toModel)
                    .filter(Objects::nonNull)
                    .toList();
        });
    }

    public List<Mute> findMutesByPlayerIdOrIp(PlayerId playerId, String ip) {
        return Hibernate.inTransaction(session -> {
            Query<MuteEntity> query;
            if (playerId != null) {
                query = session.createQuery(
                        "FROM MuteEntity WHERE uuid = :uuid",
                        MuteEntity.class
                );
                query.setParameter("uuid", playerId.toString());
            } else if (ip != null) {
                query = session.createQuery(
                        "FROM MuteEntity WHERE muteIp = :ip",
                        MuteEntity.class
                );
                query.setParameter("ip", ip);
            } else {
                return Collections.<Mute>emptyList();
            }
            return query.list().stream()
                    .map(MuteEntity::toModel)
                    .filter(Objects::nonNull)
                    .toList();
        });
    }

    /**
     * Ban actif sur ce serveur (ou global) visant le joueur <b>ou</b> son IP.
     * Si un seul des deux critères est fourni, seul celui-ci est utilisé.
     */
    public Ban getActiveBan(PlayerId playerId, String ip, String server) {
        String target = targetClause(playerId, ip, "uuid", "ip");
        if (target == null) return null;
        return Hibernate.inTransaction(session -> {
            Query<BanEntity> query = session.createQuery(
                    "FROM BanEntity WHERE " + target + " AND (server = :server OR server = '" + GLOBAL_SERVER + "') AND state = true",
                    BanEntity.class
            );
            bindTarget(query, playerId, ip);
            query.setParameter("server", server);

            for (BanEntity entity : query.getResultList()) {
                Ban model = entity.toModel();
                if (model != null && model.isActive()) {
                    return model;
                }
            }
            return null;
        });
    }

    public boolean insertBan(Ban ban) {
        try {
            Hibernate.inTransactionVoid(session -> session.persist(BanEntity.fromModel(ban)));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBan(Ban ban) {
        try {
            return Hibernate.inTransaction(session -> {
                BanEntity entity = BanEntity.fromModel(ban);
                if (entity.getId() != null) {
                    session.merge(entity);
                    return true;
                } else {
                    return false;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public PlayerInfo findPlayerByName(String name) {
        return Hibernate.inTransaction(session -> {
            PlayerEntity entity = session.createQuery(
                    "FROM PlayerEntity WHERE batPlayer = :name",
                    PlayerEntity.class
            ).setParameter("name", name).uniqueResult();
            return entity != null ? entity.toModel() : null;
        });
    }

    public List<PlayerInfo> findPlayersByIp(String ip) {
        return Hibernate.inTransaction(session -> session.createQuery(
                "FROM PlayerEntity WHERE lastip = :ip",
                PlayerEntity.class
        ).setParameter("ip", ip).list().stream().map(PlayerEntity::toModel).toList());
    }

    public boolean isPlayerMuted(PlayerId playerId) {
        return Hibernate.inTransaction(session -> session.createQuery(
                "FROM MuteEntity WHERE uuid = :uuid AND muteState = true",
                MuteEntity.class
        ).setParameter("uuid", playerId.toString()).uniqueResult() != null);
    }

    public Sanctions countTotalSanctions(PlayerId playerId) {
        return Hibernate.inTransaction(session -> {
            Long bans = session.createQuery(
                    "SELECT COUNT(*) FROM BanEntity WHERE uuid = :uuid",
                    long.class
            ).setParameter("uuid", playerId.toString()).uniqueResult();

            Long mutes = session.createQuery(
                    "SELECT COUNT(*) FROM MuteEntity WHERE uuid = :uuid",
                    long.class
            ).setParameter("uuid", playerId.toString()).uniqueResult();

            Long kicks = session.createQuery(
                    "SELECT COUNT(*) FROM KickEntity WHERE uuid = :uuid",
                    long.class
            ).setParameter("uuid", playerId.toString()).uniqueResult();

            return new Sanctions(toInt(bans), toInt(mutes), toInt(kicks));
        });
    }

    public Sanctions countSanctionsForIp(String ip) {
        return Hibernate.inTransaction(session -> {
            Long bans = session.createQuery(
                    "SELECT COUNT(*) FROM BanEntity WHERE ip = :ip AND state = true",
                    long.class
            ).setParameter("ip", ip).uniqueResult();

            Long mutes = session.createQuery(
                    "SELECT COUNT(*) FROM MuteEntity WHERE muteIp = :ip AND muteState = true",
                    long.class
            ).setParameter("ip", ip).uniqueResult();

            Long kicks = session.createQuery(
                    "SELECT COUNT(*) FROM KickEntity WHERE uuid IN " +
                            "(SELECT uuid FROM PlayerEntity WHERE lastip = :ip)",
                    long.class
            ).setParameter("ip", ip).uniqueResult();

            return new Sanctions(toInt(bans), toInt(mutes), toInt(kicks));
        });
    }

    private static int toInt(Long value) {
        return value != null ? value.intValue() : 0;
    }

    public boolean insertMute(Mute mute) {
        try {
            Hibernate.inTransactionVoid(session -> session.persist(MuteEntity.fromModel(mute)));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updatePlayer(PlayerEntity playerEntity) {
        Hibernate.inTransaction(session -> session.merge(playerEntity));
    }

    public PlayerEntity findPlayerById(PlayerId playerId) {
        return Hibernate.inTransaction(session -> session.find(PlayerEntity.class, playerId.toString()));
    }

    public List<PlayerInfo> getAllPlayers() {
        return getAllPlayers(null);
    }

    public List<PlayerInfo> getAllPlayers(String prefix) {
        return Hibernate.inTransaction(session -> {
            Query<PlayerEntity> query;
            if (StringUtil.isNullOrBlank(prefix)) {
                query = session.createQuery(
                        "SELECT p FROM PlayerEntity p",
                        PlayerEntity.class
                );
            } else {
                query = session.createQuery(
                        "SELECT p FROM PlayerEntity p WHERE LOWER(p.batPlayer) LIKE :prefix",
                        PlayerEntity.class
                ).setParameter("prefix", prefix.toLowerCase(java.util.Locale.ROOT) + "%");
            }

            return query.getResultList().stream().map(PlayerEntity::toModel).toList();
        });
    }
}
