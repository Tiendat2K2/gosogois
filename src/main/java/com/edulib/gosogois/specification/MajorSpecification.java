package com.edulib.gosogois.specification;

import com.edulib.gosogois.model.Major;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class MajorSpecification {
    public static Specification<Major> hasName(String name) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(name)) {
                return cb.conjunction(); // không filter nếu name null hoặc rỗng
            }
            return cb.like(
                    cb.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }
}
