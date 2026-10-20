package com.taskforge.model;

public class FeatureTask extends Task {
    public FeatureTask(int id, String title, String status, int projectId, String projectTitle, int assigneeId, String assigneeName) {
        super(id, title, "FEATURE", status, projectId, projectTitle, assigneeId, assigneeName);
    }

    @Override
    public String getTaskIcon() {
        return "✨";
    }
}