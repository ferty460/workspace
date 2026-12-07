package com.example.workspace.media_library.repository;

import com.example.workspace.media_library.model.progress.MediaProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaProgressRepository extends JpaRepository<MediaProgress, Long> {
}