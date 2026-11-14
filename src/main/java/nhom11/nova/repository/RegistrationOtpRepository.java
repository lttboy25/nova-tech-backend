package nhom11.nova.repository;

import nhom11.nova.entity.RegistrationOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RegistrationOtpRepository extends JpaRepository<RegistrationOtp, UUID> {
    Optional<RegistrationOtp> findByEmail(String email);
}