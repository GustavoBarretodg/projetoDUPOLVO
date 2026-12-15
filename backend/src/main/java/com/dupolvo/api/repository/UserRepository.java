package com.dupolvo.api.repository;

import com.dupolvo.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Email comparado sem diferenciar maiusculas (Fulano@x.com == fulano@x.com).
    Optional<User> findFirstByEmailIgnoreCase(String email);
    List<User> findByCity(String city);
    List<User> findByRoleAndStatus(String role, String status);
    List<User> findByRoleNot(String role);
}
