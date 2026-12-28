package br.com.meuportalmei.domain.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    Optional<Subscription> findFirstByMeiIdAndStatusOrderByStartedAtDesc(UUID meiId, String status);
}
