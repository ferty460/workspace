package com.example.workspace.media_library.repository;

import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MediaRepository extends JpaRepository<Media, Long> {

    @Query(
            value = """
                    SELECT m FROM Media m
                    WHERE (:type IS NULL OR m.type = :type)
                      AND (:query = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(m) FROM Media m
                    WHERE (:type IS NULL OR m.type = :type)
                      AND (:query = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')))
                    """
    )
    Page<Media> search(@Param("type") MediaType type, @Param("query") String query, Pageable pageable);

}
