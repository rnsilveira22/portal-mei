package br.com.meuportalmei.domain.document;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DocumentSequenceRepository extends JpaRepository<DocumentSequence, DocumentSequence.Pk> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM DocumentSequence s WHERE s.meiId = :meiId AND s.docType = :docType AND s.year = :year")
    Optional<DocumentSequence> findForUpdate(
            @Param("meiId") UUID meiId,
            @Param("docType") String docType,
            @Param("year") Integer year
    );
}
