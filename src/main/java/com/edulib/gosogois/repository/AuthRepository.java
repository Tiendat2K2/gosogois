package com.edulib.gosogois.repository;


import com.edulib.gosogois.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<Account,Integer> {
    Account findByUsername(String username);
    Account findByEmail(String email);
}
