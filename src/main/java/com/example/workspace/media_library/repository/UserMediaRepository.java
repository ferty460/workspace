package com.example.workspace.media_library.repository;

import com.example.workspace.media_library.model.media.UserMedia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserMediaRepository extends JpaRepository<UserMedia, Long> {

    @Query("""
        SELECT um FROM UserMedia um
        JOIN FETCH um.media m
        LEFT JOIN FETCH um.progressList p
        WHERE um.user.id = :userId
    """)
    Page<UserMedia> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("""
        SELECT um FROM UserMedia um
        JOIN FETCH um.media m
        LEFT JOIN FETCH um.progressList p
        WHERE um.id = :id AND um.user.id = :userId
    """)
    Optional<UserMedia> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    boolean existsByUserIdAndMediaId(Long userId, Long mediaId);

    Optional<UserMedia> findByUserIdAndMediaId(Long userId, Long mediaId);

}