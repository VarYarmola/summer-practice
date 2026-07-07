package dev.vorstu.controllers;

import dev.vorstu.dto.Group;
import dev.vorstu.dto.Student;
import dev.vorstu.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Group> getAllGroups() {
        return groupService.getAllGroups();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Group getGroupById(@PathVariable Long id) {
        return groupService.getGroupById(id);
    }

    @GetMapping(value = "/{id}/students", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Student> getStudentsByGroupId(@PathVariable Long id) {
        return groupService.getStudentsByGroupId(id);
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Group createGroup(@Valid @RequestBody Group groupDto) {
        return groupService.createGroup(groupDto);
    }

    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Group updateGroup(@PathVariable Long id, @Valid @RequestBody Group groupDto) {
        groupDto.setId(id);
        return groupService.updateGroup(groupDto);
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return "Group with ID " + id + " was deleted";
    }
}