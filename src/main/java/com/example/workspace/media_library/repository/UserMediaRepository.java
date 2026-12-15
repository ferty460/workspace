package com.example.workspace.media_library.repository;

import com.example.workspace.media_library.model.media.MediaStatus;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.UserMedia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserMediaRepository extends JpaRepository<UserMedia, Long> {

    @Query("SELECT um FROM UserMedia um JOIN FETCH um.media m WHERE um.id = :id AND um.user.id = :userId")
    Optional<UserMedia> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query(
            value = """
                    SELECT um FROM UserMedia um JOIN FETCH um.media m
                    WHERE um.user.id = :userId
                      AND (:status IS NULL OR um.status = :status)
                      AND (:mediaType IS NULL OR m.type = :mediaType)
                      AND (:query = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(um) FROM UserMedia um JOIN um.media m
                    WHERE um.user.id = :userId
                      AND (:status IS NULL OR um.status = :status)
                      AND (:mediaType IS NULL OR m.type = :mediaType)
                      AND (:query = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')))
                    """
    )
    Page<UserMedia> search(
            @Param("userId") Long userId,
            @Param("status") MediaStatus status,
            @Param("mediaType") MediaType mediaType,
            @Param("query") String query, Pageable pageable
    );

    boolean existsByUserIdAndMediaId(Long userId, Long mediaId);

}
