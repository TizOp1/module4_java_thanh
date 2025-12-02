package com.complete.java.module4.Repository; 

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.complete.java.module4.Model.CommentModel;

public interface CommentRepository extends MongoRepository<CommentModel, String> {
    List<CommentModel> findByBlogId(String blogId);
}