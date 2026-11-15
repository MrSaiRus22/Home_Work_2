package com.example.userservice.dao;

import com.example.userservice.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
class UserDaoImplIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static SessionFactory sessionFactory;
    private UserDaoImpl userDao;

    @BeforeAll
    static void setupHibernate() {
        Configuration cfg = new Configuration();

        cfg.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        cfg.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", postgres.getUsername());
        cfg.setProperty("hibernate.connection.password", postgres.getPassword());

        // Настройки Hibernate
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop"); // Создаст таблицу при старте и удалит при завершении
        cfg.setProperty("hibernate.show_sql", "true");

        cfg.addAnnotatedClass(User.class);

        sessionFactory = cfg.buildSessionFactory();
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl(sessionFactory);

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            tx.commit();
        }
    }

    @AfterAll
    static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @Test
    void save_shouldPersistUserAndGenerateId() {
        User user = new User("Alice", "alice@test.com", 30);
        User saved = userDao.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Alice");
    }

    @Test
    void findById_shouldReturnSavedUser() {
        User saved = userDao.save(new User("Bob", "bob@test.com", 25));
        Optional<User> found = userDao.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("bob@test.com");
    }

    @Test
    void findAll_shouldReturnAllUsers() {
        userDao.save(new User("A", "a@test.com", 20));
        userDao.save(new User("B", "b@test.com", 21));

        List<User> users = userDao.findAll();
        assertThat(users).hasSize(2);
    }

    @Test
    void update_shouldModifyUser() {
        User saved = userDao.save(new User("Old", "old@test.com", 50));
        saved.setName("New");

        User updated = userDao.update(saved);
        assertThat(updated.getName()).isEqualTo("New");
    }

    @Test
    void deleteById_shouldRemoveUser() {
        User saved = userDao.save(new User("ToDelete", "del@test.com", 33));
        userDao.deleteById(saved.getId());

        assertThat(userDao.findById(saved.getId())).isEmpty();
    }

    @Test
    void save_shouldThrowExceptionOnDuplicateEmail() {
        userDao.save(new User("First", "same@test.com", 20));
        assertThrows(RuntimeException.class,
                () -> userDao.save(new User("Second", "same@test.com", 30)));
    }
}