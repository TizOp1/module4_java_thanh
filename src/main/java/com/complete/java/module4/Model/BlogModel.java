package com.complete.java.module4.Model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "blogs")
public class BlogModel { // Tên class đã đổi thành BlogModel
    @Id
    private String id;
    private String title;
    private String shortDescription;
    private String longDescription;
    private List<String> images;
    private Date publishDate;
    private String location;
    private String authorId;
    private boolean isPublic;

    @Transient
    private String authorName; 
    
    @Transient 
    private int commentCount;

    public BlogModel() {}

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getShortDescription() { return shortDescription; }
    public String getLongDescription() { return longDescription; }
    public List<String> getImages() { return images; }
    public Date getPublishDate() { return publishDate; }
    public String getLocation() { return location; }
    public String getAuthorId() { return authorId; }
    public boolean isPublic() { return isPublic; }
    public String getAuthorName() { return authorName; }
    public int getCommentCount() { return commentCount; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }
    public void setLongDescription(String longDescription) { this.longDescription = longDescription; }
    public void setImages(List<String> images) { this.images = images; }
    public void setPublishDate(Date publishDate) { this.publishDate = publishDate; }
    public void setLocation(String location) { this.location = location; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }
}