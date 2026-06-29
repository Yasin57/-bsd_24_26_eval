package edu.ban7.bsd_24_26_eval.repository;

import edu.ban7.bsd_24_26_eval.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {
    Optional<AppUser> findByEmail(String email);
}
