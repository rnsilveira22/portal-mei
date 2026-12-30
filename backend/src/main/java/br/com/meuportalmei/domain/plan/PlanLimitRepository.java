package br.com.meuportalmei.domain.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanLimitRepository extends JpaRepository<PlanLimit, UUID> {
    List<PlanLimit> findByPlanCode(String planCode);
}
