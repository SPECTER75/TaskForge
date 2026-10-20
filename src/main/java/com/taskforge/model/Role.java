package com.taskforge.model;

public enum Role {
    ADMIN("/admin/"),
    PROJECT_MANAGER("/pm/"),
    TEAM_MEMBER("/member/");

    private final String pathPrefix;

    Role(String pathPrefix) {
        this.pathPrefix = pathPrefix;
    }

    public String getPathPrefix() {
        return pathPrefix;
    }

    public String getHomePath() {
        return pathPrefix + "dashboard.html";
    }
}