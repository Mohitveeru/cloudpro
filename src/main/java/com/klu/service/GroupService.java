package com.klu.service;

import com.klu.entity.Expense;
import com.klu.entity.GroupEntity;
import com.klu.entity.User;
import com.klu.repository.GroupRepository;
import com.klu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    // -----------------------
    // Create a new group
    // -----------------------
    public GroupEntity createGroup(String groupName) {
        GroupEntity group = new GroupEntity(groupName);
        return groupRepository.save(group);
    }

    // -----------------------
    // Add a user to a group by userId
    // -----------------------
    @Transactional
    public GroupEntity addUserToGroup(Long groupId, Long userId) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!group.getMembers().contains(user)) {
            group.addMember(user);
        }

        return group;
    }

    // -----------------------
    // Add a user to a group by email
    // -----------------------
    @Transactional
    public GroupEntity addUserToGroupByEmail(Long groupId, String email) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (!group.getMembers().contains(user)) {
            group.addMember(user);
        }

        return group;
    }

    // -----------------------
    // Remove a user from a group
    // -----------------------
    @Transactional
    public GroupEntity removeUserFromGroup(Long groupId, Long userId) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (group.getMembers().contains(user)) {
            group.removeMember(user);
        }

        return group;
    }

    // -----------------------
    // Update the group name
    // -----------------------
    @Transactional
    public GroupEntity updateGroupName(Long groupId, String newName) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        group.setName(newName);
        return group;
    }

    // -----------------------
    // Find a group by ID
    // -----------------------
    public Optional<GroupEntity> findById(Long id) {
        return groupRepository.findById(id);
    }

    // -----------------------
    // Get all groups
    // -----------------------
    public List<GroupEntity> findAllGroups() {
        return groupRepository.findAll();
    }

    // -----------------------
    // Calculate balances for a group
    // -----------------------
    @Transactional(readOnly = true)
    public Map<Long, Double> calculateBalances(Long groupId) {
        GroupEntity group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        Map<Long, Double> balances = new HashMap<>();
        List<Expense> expenses = group.getExpenses();

        // Initialize all members to 0
        group.getMembers().forEach(user -> balances.put(user.getId(), 0.0));

        for (Expense expense : expenses) {
            double amount = expense.getAmount();
            Map<Long, Double> split = expense.getSplit();

            // PaidBy gets +amount
            balances.put(expense.getPaidBy().getId(),
                    balances.get(expense.getPaidBy().getId()) + amount);

            // Everyone in split pays -share
            if (split != null) {
                split.forEach((userId, share) ->
                        balances.put(userId, balances.get(userId) - share)
                );
            }
        }

        return balances;
    }
}
