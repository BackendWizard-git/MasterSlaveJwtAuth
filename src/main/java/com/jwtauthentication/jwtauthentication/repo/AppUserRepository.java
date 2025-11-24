package com.jwtauthentication.jwtauthentication.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jwtauthentication.jwtauthentication.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
}
