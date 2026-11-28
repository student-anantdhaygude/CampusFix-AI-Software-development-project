package com.campusfix.api;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "issues")
public class Issue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 2000) private String description;
    private String location;
    private String reporter;
    private String category;
    private String priority;
    private String status;
    @Column(length = 1500) private String aiSuggestion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; if (status == null) status = "OPEN"; if (priority == null) priority = "MEDIUM"; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public String getLocation(){return location;} public void setLocation(String location){this.location=location;}
    public String getReporter(){return reporter;} public void setReporter(String reporter){this.reporter=reporter;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public String getPriority(){return priority;} public void setPriority(String priority){this.priority=priority;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getAiSuggestion(){return aiSuggestion;} public void setAiSuggestion(String aiSuggestion){this.aiSuggestion=aiSuggestion;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime updatedAt){this.updatedAt=updatedAt;}
}
