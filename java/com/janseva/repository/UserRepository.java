package com.janseva.repository;

import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCaseAndRole(String email, Role role);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByRoleAndStatusOrderByCreatedAtAsc(Role role, UserStatus status);

    List<User> findByRoleAndStatusNotOrderByCreatedAtAsc(Role role, UserStatus status);

    List<User> findByRoleOrderByCreatedAtAsc(Role role);

    long countByRoleAndStatus(Role role, UserStatus status);
}
