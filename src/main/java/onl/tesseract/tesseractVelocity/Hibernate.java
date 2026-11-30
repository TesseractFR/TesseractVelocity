package onl.tesseract.tesseractVelocity;

import onl.tesseract.tesseractVelocity.config.DatabaseConfig;
import onl.tesseract.tesseractVelocity.repository.admin.entity.BanEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.KickEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.MuteEntity;
import onl.tesseract.tesseractVelocity.repository.admin.entity.PlayerEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteBufferEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VotePointEntity;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteSiteEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.function.Consumer;
import java.util.function.Function;

public final class Hibernate {
    private static SessionFactory sessionFactory;

    private Hibernate() {
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) throw new IllegalStateException("sessionFactory has not been initialized");
        return sessionFactory;
    }

    public static void setSessionFactory(SessionFactory value) {
        sessionFactory = value;
    }

    public static void init(DatabaseConfig config) {
        if (sessionFactory != null && sessionFactory.isOpen()) {
            try {
                sessionFactory.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.driver_class", config.driver())
                .applySetting("hibernate.connection.url", config.url())
                .applySetting("hibernate.connection.username", config.user())
                .applySetting("hibernate.connection.password", config.password())
                .applySetting("hibernate.hbm2ddl.auto", "validate")
                .applySetting("hibernate.dialect", config.dialect())
                .applySetting("hibernate.show_sql", "true")
                .applySetting("hibernate.models.jpa-compliant", "true")
                .build();

        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(BanEntity.class)
                .addAnnotatedClass(MuteEntity.class)
                .addAnnotatedClass(PlayerEntity.class)
                .addAnnotatedClass(KickEntity.class)
                .addAnnotatedClass(VoteBufferEntity.class)
                .addAnnotatedClass(VoteEntity.class)
                .addAnnotatedClass(VotePointEntity.class)
                .addAnnotatedClass(VoteSiteEntity.class)
                .buildMetadata()
                .buildSessionFactory();
    }

    public static <T> T inTransaction(Function<Session, T> action) {
        Session session = getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        try {
            T result = action.apply(session);
            transaction.commit();
            return result;
        } catch (Exception ex) {
            transaction.rollback();
            throw ex;
        } finally {
            session.close();
        }
    }

    public static void inTransactionVoid(Consumer<Session> action) {
        inTransaction(session -> {
            action.accept(session);
            return null;
        });
    }
}
