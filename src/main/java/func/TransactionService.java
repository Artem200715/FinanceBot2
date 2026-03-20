package func;

import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;
import db.*;

@Service
@Transactional
public class TransactionService {

    @PersistenceContext
    private EntityManager entityManager;
    Users user;
    public void createTransaction(Long chatId, String username, int value, String type) {
        try {
            TypedQuery<Users> query = entityManager.createQuery(
                    "SELECT u FROM Users u WHERE u.chatId = :chatId", Users.class);
            query.setParameter("chatId", chatId);

            List<Users> usersList = query.getResultList();
            Users user;

            if (usersList.isEmpty()) {
                TypedQuery<Session> query1 = entityManager.createQuery(
                        "Select s FROM Session s WHERE s.name = :name", Session.class).setParameter("name", "Ничего");
                List<Session> sessions = query1.getResultList();
                Session session = sessions.getFirst();
                user = new Users();
                user.setChatId(chatId);
                user.setName(username);
                user.setSession(session);
                entityManager.persist(user);
                entityManager.flush();
            } else {
                user = usersList.getFirst();
            }


            Transactions transaction = new Transactions();
            transaction.setValue(value);
            transaction.setType(type);
            transaction.setDate(LocalDate.now());
            transaction.setUsers(user);

            entityManager.persist(transaction);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Ошибка при создании транзакции", e);
        }
    }

    public List<Transactions> pickLastTransactions(Long chatId, String username, String variant) {
        try {
            TypedQuery<Users> query = entityManager.createQuery(
                    "SELECT u FROM Users u WHERE u.chatId = :chatId", Users.class);
            query.setParameter("chatId", chatId);

            List<Users> usersList = query.getResultList();
            Users user;
            if (usersList.isEmpty()) {
                TypedQuery<Session> query1 = entityManager.createQuery(
                        "Select s FROM Session s WHERE s.name = :name", Session.class).setParameter("name", "Ничего");
                List<Session> sessions = query1.getResultList();
                Session session = sessions.getFirst();
                user = new Users();
                user.setChatId(chatId);
                user.setName(username);
                user.setSession(session);
                entityManager.persist(user);
                entityManager.flush();
            }

            String hql;
            TypedQuery<Transactions> query1;

            switch (variant) {
                case "day" -> {
                    try {
                        hql = "from Transactions t where t.users.chatId = :userId and t.date = :date";
                        query1 = entityManager.createQuery(hql, Transactions.class)
                                .setParameter("userId", chatId)
                                .setParameter("date", LocalDate.now());
                    } catch (Exception e) {
                        throw new RuntimeException("Ошибка с датами", e);
                    }

                }
                case "week" -> {
                    try {
                        hql = "from Transactions t where t.users.chatId = :userId and t.date between :startDate and :endDate";
                        query1 = entityManager.createQuery(hql, Transactions.class)
                                .setParameter("userId", chatId)
                                .setParameter("startDate", LocalDate.now().minusWeeks(1))
                                .setParameter("endDate", LocalDate.now());
                    } catch (Exception e) {
                        throw new RuntimeException("Ошибка с датами", e);
                    }

                }
                case "month" -> {
                    try {
                        hql = "from Transactions t where t.users.chatId = :userId and t.date between :startDate and :endDate";
                        query1 = entityManager.createQuery(hql, Transactions.class)
                                .setParameter("userId", chatId)
                                .setParameter("startDate", LocalDate.now().minusMonths(1))
                                .setParameter("endDate", LocalDate.now());
                    } catch (Exception e) {
                        throw new RuntimeException("Ошибка с датами", e);
                    }
                }
                case "year" -> {
                    try {
                        hql = "from Transactions t where t.users.chatId = :userId and t.date between :startDate and :endDate";
                        query1 = entityManager.createQuery(hql, Transactions.class)
                                .setParameter("userId", chatId)
                                .setParameter("startDate", LocalDate.now().minusYears(1))
                                .setParameter("endDate", LocalDate.now());
                    } catch (Exception e) {
                        throw new RuntimeException("Ошибка с датами", e);
                    }
                }
                default -> {
                    return null;
                }
            }

            return query1.getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public void setASession(Long chatId, String username, String name) {
        TypedQuery<Users> query = entityManager.createQuery(
                "SELECT u FROM Users u WHERE u.chatId = :chatId", Users.class);
        query.setParameter("chatId", chatId);

        List<Users> usersList = query.getResultList();
        Users user;


        TypedQuery<Session> query1 = entityManager.createQuery(
                "Select s FROM Session s WHERE s.name = :name", Session.class).setParameter("name", name);
        List<Session> sessions = query1.getResultList();
        Session session = sessions.getFirst();
        if (usersList.isEmpty()) {
            user = new Users();
            user.setChatId(chatId);
            user.setName(username);
            user.setSession(session);
            entityManager.persist(user);
            entityManager.flush();
        } else {
            user = usersList.getFirst();
            user.setSession(session);
        }
    }
    public String checkSession(Long chatId) {
        TypedQuery<Users> query = entityManager.createQuery(
                "SELECT u FROM Users u WHERE u.chatId = :chatId", Users.class);
        query.setParameter("chatId", chatId);

        List<Users> usersList = query.getResultList();
        Users user = usersList.getFirst();
        Session session = user.getSession();
        return session.getName();
    }

}