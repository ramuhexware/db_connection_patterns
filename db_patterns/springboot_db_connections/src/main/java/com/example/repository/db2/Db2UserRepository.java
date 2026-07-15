package com.example.repository.db2;

import com.example.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Db2UserRepository extends JpaRepository<User, Long> {
}
