package com.example.userservice.dao;

import com.example.userservice.entity.User;
import com.example.userservice.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private static final Logger logger = LoggerFactory.getLogger(UserDaoImpl.class);

    private final SessionFactory sessionFactory;

    public UserDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public UserDaoImpl() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    @Override
    public User save(User user) {
        logger.info("Создание нового пользователя");

        // Внешний try-with-resources: открывает сессию и закроет её в конце
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            // Внутренний try-catch: обрабатывает ошибки, ПОКА сессия открыта
            try {
                session.persist(user);
                transaction.commit();
                logger.info("Пользователь успешно сохранен. ID: {}", user.getId());
                return user;
            } catch (Exception e) {
                logger.error("Ошибка при сохранении пользователя", e);
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new RuntimeException("Ошибка при сохранении пользователя", e);
            }
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        // Здесь try-with-resources достаточно, так как нет ручного управления транзакцией
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(User.class, id));
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User", User.class).list();
        }
    }

    @Override
    public User update(User user) {
        logger.info("Обновление пользователя с ID: {}", user.getId());

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                User merged = session.merge(user);
                transaction.commit();
                logger.info("Пользователь успешно обновлен");
                return merged;
            } catch (Exception e) {
                logger.error("Ошибка при обновлении пользователя", e);
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new RuntimeException("Ошибка при обновлении пользователя", e);
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        logger.info("Удаление пользователя с ID: {}", id);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                User user = session.get(User.class, id);
                if (user != null) {
                    session.remove(user);
                    logger.info("Пользователь успешно удален");
                } else {
                    logger.warn("Пользователь с ID {} не найден для удаления", id);
                }
                transaction.commit();
            } catch (Exception e) {
                logger.error("Ошибка при удалении пользователя", e);
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new RuntimeException("Ошибка при удалении пользователя", e);
            }
        }
    }
}