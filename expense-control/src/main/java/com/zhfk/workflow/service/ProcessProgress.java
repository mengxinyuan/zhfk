package com.zhfk.workflow.service;

import lombok.Data;

import java.util.List;

@Data
public class ProcessProgress {
    private String processInstanceId;
    private String processName;
    private String status;
    private int totalActivities;
    private int completedActivities;
    private double completionPercentage;
    private List<String> completedActivityIds;
    private List<String> currentActivityIds;
}
