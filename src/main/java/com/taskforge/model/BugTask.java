package com.taskforge.model;

public class BugTask extends Task {
    public BugTask(int id, String title, String status, int projectId, String projectTitle, int assigneeId, String assigneeName) {
        super(id, title, "BUG", status, projectId, projectTitle, assigneeId, assigneeName);
    }

    @Override
    public String getTaskIcon() {
        return "🐞";
    }
}