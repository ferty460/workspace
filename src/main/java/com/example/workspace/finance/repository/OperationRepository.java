package com.example.workspace.finance.repository;

import com.example.workspace.finance.model.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OperationRepository extends JpaRepository<Operation, Long> {

    @Query("""
        SELECT o FROM Operation o
        JOIN o.account a
        WHERE a.owner.id = :ownerId
          AND (:accountId IS NULL OR a.id = :accountId)
    """)
    Page<Operation> findAllByOwner(
            @Param("ownerId") Long ownerId,
            @Param("accountId") Long accountId,
            Pageable pageable
    );

    @Query("""
        SELECT o FROM Operation o
        JOIN FETCH o.account a
        WHERE o.id = :id AND a.owner.id = :ownerId
    """)
    Optional<Operation> findByIdAndAccountOwnerId(
            @Param("id") Long id,
            @Param("ownerId") Long ownerId
    );

    @Query("""
        SELECT o FROM Operation o
        JOIN o.account a
        WHERE a.id = :accountId AND a.owner.id = :ownerId
    """)
    Page<Operation> findAllByAccountAndOwner(
            @Param("accountId") Long accountId,
            @Param("ownerId") Long ownerId,
            Pageable pageable
    );

    @Modifying
    @Query("DELETE FROM Operation o WHERE o.account.id = :accountId")
    void deleteByAccountId(@Param("accountId") Long accountId);

    long countByAccountId(Long accountId);

    @Modifying
    @Query("UPDATE Operation o SET o.category = null WHERE o.category.id = :categoryId")
    void detachCategory(@Param("categoryId") Long categoryId);

}
