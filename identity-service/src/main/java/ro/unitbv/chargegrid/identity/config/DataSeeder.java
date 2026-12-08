package ro.unitbv.chargegrid.identity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ro.unitbv.chargegrid.identity.entity.Role;
import ro.unitbv.chargegrid.identity.entity.RoleName;
import ro.unitbv.chargegrid.identity.entity.User;
import ro.unitbv.chargegrid.identity.repository.RoleRepository;
import ro.unitbv.chargegrid.identity.repository.UserRepository;

/** La pornire: creează rolurile și conturile admin + operator, dacă lipsesc. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    @Value("${chargegrid.seed.admin-email}") private String adminEmail;
    @Value("${chargegrid.seed.admin-password}") private String adminPassword;
    @Value("${chargegrid.seed.operator-email}") private String operatorEmail;
    @Value("${chargegrid.seed.operator-password}") private String operatorPassword;

    public DataSeeder(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (RoleName name : RoleName.values()) {
            if (roles.findByName(name).isEmpty()) {
                roles.save(new Role(name));
            }
        }
        createIfMissing(adminEmail, adminPassword, "Admin", RoleName.ROLE_ADMIN);
        createIfMissing(operatorEmail, operatorPassword, "Operator", RoleName.ROLE_OPERATOR);
    }

    private void createIfMissing(String email, String password, String name, RoleName role) {
        if (users.existsByEmail(email)) {
            return;
        }
        User user = new User(email, passwordEncoder.encode(password), name, "ChargeGrid", null);
        user.getRoles().add(roles.findByName(role).orElseThrow());
        users.save(user);
    }

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
