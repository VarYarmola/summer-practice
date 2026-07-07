package dev.vorstu.controllers;

import dev.vorstu.dto.Assignation;
import dev.vorstu.service.AssignationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignations")
public class AssignationController {

    private final AssignationService assignationService;

    public AssignationController(AssignationService assignationService) {
        this.assignationService = assignationService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Assignation> getAllAssignations() {
        return assignationService.getAllAssignations();
    }

    @GetMapping(value = "/group/{groupId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Assignation> getAssignationsByGroupId(@PathVariable Long groupId) {
        return assignationService.getAssignationsByGroupId(groupId);
    }

    @GetMapping(value = "/teacher/{teacherId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Assignation> getAssignationsByTeacherId(@PathVariable Long teacherId) {
        return assignationService.getAssignationsByTeacherId(teacherId);
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Assignation assignTeacherToGroup(@Valid @RequestBody Assignation assignationDto) {
        return assignationService.assignTeacherToGroup(assignationDto);
    }

    @DeleteMapping(value = "/group/{groupId}/teacher/{teacherId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String deleteAssignation(@PathVariable Long groupId, @PathVariable Long teacherId) {
        assignationService.deleteAssignation(groupId, teacherId);
        return "Teacher with ID " + teacherId + " was removed from group with ID " + groupId;
    }
}