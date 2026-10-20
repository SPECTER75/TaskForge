package com.taskforge.model;

public class Project {
    private final int id;
    private final String title;
    private final String description;
    private final String timeline;
    private final int createdBy;

    public Project(int id, String title, String description, String timeline, int createdBy) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.timeline = timeline;
        this.createdBy = createdBy;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTimeline() { return timeline; }
    public int getCreatedBy() { return createdBy; }
}