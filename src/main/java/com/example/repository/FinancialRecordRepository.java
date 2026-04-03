package com.example.repository;

import com.example.entity.FinancialRecord;
import com.example.entity.FinancialRecord.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    @Query("""
        SELECT r FROM FinancialRecord r
        WHERE (:userId IS NULL OR r.user.id = :userId)
          AND (:type   IS NULL OR r.type      = :type)
          AND (:from   IS NULL OR r.date     >= :from)
          AND (:to     IS NULL OR r.date     <= :to)
        ORDER BY r.date DESC
        """)
    Page<FinancialRecord> findAllFiltered(
            @Param("userId") Long userId,
            @Param("type")   RecordType type,
            @Param("from")   LocalDate from,
            @Param("to")     LocalDate to,
            Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumByType(@Param("type") RecordType type);
}