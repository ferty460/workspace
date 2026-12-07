package com.example.workspace.media_library.repository;

import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {

    Page<Media> findAllByType(MediaType type, Pageable pageable);

}