package br.com.meuportalmei.domain.quote;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface QuoteRepository extends JpaRepository<Quote, UUID> {

    Optional<Quote> findByIdAndMeiId(UUID id, UUID meiId);

    Page<Quote> findByMeiIdOrderByCreatedAtDesc(UUID meiId, Pageable pageable);

    Page<Quote> findByMeiIdAndStatusOrderByCreatedAtDesc(UUID meiId, String status, Pageable pageable);

    @Query("SELECT COUNT(q) FROM Quote q WHERE q.meiId = :meiId AND q.createdAt >= :from AND q.createdAt < :to")
    long countByMeiIdAndCreatedAtBetween(
            @Param("meiId") UUID meiId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to
    );
}
