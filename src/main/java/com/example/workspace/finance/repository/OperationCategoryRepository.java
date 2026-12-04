package com.example.workspace.finance.repository;

import com.example.workspace.finance.model.OperationCategory;
import com.example.workspace.finance.model.OperationType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperationCategoryRepository extends JpaRepository<OperationCategory, Long> {

    List<OperationCategory> findAllByOwnerIdAndType(Long ownerId, OperationType type, Sort sort);

    List<OperationCategory> findAllByOwnerId(Long ownerId, Sort sort);

    Optional<OperationCategory> findByIdAndOwnerId(Long id, Long ownerId);

    boolean existsByOwnerIdAndNameIgnoreCaseAndType(Long ownerId, String name, OperationType type);

    long countByOwnerId(Long userId);

}
