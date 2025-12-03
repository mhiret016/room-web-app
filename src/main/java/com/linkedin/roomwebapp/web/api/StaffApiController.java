package com.linkedin.roomwebapp.web.api;

import com.linkedin.roomwebapp.service.StaffService;
import com.linkedin.roomwebapp.web.model.Staff;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
public class StaffApiController {

    private final StaffService staffService;

    public StaffApiController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public List<Staff> getAll(){
        return this.staffService.getAllStaff();
    } //this will get a list of all staff members

    @GetMapping("/{id}")
    public Staff getStaff(@PathVariable(name="id") UUID id){
        return this.staffService.getStaffById(id);
    } //this will get staff details by their ID

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Staff addStaff(@RequestBody Staff staff){
        return this.staffService.addStaff(staff);
    } //this will add a new staff member

    @PutMapping("/{id}")
    public Staff updateStaff(@PathVariable(name="id") UUID id, @RequestBody Staff staff){
        return this.staffService.updateStaff(staff);
    } //this will update an existing staff member's details

    @DeleteMapping("/{id}")
    public void deleteStaff(@PathVariable(name="id") UUID id){
        this.staffService.deleteStaff(id);
    } //this will delete a staff member by their ID

}
