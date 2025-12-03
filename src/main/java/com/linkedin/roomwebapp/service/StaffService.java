package com.linkedin.roomwebapp.service;

import com.linkedin.roomwebapp.data.entity.EmployeeEntity;
import com.linkedin.roomwebapp.repository.StaffRepository;
import com.linkedin.roomwebapp.web.model.Staff;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StaffService {

    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository){
        this.staffRepository = staffRepository;
    }

    public List<Staff> getAllStaff(){
        List<EmployeeEntity> entities = this.staffRepository.findAll(); // get all employee entities from the database
        List<Staff> staffList = new ArrayList<>(entities.size()); // preparing a list to hold the converted Staff objects
        entities.forEach(e -> staffList.add(getStaffFromEntity(e))); // converting each EmployeeEntity to Staff and adding to the list
        return staffList; // returning the list of Staff objects
    }

    public Staff getStaffById(UUID id){
        Optional<EmployeeEntity> entity = this.staffRepository.findById(id);
        if(entity.isEmpty()){
            return null; // or throw an exception based on your error handling strategy
        } else {
            return this.getStaffFromEntity(entity.get()); // converting the found entity to Staff and returning it
        }
    }

    public Staff addStaff(Staff staff){
        EmployeeEntity entity = this.getEmployeeEntityFromStaff(staff); // converting Staff to EmployeeEntity
        entity = this.staffRepository.save(entity); // saving the entity to the database
        return this.getStaffFromEntity(entity); // converting the saved entity back to Staff and returning it
    }

    public Staff updateStaff(Staff staff){
        EmployeeEntity entity = this.getEmployeeEntityFromStaff(staff); // converting Staff to EmployeeEntity
        entity = this.staffRepository.save(entity); // saving the updated entity to the database
        return this.getStaffFromEntity(entity); // converting the saved entity back to Staff and returning it
    }

    public void deleteStaff(UUID id){
        this.staffRepository.deleteById(id); // deleting the employee entity by its ID
    }

    private Staff getStaffFromEntity(EmployeeEntity entity){
        return new Staff(entity.getFirstName(), entity.getLastName(), entity.getPosition().toString());
    }

    private EmployeeEntity getEmployeeEntityFromStaff(Staff staff){
        EmployeeEntity entity = new EmployeeEntity();
        entity.setFirstName(staff.getFirstName());
        entity.setLastName(staff.getLastName());
        entity.setPosition(com.linkedin.roomwebapp.data.entity.Position.valueOf(staff.getPosition()));
        return entity;
    }
}
