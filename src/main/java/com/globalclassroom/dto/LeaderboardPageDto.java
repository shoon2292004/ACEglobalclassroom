package com.globalclassroom.dto;

import java.util.List;

public class LeaderboardPageDto {

    private ClassroomStreamDto classroom;
    private boolean teacherOrOwner;
    private List<GradingPeriodDto> periods;
    private Integer selectedPeriodId;
    private String selectedPeriodLabel;
    private List<LeaderboardEntryDto> podiumTop3;
    private List<LeaderboardEntryDto> standings;
    private Integer currentStudentRank;
    private String currentStudentGapToTop10;
    private String currentStudentPointsDisplay;
    private String currentStudentTop10ThresholdDisplay;
    private int currentStudentProgressPercent;

    public ClassroomStreamDto getClassroom() {
        return classroom;
    }

    public void setClassroom(ClassroomStreamDto classroom) {
        this.classroom = classroom;
    }

    public boolean isTeacherOrOwner() {
        return teacherOrOwner;
    }

    public void setTeacherOrOwner(boolean teacherOrOwner) {
        this.teacherOrOwner = teacherOrOwner;
    }

    public List<GradingPeriodDto> getPeriods() {
        return periods;
    }

    public void setPeriods(List<GradingPeriodDto> periods) {
        this.periods = periods;
    }

    public Integer getSelectedPeriodId() {
        return selectedPeriodId;
    }

    public void setSelectedPeriodId(Integer selectedPeriodId) {
        this.selectedPeriodId = selectedPeriodId;
    }

    public String getSelectedPeriodLabel() {
        return selectedPeriodLabel;
    }

    public void setSelectedPeriodLabel(String selectedPeriodLabel) {
        this.selectedPeriodLabel = selectedPeriodLabel;
    }

    public List<LeaderboardEntryDto> getPodiumTop3() {
        return podiumTop3;
    }

    public void setPodiumTop3(List<LeaderboardEntryDto> podiumTop3) {
        this.podiumTop3 = podiumTop3;
    }

    public List<LeaderboardEntryDto> getStandings() {
        return standings;
    }

    public void setStandings(List<LeaderboardEntryDto> standings) {
        this.standings = standings;
    }

    public Integer getCurrentStudentRank() {
        return currentStudentRank;
    }

    public void setCurrentStudentRank(Integer currentStudentRank) {
        this.currentStudentRank = currentStudentRank;
    }

    public String getCurrentStudentGapToTop10() {
        return currentStudentGapToTop10;
    }

    public void setCurrentStudentGapToTop10(String currentStudentGapToTop10) {
        this.currentStudentGapToTop10 = currentStudentGapToTop10;
    }

    public String getCurrentStudentPointsDisplay() {
        return currentStudentPointsDisplay;
    }

    public void setCurrentStudentPointsDisplay(String currentStudentPointsDisplay) {
        this.currentStudentPointsDisplay = currentStudentPointsDisplay;
    }

    public String getCurrentStudentTop10ThresholdDisplay() {
        return currentStudentTop10ThresholdDisplay;
    }

    public void setCurrentStudentTop10ThresholdDisplay(String currentStudentTop10ThresholdDisplay) {
        this.currentStudentTop10ThresholdDisplay = currentStudentTop10ThresholdDisplay;
    }

    public int getCurrentStudentProgressPercent() {
        return currentStudentProgressPercent;
    }

    public void setCurrentStudentProgressPercent(int currentStudentProgressPercent) {
        this.currentStudentProgressPercent = currentStudentProgressPercent;
    }
}
