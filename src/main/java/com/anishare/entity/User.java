package com.anishare.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Schema(description = "用户实体类")
@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true)
    private String username;
    @Column(nullable=false)
    private String password;
    @Schema(nullable = true, description = "用户头像，可以为null")
    private String avatar;
    @Schema(nullable = true, description = "用户简介，可以为null")
    private String bio;
    @Column(nullable=false)
    private String role; // ROLE_USER 或 ROLE_ADMIN
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;


    @ManyToMany
    @JsonIgnore
    @JoinTable(name="image_likes",
            joinColumns = @JoinColumn(name="user_id"),
            inverseJoinColumns = @JoinColumn(name="image_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"id"})
    )
    private Set<ImageEntity> likedImages=new HashSet<>();



}
