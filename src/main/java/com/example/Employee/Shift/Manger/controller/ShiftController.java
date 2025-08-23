package com.example.Employee.Shift.Manger.controller;



import lombok.RequiredArgsConstructor;

import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.example.Employee.Shift.Manger.model.Shift;
import com.example.Employee.Shift.Manger.model.User;
import com.example.Employee.Shift.Manger.repository.ShiftRepository;
import com.example.Employee.Shift.Manger.repository.UserRepository;

@Controller
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;
    public ShiftController(ShiftRepository shiftRepository, UserRepository userRepository) {
        this.shiftRepository = shiftRepository;
        this.userRepository = userRepository;
    }
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // This matches the format from <input type="datetime-local">
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        dateFormat.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(dateFormat, true));
    }

    @GetMapping("/admin/shifts")
    public String adminShifts(Model model, Authentication authentication) {
        model.addAttribute("shifts", shiftRepository.findAll());
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("shift", new Shift());
        String email = authentication.getName();
        User admin = userRepository.findByEmail(email).orElse(null);
        model.addAttribute("admin", admin);

        return "admin_shifts";
    }

    @PostMapping("/admin/shifts")
    public String assignShift(@ModelAttribute Shift shift, @RequestParam Long userId,
    		org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            shift.setUser(user);
            shiftRepository.save(shift);
            redirectAttributes.addFlashAttribute("success", "✅ Shift assigned to " + user.getName() + " successfully!");
        }
        return "redirect:/admin/shifts";
    }
    

    @GetMapping("/admin/shifts/delete/{id}")
    public String deleteShift(@PathVariable Long id) {
        shiftRepository.deleteById(id);
        return "redirect:/admin/shifts";
    }

    @GetMapping("/employee/shifts")
    public String employeeShifts(Model model, Authentication auth) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            List<Shift> shifts = shiftRepository.findByUser(user);
            model.addAttribute("shifts", shifts);
            model.addAttribute("employee",user);
        }
        return "employee_shifts";
    }
    
}