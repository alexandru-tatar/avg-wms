package com.hka.wms.repo;

import com.hka.wms.domain.PickTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickTaskRepository extends JpaRepository<PickTask, Long> {
}
