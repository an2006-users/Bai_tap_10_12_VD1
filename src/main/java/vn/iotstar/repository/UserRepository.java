package vn.iotstar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.iotstar.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    /** Đăng nhập bằng username hoặc email (không phân biệt hoa thường) */
    @Query("""
            SELECT u FROM User u JOIN FETCH u.role
            WHERE LOWER(u.username) = LOWER(:login) OR LOWER(u.email) = LOWER(:login)
            """)
    Optional<User> findByUsernameOrEmail(@Param("login") String login);
}
