package com.veeresh.chatbox.chatbox.repository;

import com.veeresh.chatbox.chatbox.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);
    Optional<User> findByMobileNumber(String mobileNumber);
    boolean  existsByEmail(String email);
    boolean existsByMobileNumber(String number);

}