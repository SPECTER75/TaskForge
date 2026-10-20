package com.taskforge.model;

public class Task {
    private final int id;
    private final String title;
    private final String type;
    private final String status;
    private final int projectId;
    private final String projectTitle;
    private final int assigneeId;
    private final String assigneeName;

    public Task(int id, String title, String type, String status, int projectId, String projectTitle, int assigneeId, String assigneeName) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.status = status;
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.assigneeId = assigneeId;
        this.assigneeName = assigneeName;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public int getProjectId() { return projectId; }
    public String getProjectTitle() { return projectTitle; }
    public int getAssigneeId() { return assigneeId; }
    public String getAssigneeName() { return assigneeName; }

    public String getTaskIcon() {
        return "BUG".equalsIgnoreCase(type) ? "🐞" : "✨";
    }
}