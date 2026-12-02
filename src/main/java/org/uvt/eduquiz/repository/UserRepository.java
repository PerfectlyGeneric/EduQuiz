package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.User;

public interface UserRepository extends CrudRepository<User, Long> {
}
