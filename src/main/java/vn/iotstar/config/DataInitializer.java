package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

/**
 * Tạo dữ liệu mẫu khi khởi động (chỉ tạo nếu chưa có).
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                               @Value("${app.admin.username}") String adminUsername,
                               @Value("${app.admin.email}") String adminEmail,
                               @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            Role userRole = roles.findByName("ROLE_USER")
                    .orElseGet(() -> roles.save(Role.builder().name("ROLE_USER").build()));
            Role adminRole = roles.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roles.save(Role.builder().name("ROLE_ADMIN").build()));

            if (users.findByUsername(adminUsername).isEmpty()) {
                users.save(User.builder()
                        .username(adminUsername)
                        .email(adminEmail.toLowerCase())
                        .password(encoder.encode(adminPassword))
                        .fullName("Trần Quản Trị")
                        .images("/images/admin.svg")
                        .role(adminRole)
                        .enabled(true)
                        .build());
            }

            if (users.findByUsername("sinhvien01").isEmpty()) {
                users.save(User.builder()
                        .username("sinhvien01")
                        .email("sinhvien01@uteshop.vn")
                        .password(encoder.encode("SinhVien@123"))
                        .fullName("Lê Minh An")
                        .images("/images/user.svg")
                        .role(userRole)
                        .enabled(true)
                        .build());
            }

            // Tài khoản bị khoá để thử trường hợp enabled = false
            if (users.findByUsername("bikhoa").isEmpty()) {
                users.save(User.builder()
                        .username("bikhoa")
                        .email("bikhoa@uteshop.vn")
                        .password(encoder.encode("BiKhoa@123"))
                        .fullName("Tài Khoản Bị Khoá")
                        .role(userRole)
                        .enabled(false)
                        .build());
            }
        };
    }
}
