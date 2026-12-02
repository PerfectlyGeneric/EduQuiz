package org.uvt.eduquiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.uvt.eduquiz.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
