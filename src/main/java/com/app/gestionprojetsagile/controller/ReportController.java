package com.app.gestionprojetsagile.controller;

import com.app.gestionprojetsagile.dto.response.BurndownResponse;
import com.app.gestionprojetsagile.dto.response.DashboardResponse;
import com.app.gestionprojetsagile.dto.response.SprintHistoryResponse;
import com.app.gestionprojetsagile.dto.response.SprintProgressResponse;
import com.app.gestionprojetsagile.service.facade.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Suivi et reporting")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sprints/{id}/burndown")
    public BurndownResponse burndown(@PathVariable Long id) {
        return reportService.burndown(id);
    }

    @GetMapping("/sprints/{id}/progress")
    public SprintProgressResponse progress(@PathVariable Long id) {
        return reportService.sprintProgress(id);
    }

    @GetMapping("/backlogs/{id}/history")
    public SprintHistoryResponse history(@PathVariable Long id) {
        return reportService.sprintHistory(id);
    }

    @GetMapping("/dashboard/me")
    public DashboardResponse dashboard() {
        return reportService.myDashboard();
    }
}
