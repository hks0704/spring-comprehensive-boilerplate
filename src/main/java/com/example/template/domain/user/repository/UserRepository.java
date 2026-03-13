package com.example.template.domain.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.template.domain.user.model.entity.User;
import com.example.template.global.enums.Provider;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findById(Long id);
	Optional<User> findByEmail(String email);
	Optional<User> findByUserName(String userName);
	Optional<User> findByEmailAndProvider(String email, Provider provider);
}
