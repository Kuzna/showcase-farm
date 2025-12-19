package cz.kuzna.farm.demo;

import cz.kuzna.farm.demo.test.TestContainersIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FarmDemoApplicationTests extends TestContainersIntegrationTest {

    @Test
    void contextLoads() {}
}
