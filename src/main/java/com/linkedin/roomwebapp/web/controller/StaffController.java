package com.linkedin.roomwebapp.web.controller;

import com.linkedin.roomwebapp.repository.StaffRepository;
import com.linkedin.roomwebapp.web.model.Staff;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.linkedin.roomwebapp.data.entity.EmployeeEntity;

import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final StaffRepository staffRepository;

    public StaffController(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @GetMapping
    public String getStaffPage(Model model) {

        List<EmployeeEntity> staffEntities = staffRepository.findAll(); // this
        List<Staff> staff = staffEntities.stream()
                .map(e -> new Staff(
                        e.getFirstName(),
                        e.getLastName(),
                        e.getPosition().toString()
                ))
                .toList();
        model.addAttribute("staff", staff);

        return "staff";
    }
}
