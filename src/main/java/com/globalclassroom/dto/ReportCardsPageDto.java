package com.globalclassroom.dto;

import java.util.List;

public class ReportCardsPageDto {

    private ClassroomStreamDto classroom;
    private boolean teacherOrOwner;
    private boolean owner;
    private List<GradingPeriodDto> periods;
    private GradingPeriodDto selectedPeriod;
    private List<ReportCardDto> reportCards;
    private int draftCount;
    private int publishedCount;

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

    public boolean isOwner() {
        return owner;
    }

    public void setOwner(boolean owner) {
        this.owner = owner;
    }

    public List<GradingPeriodDto> getPeriods() {
        return periods;
    }

    public void setPeriods(List<GradingPeriodDto> periods) {
        this.periods = periods;
    }

    public GradingPeriodDto getSelectedPeriod() {
        return selectedPeriod;
    }

    public void setSelectedPeriod(GradingPeriodDto selectedPeriod) {
        this.selectedPeriod = selectedPeriod;
    }

    public List<ReportCardDto> getReportCards() {
        return reportCards;
    }

    public void setReportCards(List<ReportCardDto> reportCards) {
        this.reportCards = reportCards;
    }

    public int getDraftCount() {
        return draftCount;
    }

    public void setDraftCount(int draftCount) {
        this.draftCount = draftCount;
    }

    public int getPublishedCount() {
        return publishedCount;
    }

    public void setPublishedCount(int publishedCount) {
        this.publishedCount = publishedCount;
    }
}
