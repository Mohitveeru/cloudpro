package com.klu.repository;

import com.klu.entity.Expense;
import com.klu.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Fetch all expenses belonging to a specific group
    List<Expense> findByGroupEntity(GroupEntity groupEntity);

    // OR fetch by group ID directly
    List<Expense> findByGroupEntityId(Long groupId);
}
