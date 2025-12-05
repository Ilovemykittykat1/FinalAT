package com.example.product_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.product_api.model.RestockLog;

@Repository
public interface RestockLogRepository extends JpaRepository<RestockLog, Long> {
}
