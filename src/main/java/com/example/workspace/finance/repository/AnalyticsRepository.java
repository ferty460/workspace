package com.example.workspace.finance.repository;

import com.example.workspace.finance.model.Operation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<Operation, Long> {

    @Query(value = """
        SELECT
            date_trunc(CAST(:groupBy AS text), o.created_at) AS period,
            COALESCE(SUM(o.amount), 0) AS amount
        FROM operations o
        JOIN accounts a ON a.id = o.account_id
        WHERE a.owner_id = :ownerId
          AND o.type = :type
          AND o.created_at >= :from
          AND o.created_at < :to
          AND (:accountId IS NULL OR a.id = :accountId)
        GROUP BY 1
        ORDER BY 1
        """, nativeQuery = true)
    List<Object[]> getAmountsByPeriod(
            @Param("ownerId") Long ownerId,
            @Param("type") String type,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("groupBy") String groupBy,
            @Param("accountId") Long accountId
    );

    @Query(value = """
        SELECT
            c.id AS category_id,
            c.name AS category_name,
            COALESCE(SUM(o.amount), 0) AS amount
        FROM operations o
        JOIN accounts a ON a.id = o.account_id
        LEFT JOIN categories c ON c.id = o.category_id
        WHERE a.owner_id = :ownerId
          AND o.type = :type
          AND o.created_at >= :from
          AND o.created_at < :to
          AND (:accountId IS NULL OR a.id = :accountId)
        GROUP BY c.id, c.name
        ORDER BY amount DESC
        """, nativeQuery = true)
    List<Object[]> getAmountsByCategory(
            @Param("ownerId") Long ownerId,
            @Param("type") String type,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("accountId") Long accountId
    );

    @Query(value = """
        SELECT COALESCE(SUM(o.amount), 0)
        FROM operations o
        JOIN accounts a ON a.id = o.account_id
        WHERE a.owner_id = :ownerId
          AND o.type = :type
          AND o.created_at >= :from
          AND o.created_at < :to
          AND (:accountId IS NULL OR a.id = :accountId)
        """, nativeQuery = true)
    BigDecimal getTotal(
            @Param("ownerId") Long ownerId,
            @Param("type") String type,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("accountId") Long accountId
    );

}
