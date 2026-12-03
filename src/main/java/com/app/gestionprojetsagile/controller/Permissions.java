package com.app.gestionprojetsagile.controller;

/**
 * Permission rules of the specification (section 7), used in {@code @PreAuthorize}.
 * <ul>
 *   <li>Product Owner: Product Backlog, Epics, User Stories, prioritisation</li>
 *   <li>Scrum Master: sprints</li>
 *   <li>Developers (and Scrum Master for follow-up): tasks</li>
 *   <li>Everyone authenticated: read, User Story status updates, reports</li>
 * </ul>
 */
public final class Permissions {

    public static final String PRODUCT_OWNER = "hasRole('PRODUCT_OWNER')";
    public static final String SCRUM_MASTER = "hasRole('SCRUM_MASTER')";
    public static final String TASK_MANAGER = "hasAnyRole('DEVELOPER', 'SCRUM_MASTER')";

    private Permissions() {
    }
}
