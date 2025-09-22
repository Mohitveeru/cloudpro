package com.klu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.entity.Settlement;
import com.klu.entity.GroupEntity;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByGroupEntity(GroupEntity groupEntity);
}
