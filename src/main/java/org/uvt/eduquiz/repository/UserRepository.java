package org.uvt.eduquiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.entity.enums.RoleEnum;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findFirstByRoleOrderByIdAsc(RoleEnum role);
}
