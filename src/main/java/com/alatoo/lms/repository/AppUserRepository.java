package com.alatoo.lms.repository;

import com.alatoo.lms.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    List<AppUser> findByRoleOrderByFullNameAsc(String role);
    List<AppUser> findByStudyGroupIdOrderByFullNameAsc(Long groupId);
    long countByRole(String role);
}
