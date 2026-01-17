package com.edulib.gosogois.repository;

import com.edulib.gosogois.model.Major;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MajorRepository extends JpaRepository<Major, Integer>, JpaSpecificationExecutor<Major> {
    // Trả về danh sách để tránh NonUniqueResultException
    List<Major> findByName(String name);

    boolean existsByName(String name);
}
