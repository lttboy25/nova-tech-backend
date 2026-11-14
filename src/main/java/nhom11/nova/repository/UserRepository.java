package nhom11.nova.repository;

import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsUserByPhone(String phone);
    boolean existsUserByEmail(String email);

    @Query("""
                SELECT u
                FROM User u
                WHERE
                    (
                        :keyword = ''
                        OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                AND (
                        :role IS NULL
                        OR u.role = :role
                    )
            """)
    Page<User> searchUsers(
            @Param("keyword") String keyword,
            @Param("role") UserRole role,
            Pageable pageable);
}
