package com.complete.java.module4.Repository;

import java.util.Optional; // Import đúng model của bạn

import org.springframework.data.mongodb.repository.MongoRepository;

import com.complete.java.module4.Model.UserModel;

public interface UserRepository extends MongoRepository<UserModel, String> {
    // Tìm user theo username để làm chức năng đăng nhập [cite: 22]
    Optional<UserModel> findByUsername(String username);
}