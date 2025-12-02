package com.complete.java.module4.Controller;

import java.io.IOException;
import java.util.List; // Import thêm List để dùng cho danh sách blog

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.complete.java.module4.Model.BlogModel;
import com.complete.java.module4.Model.UserModel;
import com.complete.java.module4.Service.TravelService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

    @Autowired
    private TravelService travelService;

    // =========================================================
    // 1. TRANG CHỦ & HIỂN THỊ CÔNG KHAI
    // =========================================================
    
    @GetMapping("/")
    public String index(Model model,
            HttpSession session,
            @RequestParam(defaultValue = "0") int page) {

        // Lấy 4 bài viết mỗi trang (sắp xếp mới nhất)
        Page<BlogModel> blogPage = travelService.getHomeBlogs(page, 4);

        model.addAttribute("blogPage", blogPage);
        model.addAttribute("blogs", blogPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", blogPage.getTotalPages());

        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        return "index";
    }

    @GetMapping("/blog-details")
    public String blogDetails(@RequestParam("id") String id, Model model, HttpSession session) {
        BlogModel blog = travelService.getBlogDetail(id);
        
        // Nếu ID không tồn tại, quay về trang chủ
        if (blog == null) return "redirect:/";

        model.addAttribute("blog", blog);
        model.addAttribute("comments", travelService.getCommentsForBlog(id));
        // Truyền currentUser để giao diện kiểm tra quyền Sửa/Xóa
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        
        return "blog-details";
    }

    @GetMapping("/archive")
    public String archive(Model model, HttpSession session) {
        model.addAttribute("blogs", travelService.getHomeBlogs()); 
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        return "archive";
    }

    @GetMapping("/contact")
    public String contact(HttpSession session, Model model) {
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        return "contact";
    }
    // --- TRANG QUẢN TRỊ VIÊN (ADMIN) ---
    @GetMapping("/admin/blogs")
    public String adminManageBlogs(HttpSession session, Model model) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        
        // Kiểm tra quyền: Phải đăng nhập VÀ có role là ROLE_ADMIN
        if (user != null && "ADMIN".equals(user.getRole())) {
            List<BlogModel> allBlogs = travelService.getAllBlogs();
            model.addAttribute("blogs", allBlogs);
            model.addAttribute("currentUser", user);
            return "admin-blogs"; // Trả về file admin-blogs.html
        }
        
        return "redirect:/"; // Không phải Admin thì đá về trang chủ
    }

    // =========================================================
    // 2. AUTHENTICATION (Đăng ký/Đăng nhập/Đăng xuất)
    // =========================================================
    
    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        UserModel user = travelService.loginUser(username, password);
        if (user != null) {
            session.setAttribute("currentUser", user);
            return "redirect:/";
        }
        model.addAttribute("error", "Sai tên đăng nhập hoặc mật khẩu");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, @RequestParam String email) {
        travelService.registerUser(username, password, email);
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("currentUser");
        return "redirect:/";
    }

    // ========================================================
    // =========================================================

    // Trang "Blog Của Tôi": Xem danh sách bài viết cá nhân
    @GetMapping("/my-blogs")
    public String myBlogs(HttpSession session, Model model) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login"; // Bắt buộc đăng nhập

        // Lấy danh sách blog của tác giả này (Service đã viết ở bước trước)
        List<BlogModel> myBlogs = travelService.getBlogsByAuthor(user.getId());
        model.addAttribute("myBlogs", myBlogs);
        model.addAttribute("currentUser", user);
        
        return "my-blogs"; // Trả về my-blogs.html
    }

    // Trang "Tạo Blog Mới" (GET)
    @GetMapping("/create-blog")
    public String createBlogPage(HttpSession session, Model model) {
        if (session.getAttribute("currentUser") == null) return "redirect:/login";
        
        model.addAttribute("blog", new BlogModel()); // Form trống
        model.addAttribute("isEdit", false);         // Cờ báo: Đang tạo mới
        return "create-blog"; 
    }

    // Trang "Sửa Blog" (GET): Lấy dữ liệu cũ đổ vào form
    @GetMapping("/edit-blog")
    public String editBlogPage(@RequestParam("id") String id, HttpSession session, Model model) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        BlogModel blog = travelService.getBlogDetail(id);
        
        // Kiểm tra quyền: Chỉ tác giả mới được sửa bài của mình
        if (blog != null && blog.getAuthorId().equals(user.getId())) {
            model.addAttribute("blog", blog);
            model.addAttribute("isEdit", true); // Cờ báo: Đang chỉnh sửa
            return "create-blog"; // Tái sử dụng form create-blog
        }
        
        return "redirect:/my-blogs"; // Nếu không phải tác giả, đẩy về danh sách
    }

    // Xử lý LƯU Blog (POST): Dùng chung cho cả Tạo mới và Sửa
    @PostMapping("/save-blog")
    public String saveBlog(@ModelAttribute BlogModel blog, 
                           @RequestParam("imageFile") MultipartFile imageFile,
                           HttpSession session) {
        
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user != null) {
            try {
                // Service sẽ tự kiểm tra ID để biết là Insert hay Update
                travelService.saveBlog(blog, imageFile, user.getId());
            } catch (IOException e) {
                e.printStackTrace();
            }
            // Lưu xong thì về trang danh sách của tôi để kiểm tra
            return "redirect:/my-blogs"; 
        }
        return "redirect:/login"; 
    }

    // Xóa Blog cá nhân (Chỉ tác giả mới xóa được)
    @GetMapping("/delete-own-blog")
    public String deleteOwnBlog(@RequestParam("id") String id, HttpSession session) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user != null) {
            travelService.deleteOwnBlog(id, user.getId());
        }
        return "redirect:/my-blogs";
    }

    // =========================================================
    // 4. CHỨC NĂNG BÌNH LUẬN & ADMIN
    // =========================================================

    @PostMapping("/add-comment")
    public String addComment(@RequestParam String blogId, @RequestParam String content, HttpSession session) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user != null) {
            travelService.addComment(blogId, user.getId(), content);
        }
        return "redirect:/blog-details?id=" + blogId;
    }

    // Chức năng Admin: Xóa bất kỳ bài nào (nếu cần)
    @GetMapping("/delete-blog")
    public String deleteBlog(@RequestParam String id, HttpSession session) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        if (user != null && "ADMIN".equals(user.getRole())) {
            travelService.deleteBlog(id);
            return "redirect:/admin/blogs";
        }
        return "redirect:/";
    }
   
    // 1. Quản lý Blog (Đã có - Giữ nguyên)
    
    // 2. Quản lý User (MỚI THÊM)
    @GetMapping("/admin/users")
    public String adminManageUsers(HttpSession session, Model model) {
        UserModel user = (UserModel) session.getAttribute("currentUser");
        
        // Kiểm tra quyền Admin
        if (user != null && "ADMIN".equals(user.getRole())) {
            model.addAttribute("users", travelService.getAllUsers());
            model.addAttribute("currentUser", user);
            return "admin-users"; // Trả về file admin-users.html
        }
        return "redirect:/";
    }
    @GetMapping("/category")
    public String category(Model model, 
                           HttpSession session, 
                           @RequestParam(value = "keyword", required = false) String keyword) {
        
        List<BlogModel> blogs;

        // Nếu có từ khóa -> Gọi hàm tìm kiếm
        if (keyword != null && !keyword.isEmpty()) {
            blogs = travelService.searchBlogs(keyword);
            model.addAttribute("keyword", keyword); // Truyền lại keyword ra view để hiện trong ô input
        } else {
            // Nếu không có -> Lấy tất cả bài public
            blogs = travelService.getHomeBlogs();
        }

        model.addAttribute("blogs", blogs);
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        
        return "category";
    }
}