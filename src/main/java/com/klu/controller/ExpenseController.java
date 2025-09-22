package com.klu.controller;

import com.klu.entity.Expense;
import com.klu.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // --------------------------
    // CREATE: Add a new expense
    // --------------------------
    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        Double amount = Double.parseDouble(body.get("amount"));
        Long groupId = Long.parseLong(body.get("groupId"));
        Long paidBy = Long.parseLong(body.get("paidBy"));

        Expense savedExpense = expenseService.addExpense(name, amount, groupId, paidBy);
        return ResponseEntity.ok(savedExpense);
    }

    // --------------------------
    // READ: Get all expenses
    // --------------------------
    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    // --------------------------
    // READ: Get expenses by group
    // --------------------------
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<Expense>> getExpensesByGroup(@PathVariable Long groupId) {
        List<Expense> expenses = expenseService.getExpensesByGroup(groupId);
        return ResponseEntity.ok(expenses);
    }

    // --------------------------
    // UPDATE: Update an existing expense
    // --------------------------
    @PutMapping("/{expenseId}")
    public ResponseEntity<Expense> updateExpense(
            @PathVariable Long expenseId,
            @RequestBody Map<String, String> body
    ) {
        String name = body.get("name");
        Double amount = body.get("amount") != null ? Double.parseDouble(body.get("amount")) : null;
        Expense updatedExpense = expenseService.updateExpense(expenseId, name, amount);
        return ResponseEntity.ok(updatedExpense);
    }

    // --------------------------
    // DELETE: Delete an expense
    // --------------------------
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long expenseId) {
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.noContent().build();
    }
}
