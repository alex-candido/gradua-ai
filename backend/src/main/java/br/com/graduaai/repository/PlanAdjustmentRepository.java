package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanAdjustment;

public interface PlanAdjustmentRepository extends JpaRepository<PlanAdjustment, Long> {
	List<PlanAdjustment> findByPlan(Plan plan);
}
