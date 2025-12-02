package com.complete.java.module4.Model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "comments")
public class CommentModel { // Tên class đã đổi thành CommentModel
    @Id
    private String id;
    private String blogId;
    private String userId;
    private String content;
    private Date timestamp;

    @Transient
    private UserModel user; // Chú ý: Kiểu dữ liệu user ở đây cũng phải là UserModel

    public CommentModel() {}

    // Getters
    public String getId() { return id; }
    public String getBlogId() { return blogId; }
    public String getUserId() { return userId; }
    public String getContent() { return content; }
    public Date getTimestamp() { return timestamp; }
    public UserModel getUser() { return user; } // Trả về UserModel

    // Setters
    public void setId(String id) { this.id = id; }
    public void setBlogId(String blogId) { this.blogId = blogId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setContent(String content) { this.content = content; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    public void setUser(UserModel user) { this.user = user; }
}