package ugr.research.tests;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

import java.io.File;

public class IntegrityTests {

    @Test
    void configDirectoryShouldExist() {
        File configDir = new File("config");
        assertThat(configDir.exists())
            .as("'config' directory must exist in the project root directory")
            .isTrue();
    }

    @Test
    void logsDirectoryShouldBeWritable() {
        File logsDir = new File("logs");
        assertThat(logsDir.exists()).isTrue();
        assertThat(logsDir.canWrite())
            .as("'logs' directory must be writable")
            .isTrue();
    }

    @Test
    void simulationShouldRunWithoutException() {
        try {
            ugr.research.view.ConsoleSimulation.main(new String[]{"--test"});
        } catch (Exception e) {
            fail("Simulation threw an exception: " + e.getMessage());
        }
    }
}