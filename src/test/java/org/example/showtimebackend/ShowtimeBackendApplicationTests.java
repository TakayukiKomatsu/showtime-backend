package org.example.showtimebackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ShowtimeBackendApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring application context loads successfully
        // An exception will be thrown if the context fails to load
    }

}
