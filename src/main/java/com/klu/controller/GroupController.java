package com.klu.controller;

import com.klu.entity.GroupEntity;
import com.klu.entity.User;
import com.klu.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    // -----------------------
    // Create a new group
    // -----------------------
    @PostMapping
    public ResponseEntity<GroupDTO> createGroup(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        GroupEntity group = groupService.createGroup(name);
        return ResponseEntity.ok(new GroupDTO(group));
    }

    // -----------------------
    // Get all groups
    // -----------------------
    @GetMapping
    public ResponseEntity<List<GroupDTO>> getAllGroups() {
        List<GroupEntity> groups = groupService.findAllGroups();
        List<GroupDTO> dtos = groups.stream().map(GroupDTO::new).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // -----------------------
    // Get a group by ID
    // -----------------------
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupDTO> getGroupById(@PathVariable Long groupId) {
        return groupService.findById(groupId)
                .map(group -> ResponseEntity.ok(new GroupDTO(group)))
                .orElse(ResponseEntity.notFound().build());
    }

    // -----------------------
    // Update group name
    // -----------------------
    @PutMapping("/{groupId}")
    public ResponseEntity<GroupDTO> updateGroupName(
            @PathVariable Long groupId,
            @RequestBody Map<String, String> body) {
        String newName = body.get("name");
        if (newName == null || newName.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        GroupEntity updatedGroup = groupService.updateGroupName(groupId, newName);
        return ResponseEntity.ok(new GroupDTO(updatedGroup));
    }

    // -----------------------
    // Add a member to group
    // -----------------------
    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupDTO> addMember(
            @PathVariable Long groupId,
            @RequestBody Map<String, String> body) { 
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        GroupEntity group = groupService.addUserToGroupByEmail(groupId, email);
        return ResponseEntity.ok(new GroupDTO(group));
    }

    // -----------------------
    // Remove a member from group
    // -----------------------
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<GroupDTO> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long userId) {
        GroupEntity group = groupService.removeUserFromGroup(groupId, userId);
        return ResponseEntity.ok(new GroupDTO(group));
    }

    // -----------------------
    // NEW: Get balances for a group
    // -----------------------
    @GetMapping("/{groupId}/balances")
    public ResponseEntity<Map<Long, Double>> getBalances(@PathVariable Long groupId) {
        Map<Long, Double> balances = groupService.calculateBalances(groupId);
        return ResponseEntity.ok(balances);
    }

    // -----------------------
    // DTO class to avoid recursion
    // -----------------------
    public static class GroupDTO {
        private Long id;
        private String name;
        private List<MemberDTO> members;

        public GroupDTO(GroupEntity group) {
            this.id = group.getId();
            this.name = group.getName();
            this.members = group.getMembers().stream()
                    .map(MemberDTO::new)
                    .collect(Collectors.toList());
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public List<MemberDTO> getMembers() { return members; }
    }

    public static class MemberDTO {
        private Long id;
        private String username;
        private String email;

        public MemberDTO(User user) {
            this.id = user.getId();
            this.username = user.getUsername();
            this.email = user.getEmail();
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
    }
}
