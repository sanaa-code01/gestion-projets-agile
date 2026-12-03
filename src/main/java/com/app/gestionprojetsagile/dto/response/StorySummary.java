package com.app.gestionprojetsagile.dto.response;

import com.app.gestionprojetsagile.enums.Status;

public record StorySummary(Long id, String title, int storyPoints, Status status) {
}
