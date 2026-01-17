package com.edulib.gosogois.service.impl;

import com.edulib.gosogois.dto.request.Major.CreateMajorRequest;
import com.edulib.gosogois.dto.request.Major.UpdateMajorRequest;
import com.edulib.gosogois.exception.BusinessException;
import com.edulib.gosogois.model.Major;
import com.edulib.gosogois.repository.MajorRepository;
import com.edulib.gosogois.service.MajorService;
import com.edulib.gosogois.specification.MajorSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {
    private final MajorRepository majorRepository;

    @Override
    public long countMajor() {
        return majorRepository.count();
    }

    @Override
    public Major createMajor(CreateMajorRequest request) {
        List<Major> existing = majorRepository.findByName(request.getName());
        if (!existing.isEmpty()) {
            throw new BusinessException("Tên ngành đã tồn tại");
        }
        Major major = new Major();
        major.setName(request.getName()); // gán tên ngành
        return majorRepository.save(major);
    }

    @Override
    public Major updateMajor(Integer id, UpdateMajorRequest request) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy ngành "+id));

        // Nếu đổi tên thì mới check trùng
        if (!major.getName().equals(request.getName())) {
            if (majorRepository.existsByName(request.getName())) {
                throw new BusinessException("Tên ngành đã tồn tại");
            }
        }

        major.setName(request.getName());
        return majorRepository.save(major);
    }

    @Override
    public Major getbyMajor(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Id không hợp lệ: " + id);
        }
        return majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Ngành không tồn tại với id: " + id));
    }


    @Override
    public void deleteMajor(Integer id) {
        if (!majorRepository.existsById(id)) {
            throw new BusinessException("Ngành không tồn tại với ID: " + id);
        }
        majorRepository.deleteById(id);
    }
    @Override
    public Page<Major> getAllMajors(int page, int size, String name) {
        // Tạo pageable với page, size và sắp xếp theo id giảm dần
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        // Sử dụng MajorSpecification để filter theo name
        Specification<Major> spec = MajorSpecification.hasName(name);

        // Lấy kết quả từ repository
        Page<Major> majorsPage = majorRepository.findAll(spec, pageable);

        // Trả về page rỗng nếu không tìm thấy, không ném exception
        return majorsPage;
    }


}

