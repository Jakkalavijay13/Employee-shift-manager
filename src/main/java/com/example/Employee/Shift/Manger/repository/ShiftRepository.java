package com.example.Employee.Shift.Manger.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Employee.Shift.Manger.model.Shift;
import com.example.Employee.Shift.Manger.model.User;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByUser(User user);
}
