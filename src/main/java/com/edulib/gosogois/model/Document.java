package com.edulib.gosogois.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "documents")
@Getter
@Setter
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String title;
    @Column(name = "file_url")
    private String fileUrl;
    private String author;
    @Column(name = "academic_year")
    private Integer academicYear;
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
    @ManyToOne
    @JoinColumn(name = "major_id")
    private Major major;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
}
