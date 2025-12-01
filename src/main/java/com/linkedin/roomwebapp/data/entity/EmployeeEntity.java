package com.linkedin.roomwebapp.data.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "EMPLOYEES")
public class EmployeeEntity {

    @Id
    @Column(name = "EMPLOYEE_ID")
    private UUID id;     // UUID field to match DB

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "LAST_NAME")
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "POSITION")
    private Position position;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;   // fixed setter
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position =
                position;
    }

    @Override
    public String toString() {
        return "EmployeeEntity{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", position=" + position +
                '}';
    }
}
