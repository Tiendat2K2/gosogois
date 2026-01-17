package com.edulib.gosogois.repository;


import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.model.Document;
import com.edulib.gosogois.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document,Integer> {
    long countByAccount(Account account);
    List<Document> findByAccount(Account account);

    // 👨‍🏫 / 👨‍🎓 Xem bài đã được duyệt
    List<Document> findByStatus(Status status);

    // 👮 Admin xem bài chưa duyệt
    List<Document> findByStatusIn(List<Status> statuses);

    // 📊 Đếm bài của tôi

    // 📊 Đếm bài theo trạng thái
    long countByStatus(Status status);

}
