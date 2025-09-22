package com.klu.repository;

import com.klu.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface GroupRepository extends JpaRepository<GroupEntity, Long> {
}