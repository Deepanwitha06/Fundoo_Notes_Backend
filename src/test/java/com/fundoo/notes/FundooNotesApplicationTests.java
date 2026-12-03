package com.fundoo.notes;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Verifies that the Spring application context initializes cleanly.
 * Uses an in-memory H2 database in MySQL compatibility mode so tests
 * execute reliably without external database dependencies.
 *
 * @author Deepanwitha
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:fundoo_notes_context_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=VEVTVF9KVVNUX0ZPUl9VTklUX1RFU1RTX09OTFlfMzJC",
        "spring.jms.listener.auto-startup=false",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class FundooNotesApplicationTests {

    @Test
    void contextLoads() {
    }
}
