package com.systemdesign.melawis;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        // Use a separate test database so your real database is not affected
        "spring.datasource.url=jdbc:mysql://localhost:3306/melawis_test_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC",
        "spring.datasource.username=root",
        "spring.datasource.password=040404",
        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",

        // Safe for testing only
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=true"
})
@Transactional
class MelawisConfigAndJpaTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private Environment environment;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private EntityManager entityManager;

    @Test
    void springContextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void yamlSettingsAreLoaded() {
        assertThat(environment.getProperty("spring.application.name"))
                .isEqualTo("melawis");

        assertThat(environment.getProperty("server.port"))
                .isEqualTo("8080");

        assertThat(environment.getProperty("app.jwt.secret"))
                .isNotBlank();

        assertThat(environment.getProperty("app.jwt.expiration"))
                .isEqualTo("86400000");
    }

    @Test
    void testDatabaseConnectionWorks() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection).isNotNull();
            assertThat(connection.isClosed()).isFalse();
        }
    }

    @Test
    void jpaEntityManagerWorks() {
        assertThat(entityManagerFactory).isNotNull();
        assertThat(entityManager).isNotNull();

        Object result = entityManager
                .createNativeQuery("SELECT 1")
                .getSingleResult();

        assertThat(result.toString()).isEqualTo("1");
    }
}