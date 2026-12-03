package com.app.gestionprojetsagile.service.facade;

import com.app.gestionprojetsagile.dto.response.BurndownResponse;
import com.app.gestionprojetsagile.dto.response.DashboardResponse;
import com.app.gestionprojetsagile.dto.response.SprintHistoryResponse;
import com.app.gestionprojetsagile.dto.response.SprintProgressResponse;

public interface ReportService {

    BurndownResponse burndown(Long sprintId);

    SprintProgressResponse sprintProgress(Long sprintId);

    SprintHistoryResponse sprintHistory(Long productBacklogId);

    DashboardResponse myDashboard();
}
