package com.klu.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double amount;

    @ManyToOne
    @JoinColumn(name = "group_id") // foreign key
    @JsonBackReference // prevents infinite recursion with GroupEntity
    private GroupEntity groupEntity;

    @ManyToOne
    @JoinColumn(name = "paid_by")
    private User paidBy;

    @ElementCollection
    @CollectionTable(name = "expense_split", joinColumns = @JoinColumn(name = "expense_id"))
    @MapKeyColumn(name = "user_id")
    @Column(name = "amount")
    private Map<Long, Double> split = new HashMap<>();

    // Constructors
    public Expense() {}

    public Expense(String name, Double amount, GroupEntity groupEntity, User paidBy) {
        this.name = name;
        this.amount = amount;
        setGroupEntity(groupEntity); // maintain bidirectional relationship
        this.paidBy = paidBy;
    }

    // --- Helper method to set group safely ---
    public void assignGroup(GroupEntity group) {
        if (group != null) {
            this.groupEntity = group;
            if (!group.getExpenses().contains(this)) {
                group.getExpenses().add(this);
            }
        }
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public GroupEntity getGroupEntity() { return groupEntity; }
    public void setGroupEntity(GroupEntity groupEntity) {
        this.groupEntity = groupEntity;
        if (groupEntity != null && !groupEntity.getExpenses().contains(this)) {
            groupEntity.getExpenses().add(this);
        }
    }

    public User getPaidBy() { return paidBy; }
    public void setPaidBy(User paidBy) { this.paidBy = paidBy; }

    public Map<Long, Double> getSplit() { return split; }
    public void setSplit(Map<Long, Double> split) { this.split = split; }
}
