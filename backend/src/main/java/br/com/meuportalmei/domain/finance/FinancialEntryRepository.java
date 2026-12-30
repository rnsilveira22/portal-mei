package br.com.meuportalmei.domain.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface FinancialEntryRepository extends JpaRepository<FinancialEntry, UUID> {

    Optional<FinancialEntry> findByIdAndMeiIdAndDeletedAtIsNull(UUID id, UUID meiId);

    Page<FinancialEntry> findByMeiIdAndDeletedAtIsNullOrderByEntryDateDesc(UUID meiId, Pageable pageable);

    @Query("""
            SELECT e FROM FinancialEntry e
            WHERE e.meiId = :meiId AND e.deletedAt IS NULL
              AND (:type IS NULL OR e.type = :type)
              AND (:from IS NULL OR e.entryDate >= :from)
              AND (:to IS NULL OR e.entryDate <= :to)
            ORDER BY e.entryDate DESC
            """)
    Page<FinancialEntry> search(
            @Param("meiId") UUID meiId,
            @Param("type") String type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable
    );

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0) FROM FinancialEntry e
            WHERE e.meiId = :meiId AND e.deletedAt IS NULL
              AND e.type = :type
              AND e.entryDate >= :from AND e.entryDate <= :to
            """)
    BigDecimal sumByType(
            @Param("meiId") UUID meiId,
            @Param("type") String type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("""
            SELECT COUNT(e) FROM FinancialEntry e
            WHERE e.meiId = :meiId AND e.deletedAt IS NULL
              AND e.entryDate >= :from AND e.entryDate <= :to
            """)
    long countActiveInPeriod(
            @Param("meiId") UUID meiId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
