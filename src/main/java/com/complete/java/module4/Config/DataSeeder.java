package com.complete.java.module4.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.complete.java.module4.Model.UserModel;
import com.complete.java.module4.Repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepo;

    @Override
    public void run(String... args) throws Exception {
        // Tạo Admin 1
        if (userRepo.findByUsername("admin1").isEmpty()) {
            UserModel admin1 = new UserModel("admin1", "123456", "admin1@gmail.com", "ROLE_ADMIN");
            userRepo.save(admin1);
            System.out.println(">>> Đã tạo tài khoản: admin1 / 123456");
        }

        // Tạo Admin 2 (User/Pass khác nhau theo yêu cầu)
        if (userRepo.findByUsername("superadmin").isEmpty()) {
            UserModel admin2 = new UserModel("superadmin", "admin@123", "super@gmail.com", "ROLE_ADMIN");
            userRepo.save(admin2);
            System.out.println(">>> Đã tạo tài khoản: superadmin / admin@123");
        }
    }
}