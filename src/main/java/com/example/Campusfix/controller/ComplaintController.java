
package com.example.Campusfix.controller;

import com.example.Campusfix.model.Complaint;
import com.example.Campusfix.service.ComplaintService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ComplaintController {

    private final ComplaintService service;

    public ComplaintController(ComplaintService service) {
        this.service = service;
    }

    @GetMapping("/complaints")
    public String showComplaints(Model model) {
        model.addAttribute("complaints",
                service.getAllComplaints());
        return "complaints";
    }

    @GetMapping("/complaints/new")
    public String newComplaint(Model model) {
        model.addAttribute("complaint", new Complaint());
        return "complaint-form";
    }

    @PostMapping("/complaints/save")
    public String saveComplaint(
            @ModelAttribute Complaint complaint) {
        service.saveComplaint(complaint);
        return "redirect:/complaints";
    }

    @PostMapping("/complaints/update-status/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Complaint complaint = service.getComplaintById(id);

        if (complaint != null) {
            complaint.setStatus(status);
            service.saveComplaint(complaint);
        }

        return "redirect:/complaints";
    }

    @PostMapping("/complaints/delete/{id}")
    public String deleteComplaint(@PathVariable Long id) {
        service.deleteComplaint(id);
        return "redirect:/complaints";
    }
}
