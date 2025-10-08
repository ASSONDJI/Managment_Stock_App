package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.DashboardMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DashboardMetricRepository extends JpaRepository<DashboardMetric, Long> {
}