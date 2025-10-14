package in.getepay;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the GetEpay Spring Boot application.
 * <p>
 * This class is annotated with {@link SpringBootApplication} to enable
 * component scanning, auto-configuration, and Spring Boot features.
 * </p>
 * <p>
 * {@link EnableScheduling} is used to enable support for scheduled tasks
 * within the application.
 * </p>
 * <p>
 * The {@code main} method launches the Spring Boot application.
 * </p>
 */
@SpringBootApplication
@EnableScheduling
public class Application {

  public static void main(String[] args) {
    String envPath = System.getProperty("ENV_FILE_PATH", ".");

    Dotenv dotenv = Dotenv.configure()
            .directory(envPath)
            .filename(".env")
            .ignoreIfMissing()
            .load();

    dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    
    SpringApplication.run(Application.class, args);

  }

}