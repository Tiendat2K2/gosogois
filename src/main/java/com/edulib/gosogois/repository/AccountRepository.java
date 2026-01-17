package com.edulib.gosogois.repository;
import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AccountRepository extends JpaRepository<Account, Integer> {
    long countByRole(Role role);
    Account findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByTeacherCode(String teacherCode);

}

