package ro.unitbv.chargegrid.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// scanBasePackages include și modulul common (securitate, erori)
@SpringBootApplication(scanBasePackages = "ro.unitbv.chargegrid")
public class IdentityApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdentityApplication.class, args);
    }
}
