package com.complete.java.module4.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; 

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.complete.java.module4.Model.BlogModel;
import com.complete.java.module4.Model.CommentModel;
import com.complete.java.module4.Model.UserModel;
import com.complete.java.module4.Repository.BlogRepository;
import com.complete.java.module4.Repository.CommentRepository;
import com.complete.java.module4.Repository.UserRepository;

@Service
public class TravelService {

    @Autowired
    private BlogRepository blogRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CommentRepository commentRepo;

    // Đường dẫn lưu ảnh (trong thư mục static/uploads)
    public static String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "/src/main/resources/static/uploads";

    // --- BLOG SERVICES: PUBLIC ---
    
    // 1. Lấy danh sách blog cho Archive/Category (List thường)
    public List<BlogModel> getHomeBlogs() {
        List<BlogModel> blogs = blogRepo.findByIsPublicTrue(); 
        blogs.forEach(this::enrichBlogData);
        return blogs;
    }

    // 2. Lấy danh sách blog cho Trang chủ (Có phân trang)
    public Page<BlogModel> getHomeBlogs(int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("publishDate").descending());
        Page<BlogModel> pageResult = blogRepo.findByIsPublicTrue(pageable);

        for (BlogModel blog : pageResult.getContent()) { 
            enrichBlogData(blog);
        }
        return pageResult;
    }

    // 3. Lấy chi tiết 1 bài blog
    public BlogModel getBlogDetail(String id) {
        BlogModel blog = blogRepo.findById(id).orElse(null);
        if (blog != null) {
            enrichBlogData(blog);
        }
        return blog;
    }

    // --- BLOG SERVICES: QUẢN LÝ CÁ NHÂN ---

    // 4. Lấy danh sách blog của User
    public List<BlogModel> getBlogsByAuthor(String authorId) {
        return blogRepo.findByAuthorId(authorId);
    }

    // 5. Lưu Blog (Tạo mới & Sửa)
    public void saveBlog(BlogModel blog, MultipartFile imageFile, String userId) throws IOException {
        
        if (blog.getId() != null && !blog.getId().isEmpty()) {
            // Sửa: Giữ ngày cũ, ảnh cũ
            BlogModel oldBlog = blogRepo.findById(blog.getId()).orElse(null);
            if (oldBlog != null) {
                blog.setPublishDate(oldBlog.getPublishDate()); 
                if (imageFile == null || imageFile.isEmpty()) {
                    blog.setImages(oldBlog.getImages()); 
                }
            }
        } else {
            // Mới: Ngày hiện tại
            blog.setPublishDate(new Date()); 
        }

        blog.setAuthorId(userId);

        // Upload ảnh
        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadPath = Paths.get(UPLOAD_DIRECTORY);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Thêm timestamp để tránh trùng tên file
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path fileNameAndPath = Paths.get(UPLOAD_DIRECTORY, fileName);
            Files.write(fileNameAndPath, imageFile.getBytes());

            List<String> images = new ArrayList<>();
            images.add("/uploads/" + fileName);
            blog.setImages(images);
        }
        
        blogRepo.save(blog);
    }

    // 6. Xóa Blog của chính mình (User xóa bài mình)
    public void deleteOwnBlog(String blogId, String userId) {
        Optional<BlogModel> blogOpt = blogRepo.findById(blogId);
        if (blogOpt.isPresent()) {
            BlogModel blog = blogOpt.get();
            if (blog.getAuthorId().equals(userId)) {
                blogRepo.deleteById(blogId);
            }
        }
    }

    // 7. Xóa Blog (Admin xóa bài bất kỳ) - ĐÂY LÀ HÀM BẠN ĐANG THIẾU
    public void deleteBlog(String blogId) {
        blogRepo.deleteById(blogId);
    }

    // --- HÀM PHỤ TRỢ ---
    private void enrichBlogData(BlogModel blog) {
        userRepo.findById(blog.getAuthorId()).ifPresent(u -> blog.setAuthorName(u.getUsername()));
        blog.setCommentCount(commentRepo.findByBlogId(blog.getId()).size());
    }

    // --- COMMENT SERVICES ---
    public List<CommentModel> getCommentsForBlog(String blogId) {
        List<CommentModel> comments = commentRepo.findByBlogId(blogId);
        for (CommentModel c : comments) {
            userRepo.findById(c.getUserId()).ifPresent(c::setUser);
        }
        return comments;
    }

    public void addComment(String blogId, String userId, String content) {
        CommentModel comment = new CommentModel();
        comment.setBlogId(blogId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setTimestamp(new Date());
        commentRepo.save(comment);
    }

    // --- USER SERVICES ---
    public UserModel registerUser(String username, String password, String email) {
        UserModel newUser = new UserModel(username, password, email, "USER");
        return userRepo.save(newUser);
    }

    public UserModel loginUser(String username, String password) {
        return userRepo.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .orElse(null);
    }
    // --- ADMIN SERVICES ---
    // Lấy tất cả bài viết trong hệ thống (dùng cho trang Admin)
    public List<BlogModel> getAllBlogs() {
        List<BlogModel> blogs = blogRepo.findAll(); // Lấy hết từ MongoDB
        blogs.forEach(this::enrichBlogData); // Điền thông tin tác giả, comment
        return blogs;
    }
    public List<UserModel> getAllUsers() {
        return userRepo.findAll();
    }
    public List<BlogModel> searchBlogs(String keyword) {
        // 1. Lấy tất cả bài viết công khai
        List<BlogModel> allPublicBlogs = getHomeBlogs();
        
        // 2. Nếu từ khóa rỗng, trả về hết
        if (keyword == null || keyword.trim().isEmpty()) {
            return allPublicBlogs;
        }

        // 3. Lọc danh sách (Tìm trong Tiêu đề HOẶC Mô tả ngắn)
        String keyLower = keyword.toLowerCase(); // Chuyển về chữ thường để tìm không phân biệt hoa thường
        
        return allPublicBlogs.stream()
                .filter(blog -> 
                    (blog.getTitle() != null && blog.getTitle().toLowerCase().contains(keyLower)) || 
                    (blog.getShortDescription() != null && blog.getShortDescription().toLowerCase().contains(keyLower))
                )
                .collect(Collectors.toList());
    }
}