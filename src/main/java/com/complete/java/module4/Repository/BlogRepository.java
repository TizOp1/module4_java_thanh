package com.complete.java.module4.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.complete.java.module4.Model.BlogModel;

public interface BlogRepository extends MongoRepository<BlogModel, String> {
    // Sửa List -> Page và thêm tham số Pageable
    Page<BlogModel> findByIsPublicTrue(Pageable pageable);
    List<BlogModel> findByIsPublicTrue();
    List<BlogModel> findByAuthorId(String authorId);
}