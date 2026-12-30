package br.com.meuportalmei.domain.mei;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MeiRepository extends JpaRepository<Mei, UUID> {
    Optional<Mei> findByOwnerUserId(UUID ownerUserId);
}
