package com.edulib.gosogois.service;

import com.edulib.gosogois.dto.request.Major.CreateMajorRequest;
import com.edulib.gosogois.dto.request.Major.UpdateMajorRequest;
import com.edulib.gosogois.model.Major;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MajorService {
    long countMajor();
    Major createMajor(CreateMajorRequest request);
    Major updateMajor(Integer id, UpdateMajorRequest request);
    Major getbyMajor(Integer id);
    void deleteMajor(Integer id);
    Page<Major> getAllMajors(int page, int size,String name);


}
