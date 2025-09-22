package com.klu.service;

import com.klu.entity.Expense;
import com.klu.entity.GroupEntity;
import com.klu.entity.User;
import com.klu.repository.ExpenseRepository;
import com.klu.repository.GroupRepository;
import com.klu.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          GroupRepository groupRepository,
                          UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    // -----------------------
    // Add a new expense to a group
    // -----------------------
    @Transactional
    public Expense addExpense(String name, Double amount, Long groupId, Long paidById) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        User paidBy = userRepository.findById(paidById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Expense expense = new Expense();
        expense.setName(name);
        expense.setAmount(amount);
        expense.setPaidBy(paidBy);

        // Add expense to group (maintains bidirectional link)
        group.addExpense(expense);

        // Optional: Initialize split equally among all group members
        Map<Long, Double> splitMap = new HashMap<>();
        int memberCount = group.getMembers().size();
        if (memberCount > 0) {
            double share = amount / memberCount;
            group.getMembers().forEach(user -> splitMap.put(user.getId(), share));
        }
        expense.setSplit(splitMap);

        return expenseRepository.save(expense);
    }

    // -----------------------
    // Get expenses by group ID
    // -----------------------
    public List<Expense> getExpensesByGroup(Long groupId) {
        return expenseRepository.findByGroupEntityId(groupId);
    }

    // -----------------------
    // Get all expenses
    // -----------------------
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    // -----------------------
    // Update an existing expense
    // -----------------------
    @Transactional
    public Expense updateExpense(Long expenseId, String name, Double amount) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found with ID: " + expenseId));

        if (name != null) expense.setName(name);
        if (amount != null) {
            expense.setAmount(amount);

            // Optional: recalculate split if needed
            Map<Long, Double> splitMap = new HashMap<>();
            int memberCount = expense.getGroupEntity().getMembers().size();
            if (memberCount > 0) {
                double share = amount / memberCount;
                expense.getGroupEntity().getMembers().forEach(user -> splitMap.put(user.getId(), share));
            }
            expense.setSplit(splitMap);
        }

        return expenseRepository.save(expense);
    }

    // -----------------------
    // Delete an expense
    // -----------------------
    public void deleteExpense(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found with ID: " + expenseId));
        expenseRepository.delete(expense);
    }
}
