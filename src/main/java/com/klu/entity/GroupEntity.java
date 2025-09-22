package com.klu.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "group_entity")
public class GroupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // One group → many expenses
    @OneToMany(mappedBy = "groupEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Expense> expenses = new ArrayList<>(); // initialize to avoid null issues

    // Many-to-many with users
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "group_members",
        joinColumns = @JoinColumn(name = "group_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> members = new HashSet<>();

    public GroupEntity() {}

    public GroupEntity(String name) {
        this.name = name;
    }

    // --- Helper methods to maintain both sides ---
    public void addMember(User user) {
        if (user != null) {
            this.members.add(user);
            user.getGroups().add(this);
        }
    }

    public void removeMember(User user) {
        if (user != null) {
            this.members.remove(user);
            user.getGroups().remove(this);
        }
    }

    public void addExpense(Expense expense) {
        if (expense != null) {
            this.expenses.add(expense);
            expense.setGroupEntity(this); // maintain bidirectional link
        }
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Expense> getExpenses() { return expenses; }
    public void setExpenses(List<Expense> expenses) { this.expenses = expenses; }

    public Set<User> getMembers() { return members; }
    public void setMembers(Set<User> members) { this.members = members; }
}
