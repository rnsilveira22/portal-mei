package br.com.meuportalmei.domain.receipt;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {

    Optional<Receipt> findByIdAndMeiId(UUID id, UUID meiId);

    Page<Receipt> findByMeiIdOrderByIssuedAtDesc(UUID meiId, Pageable pageable);

    @Query("SELECT COUNT(r) FROM Receipt r WHERE r.meiId = :meiId AND r.issuedAt >= :from AND r.issuedAt <= :to")
    long countByMeiIdAndIssuedAtBetween(
            @Param("meiId") UUID meiId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
