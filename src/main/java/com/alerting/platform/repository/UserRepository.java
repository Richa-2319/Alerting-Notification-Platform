// UserRepository.java
package com.alerting.platform.repository;

import com.alerting.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findByIsAdmin(boolean isAdmin);

    List<User> findByTeamId(Long teamId);
}
