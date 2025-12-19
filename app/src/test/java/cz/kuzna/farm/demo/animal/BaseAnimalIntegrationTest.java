package cz.kuzna.farm.demo.animal;

import cz.kuzna.farm.demo.FarmDemoApplication;
import cz.kuzna.farm.demo.test.TestContainersIntegrationTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = FarmDemoApplication.class)
@AutoConfigureRestTestClient
public abstract class BaseAnimalIntegrationTest extends TestContainersIntegrationTest {

    @Autowired
    protected RestTestClient restTestClient;

    protected String readFileContent(String resourceName) {

        try {
            var path = Paths.get(getClass().getClassLoader().getResource(resourceName).toURI());
            return String.join("", Files.readAllLines(path));
        }
        catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

}
