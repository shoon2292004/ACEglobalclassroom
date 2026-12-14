package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.GradeCellDto;
import com.globalclassroom.dto.GradeHistoryEntryDto;
import com.globalclassroom.dto.GradebookColumnDto;
import com.globalclassroom.dto.GradebookRowDto;
import com.globalclassroom.dto.GradesPageDto;
import com.globalclassroom.dto.GradingPeriodDto;
import com.globalclassroom.dto.GradingPeriodFormModel;
import com.globalclassroom.dto.LeaderboardEntryDto;
import com.globalclassroom.dto.LeaderboardPageDto;
import com.globalclassroom.dto.ReportCardDto;
import com.globalclassroom.dto.ReportCardItemDto;
import com.globalclassroom.dto.ReportCardUpdateFormModel;
import com.globalclassroom.dto.ReportCardsPageDto;
import com.globalclassroom.dto.IncompleteAssignmentDto;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.ClassroomReportBranding;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.GradingPeriod;
import com.globalclassroom.entity.GradingPeriodStatus;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.ReportCard;
import com.globalclassroom.entity.ReportCardItem;
import com.globalclassroom.entity.ReportCardStatus;
import com.globalclassroom.entity.Submission;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.exception.IncompleteGradesException;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.repository.AssignmentRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.ClassroomReportBrandingRepository;
import com.globalclassroom.repository.GradingRepository;
import com.globalclassroom.repository.UserPreferenceRepository;
import com.globalclassroom.model.ClassroomReportBrandingFormModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class GradingServiceImpl implements GradingService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Rangoon");
    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.ENGLISH);

    private final GradingRepository gradingRepository;
    private final ClassroomReportBrandingRepository brandingRepository;
    private final AssignmentRepository assignmentRepository;
    private final ClassroomRepository classroomRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final ClassroomMapper classroomMapper;
    private final NotificationService notificationService;

    @Autowired
    public GradingServiceImpl(GradingRepository gradingRepository,
                              ClassroomReportBrandingRepository brandingRepository,
                              AssignmentRepository assignmentRepository,
                              ClassroomRepository classroomRepository,
                              ClassroomMemberRepository classroomMemberRepository,
                              UserPreferenceRepository userPreferenceRepository,
                              ClassroomMapper classroomMapper,
                              NotificationService notificationService) {
        this.gradingRepository = gradingRepository;
        this.brandingRepository = brandingRepository;
        this.assignmentRepository = assignmentRepository;
        this.classroomRepository = classroomRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.classroomMapper = classroomMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public GradesPageDto getGradesPage(Integer classroomId, Integer actorUserId) {
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember actorMember = requireActiveMember(classroomId, actorUserId);
        ClassroomMemberRole role = actorMember.getRole();
        boolean isTeacherOrOwner = role == ClassroomMemberRole.OWNER || role == ClassroomMemberRole.TEACHER;
        boolean isOwner = role == ClassroomMemberRole.OWNER;
        ZoneId actorZone = resolveUserZone(actorUserId);

        ClassroomStreamDto streamDto = classroomMapper.toStreamDto(classroom, role);
        List<Assignment> allAssignments = assignmentRepository.findByClassroomId(classroomId);
        List<AssignmentStudentRecord> allRecords = gradingRepository.findRecordsByClassroomId(classroomId);
        Map<String, AssignmentStudentRecord> recordByStudentAndAssignment = indexRecords(allRecords);
        List<Assignment> assignments = isTeacherOrOwner
                ? allAssignments
                : allAssignments.stream()
                        .filter(a -> recordByStudentAndAssignment.containsKey(key(actorUserId, a.getId())))
                        .toList();
        Set<Integer> historyRecordIds = new HashSet<>(gradingRepository.findGradeHistoryRecordIdsByClassroomId(classroomId));

        List<ClassroomMember> allStudents = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
        allStudents.sort(Comparator.comparing(m -> safeLower(m.getUser().getFullName())));

        List<ClassroomMember> visibleStudents = isTeacherOrOwner ? allStudents : List.of(actorMember);

        List<GradebookColumnDto> columns = new ArrayList<>();
        List<Double> colAvgPercentages = new ArrayList<>();
        for (Assignment a : assignments) {
            GradebookColumnDto col = new GradebookColumnDto();
            col.setAssignmentId(a.getId());
            col.setTitle(a.getTitle());
            col.setDueFormatted(a.getDueAtUtc() != null
                    ? "Due " + SHORT_DATE_FMT.format(a.getDueAtUtc().atZone(actorZone))
                    : "No due date");
            BigDecimal maxScore = a.getMaxScore() != null ? a.getMaxScore() : new BigDecimal("100");
            col.setMaxScoreDisplay(formatDecimal(maxScore));
            col.setCanManage(canManageAssignment(a, role, actorUserId));
            col.setAuthorName(a.getCreatedBy() != null ? a.getCreatedBy().getFullName() : "Teacher");

            BigDecimal sumEarned = BigDecimal.ZERO;
            int gradedCount = 0;
            for (ClassroomMember stu : allStudents) {
                AssignmentStudentRecord rec = recordByStudentAndAssignment.get(key(stu.getUser().getId(), a.getId()));
                if (rec != null && rec.getStatus() == RecordStatus.GRADED && rec.getFinalSubmission() != null
                        && rec.getFinalSubmission().getPointsEarned() != null) {
                    sumEarned = sumEarned.add(rec.getFinalSubmission().getPointsEarned());
                    gradedCount++;
                }
            }
            if (gradedCount > 0 && maxScore.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal avgEarned = sumEarned.divide(BigDecimal.valueOf(gradedCount), 1, RoundingMode.HALF_UP);
                double avgPct = avgEarned.multiply(BigDecimal.valueOf(100))
                        .divide(maxScore, 1, RoundingMode.HALF_UP).doubleValue();
                col.setClassAverageDisplay(formatDecimal(avgEarned) + " / " + formatDecimal(maxScore));
                col.setClassAveragePercent(String.format(Locale.ENGLISH, "%.1f%%", avgPct));
                colAvgPercentages.add(avgPct);
            } else {
                col.setClassAverageDisplay("—");
                col.setClassAveragePercent("—");
            }
            columns.add(col);
        }

        List<GradebookRowDto> rows = new ArrayList<>();
        for (ClassroomMember stu : visibleStudents) {
            User stuUser = stu.getUser();
            GradebookRowDto row = new GradebookRowDto();
            row.setStudentId(stuUser.getId());
            row.setStudentName(stuUser.getFullName());
            row.setStudentEmail(stuUser.getEmail());
            row.setAvatarInitials(buildInitials(stuUser.getFullName()));

            BigDecimal totalEarned = BigDecimal.ZERO;
            BigDecimal totalPossible = BigDecimal.ZERO;
            int gradedCount = 0;
            int missingCount = 0;
            List<GradeCellDto> cells = new ArrayList<>();

            for (Assignment a : assignments) {
                AssignmentStudentRecord rec = recordByStudentAndAssignment.get(key(stuUser.getId(), a.getId()));
                GradeCellDto cell = new GradeCellDto();
                cell.setAssignmentId(a.getId());
                BigDecimal maxScore = a.getMaxScore() != null ? a.getMaxScore() : new BigDecimal("100");
                cell.setMaxScoreDisplay(formatDecimal(maxScore));
                cell.setCanManage(canManageAssignment(a, role, actorUserId));

                if (rec == null) {
                    cell.setStatus("NOT_ASSIGNED");
                    cell.setStatusLabel("—");
                    cell.setScoreDisplay("—");
                } else {
                    cell.setRecordId(rec.getId());
                    cell.setHasHistory(historyRecordIds.contains(rec.getId()));
                    Submission sub = rec.getFinalSubmission();
                    if (sub != null) {
                        cell.setSubmissionId(sub.getId());
                        cell.setGradeFeedback(sub.getGradeFeedback());
                    }
                    RecordStatus st = rec.getStatus();
                    cell.setStatus(st.name());

                    if (st == RecordStatus.EXCUSED) {
                        cell.setExcused(true);
                        cell.setStatusLabel("Excused");
                        cell.setScoreDisplay("Excused");
                    } else if (st == RecordStatus.GRADED) {
                        BigDecimal pts = (sub != null && sub.getPointsEarned() != null)
                                ? sub.getPointsEarned()
                                : BigDecimal.ZERO;
                        cell.setGraded(true);
                        cell.setHasHistory(cell.isHasHistory() || sub != null);
                        cell.setStatusLabel("Graded");
                        cell.setPointsEarnedDisplay(formatDecimal(pts));
                        cell.setScoreDisplay(formatDecimal(pts) + " / " + formatDecimal(maxScore));
                        if (maxScore.compareTo(BigDecimal.ZERO) > 0) {
                            cell.setPercentage(pts.multiply(BigDecimal.valueOf(100))
                                    .divide(maxScore, 1, RoundingMode.HALF_UP).doubleValue());
                        }
                        totalEarned = totalEarned.add(pts);
                        totalPossible = totalPossible.add(maxScore);
                        gradedCount++;
                    } else if (st == RecordStatus.MISSING) {
                        cell.setMissing(true);
                        cell.setStatusLabel("Missing");
                        cell.setScoreDisplay("Missing");
                        missingCount++;
                    } else if (st == RecordStatus.TURNED_IN
                            || st == RecordStatus.TURNED_IN_LATE
                            || st == RecordStatus.SUBMITTED) {
                        cell.setTurnedIn(true);
                        cell.setStatusLabel("Turned in");
                        cell.setScoreDisplay("Turned in");
                    } else {
                        cell.setStatusLabel("Assigned");
                        cell.setScoreDisplay("Assigned");
                    }
                }
                cells.add(cell);
            }

            row.setCells(cells);
            row.setGradedCount(gradedCount);
            row.setMissingCount(missingCount);
            row.setTotalEarnedDisplay(formatDecimal(totalEarned));
            row.setTotalPossibleDisplay(formatDecimal(totalPossible));

            if (totalPossible.compareTo(BigDecimal.ZERO) > 0) {
                double pct = totalEarned.multiply(BigDecimal.valueOf(100))
                        .divide(totalPossible, 1, RoundingMode.HALF_UP).doubleValue();
                row.setOverallPercentage(pct);
                row.setOverallPercentDisplay(String.format(Locale.ENGLISH, "%.1f%%", pct));
                row.setOverallLetterGrade(resolveLetterGrade(pct));
            } else {
                row.setOverallPercentage(null);
                row.setOverallPercentDisplay("—");
                row.setOverallLetterGrade("—");
            }
            rows.add(row);
        }

        GradesPageDto page = new GradesPageDto();
        page.setClassroom(streamDto);
        page.setTeacherOrOwner(isTeacherOrOwner);
        page.setOwner(isOwner);
        page.setEnrolledCount(allStudents.size());
        page.setColumns(columns);
        page.setRows(rows);
        if (!colAvgPercentages.isEmpty()) {
            double avgAll = colAvgPercentages.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            page.setOverallClassAverageDisplay(String.format(Locale.ENGLISH, "%.1f%%", avgAll));
        } else {
            page.setOverallClassAverageDisplay("—");
        }
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportGradesCsv(Integer classroomId, Integer actorUserId) {
        ClassroomMember member = requireTeacherOrOwner(classroomId, actorUserId);
        GradesPageDto page = getGradesPage(classroomId, member.getUser().getId());

        StringBuilder sb = new StringBuilder();
        sb.append("Student Name,Email");
        for (GradebookColumnDto col : page.getColumns()) {
            sb.append(",").append(escapeCsv(col.getTitle() + " (/" + col.getMaxScoreDisplay() + ")"));
        }
        sb.append(",Overall %,Letter Grade\n");

        for (GradebookRowDto row : page.getRows()) {
            sb.append(escapeCsv(row.getStudentName()))
                    .append(",").append(escapeCsv(row.getStudentEmail()));
            for (GradeCellDto cell : row.getCells()) {
                String val = cell.isGraded() ? cell.getPointsEarnedDisplay() : cell.getStatusLabel();
                sb.append(",").append(escapeCsv(val));
            }
            sb.append(",").append(escapeCsv(row.getOverallPercentDisplay()))
                    .append(",").append(escapeCsv(row.getOverallLetterGrade()))
                    .append("\n");
        }
        return sb.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeHistoryEntryDto> getGradeHistory(Integer submissionId, Integer actorUserId) {
        if (submissionId == null) {
            throw new IllegalArgumentException("Submission ID is required.");
        }
        Submission submission = assignmentRepository.findSubmissionByIdWithAssignment(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        Integer classroomId = submission.getAssignment().getClassroom().getId();
        ClassroomMember member = requireActiveMember(classroomId, actorUserId);
        Assignment assignment = submission.getAssignment();
        boolean canViewAsTeacher = member.getRole() == ClassroomMemberRole.OWNER
                || (member.getRole() == ClassroomMemberRole.TEACHER
                    && canManageAssignment(assignment, member.getRole(), actorUserId));
        boolean isOwnSubmission = submission.getStudent() != null
                && submission.getStudent().getId().equals(actorUserId);
        if (!canViewAsTeacher && !isOwnSubmission) {
            throw new SecurityException("You are not authorized to view this grade history.");
        }

        ZoneId zone = resolveUserZone(actorUserId);
        List<GradeChangeHistory> entries = gradingRepository.findGradeHistoryBySubmissionId(submissionId);
        List<GradeHistoryEntryDto> result = new ArrayList<>();
        for (GradeChangeHistory h : entries) {
            GradeHistoryEntryDto dto = new GradeHistoryEntryDto();
            dto.setId(h.getId());
            dto.setOldPointsDisplay(h.getOldPoints() != null ? formatDecimal(h.getOldPoints()) : "—");
            dto.setNewPointsDisplay(h.getNewPoints() != null ? formatDecimal(h.getNewPoints()) : "—");
            dto.setChangedByName(h.getChangedBy() != null ? h.getChangedBy().getFullName() : "Teacher");
            dto.setAssignmentTitle(assignment.getTitle());
            dto.setReason(h.getReason());
            dto.setOldStatus(h.getOldStatus());
            dto.setNewStatus(h.getNewStatus());
            dto.setChangedAtFormatted(h.getChangedAtUtc() != null
                    ? DATE_TIME_FMT.format(h.getChangedAtUtc().atZone(zone))
                    : "");
            result.add(dto);
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeHistoryEntryDto> getRecordGradeHistory(Integer recordId, Integer actorUserId) {
        AssignmentStudentRecord record = assignmentRepository.findRecordById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        ClassroomMember member = requireActiveMember(record.getAssignment().getClassroom().getId(), actorUserId);
        boolean allowed = member.getRole() == ClassroomMemberRole.OWNER
                || (member.getRole() == ClassroomMemberRole.TEACHER
                    && canManageAssignment(record.getAssignment(), member.getRole(), actorUserId))
                || (member.getRole() == ClassroomMemberRole.STUDENT
                    && record.getStudent().getId().equals(actorUserId));
        if (!allowed) throw new SecurityException("You are not authorized to view this grade history.");
        ZoneId zone = resolveUserZone(actorUserId);
        List<GradeHistoryEntryDto> entries = new ArrayList<>();
        Map<Integer, GradeChangeHistory> historyById = new java.util.LinkedHashMap<>();
        for (GradeChangeHistory history : gradingRepository.findGradeHistoryByRecordId(recordId)) {
            historyById.put(history.getId(), history);
        }
        if (record.getFinalSubmission() != null) {
            for (GradeChangeHistory history : gradingRepository.findGradeHistoryBySubmissionId(record.getFinalSubmission().getId())) {
                historyById.putIfAbsent(history.getId(), history);
            }
        }
        for (GradeChangeHistory history : historyById.values()) {
            entries.add(toGradeHistoryDto(history, record.getAssignment().getTitle(), zone));
        }
        return entries;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeHistoryEntryDto> getReportCardGradeHistory(Integer reportCardId, Integer actorUserId) {
        ReportCard card = gradingRepository.findReportCardByIdWithItems(reportCardId)
                .orElseThrow(() -> new IllegalArgumentException("Report card not found."));
        Integer classroomId = card.getGradingPeriod().getClassroom().getId();
        requireOwner(classroomId, actorUserId);
        List<AssignmentStudentRecord> records = gradingRepository.findRecordsByClassroomId(classroomId);
        Map<Integer, GradeChangeHistory> historyById = new java.util.LinkedHashMap<>();
        for (AssignmentStudentRecord record : records) {
            if (record.getStudent().getId().equals(card.getStudent().getId())) {
                for (GradeChangeHistory entry : gradingRepository.findGradeHistoryByRecordId(record.getId())) {
                    historyById.put(entry.getId(), entry);
                }
                if (record.getFinalSubmission() != null) {
                    for (GradeChangeHistory entry : gradingRepository.findGradeHistoryBySubmissionId(record.getFinalSubmission().getId())) {
                        historyById.putIfAbsent(entry.getId(), entry);
                    }
                }
            }
        }
        List<GradeChangeHistory> history = new ArrayList<>(historyById.values());
        history.sort(Comparator.comparing(GradeChangeHistory::getChangedAtUtc,
                Comparator.nullsLast(Comparator.reverseOrder())));
        ZoneId zone = resolveUserZone(actorUserId);
        List<GradeHistoryEntryDto> result = new ArrayList<>();
        for (GradeChangeHistory entry : history) {
            String assignmentTitle = entry.getAssignmentRecord() != null
                    ? entry.getAssignmentRecord().getAssignment().getTitle()
                    : (entry.getSubmission() != null ? entry.getSubmission().getAssignment().getTitle() : "Assignment");
            result.add(toGradeHistoryDto(entry, assignmentTitle, zone));
        }
        return result;
    }

    private GradeHistoryEntryDto toGradeHistoryDto(GradeChangeHistory history, String assignmentTitle, ZoneId zone) {
        GradeHistoryEntryDto dto = new GradeHistoryEntryDto();
        dto.setId(history.getId());
        dto.setOldPointsDisplay(history.getOldPoints() != null ? formatDecimal(history.getOldPoints()) : "—");
        dto.setNewPointsDisplay(history.getNewPoints() != null ? formatDecimal(history.getNewPoints()) : "—");
        dto.setChangedByName(history.getChangedBy() != null ? history.getChangedBy().getFullName() : "Teacher");
        dto.setAssignmentTitle(assignmentTitle);
        dto.setOldStatus(history.getOldStatus());
        dto.setNewStatus(history.getNewStatus());
        dto.setReason(history.getReason());
        dto.setChangedAtFormatted(history.getChangedAtUtc() != null
                ? DATE_TIME_FMT.format(history.getChangedAtUtc().atZone(zone)) : "");
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public LeaderboardPageDto getLeaderboardPage(Integer classroomId, Integer periodId, Integer actorUserId) {
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember actorMember = requireActiveMember(classroomId, actorUserId);
        boolean isTeacherOrOwner = actorMember.getRole() == ClassroomMemberRole.OWNER
                || actorMember.getRole() == ClassroomMemberRole.TEACHER;
        ZoneId zone = resolveUserZone(actorUserId);

        List<GradingPeriod> periods = gradingRepository.findPeriodsByClassroomId(classroomId);
        GradingPeriod selectedPeriod = null;
        if (periodId != null) {
            selectedPeriod = periods.stream()
                    .filter(p -> p.getId().equals(periodId))
                    .findFirst()
                    .orElse(null);
        }

        List<Assignment> allAssignments = assignmentRepository.findByClassroomId(classroomId);
        List<Assignment> scopedAssignments = new ArrayList<>();
        for (Assignment a : allAssignments) {
            if (selectedPeriod == null || isAssignmentInPeriod(a, selectedPeriod, zone)) {
                scopedAssignments.add(a);
            }
        }

        List<AssignmentStudentRecord> allRecords = gradingRepository.findRecordsByClassroomId(classroomId);
        Map<String, AssignmentStudentRecord> recordMap = indexRecords(allRecords);
        List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);

        List<LeaderboardEntryDto> entries = new ArrayList<>();
        for (ClassroomMember stu : students) {
            User u = stu.getUser();
            int totalAssigned = 0;
            int completed = 0;
            BigDecimal totalEarned = BigDecimal.ZERO;
            BigDecimal totalPossible = BigDecimal.ZERO;

            for (Assignment a : scopedAssignments) {
                AssignmentStudentRecord rec = recordMap.get(key(u.getId(), a.getId()));
                if (rec == null || rec.getStatus() == RecordStatus.EXCUSED) {
                    continue;
                }
                totalAssigned++;
                RecordStatus st = rec.getStatus();
                if (st == RecordStatus.GRADED) {
                    completed++;
                    BigDecimal maxScore = a.getMaxScore() != null ? a.getMaxScore() : new BigDecimal("100");
                    BigDecimal earned = (rec.getFinalSubmission() != null && rec.getFinalSubmission().getPointsEarned() != null)
                            ? rec.getFinalSubmission().getPointsEarned()
                            : BigDecimal.ZERO;
                    totalEarned = totalEarned.add(earned);
                    totalPossible = totalPossible.add(maxScore);
                } else if (st == RecordStatus.TURNED_IN
                        || st == RecordStatus.TURNED_IN_LATE
                        || st == RecordStatus.SUBMITTED) {
                    completed++;
                }
            }

            double avgPct = totalPossible.compareTo(BigDecimal.ZERO) > 0
                    ? totalEarned.multiply(BigDecimal.valueOf(100))
                            .divide(totalPossible, 1, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;

            LeaderboardEntryDto entry = new LeaderboardEntryDto();
            entry.setStudentId(u.getId());
            entry.setStudentName(u.getFullName());
            entry.setAvatarInitials(buildInitials(u.getFullName()));
            entry.setCompletedCount(completed);
            entry.setTotalAssignments(totalAssigned);
            entry.setCompletedDisplay(completed + "/" + totalAssigned + " Done");
            entry.setAvgScorePercent(avgPct);
            entry.setAvgScoreDisplay(totalPossible.compareTo(BigDecimal.ZERO) > 0
                    ? String.format(Locale.ENGLISH, "%.0f%%", avgPct)
                    : "—");
            entry.setTotalPointsDisplay(formatDecimal(totalEarned) + " pts");
            entry.setCurrentUser(u.getId().equals(actorUserId));
            // Temporarily stash raw earned in avgScorePercent? No, sort using helper or map.
            entries.add(entry);
        }

        // Build points map for deterministic sorting without polluting DTO
        Map<Integer, BigDecimal> pointsByStudent = new HashMap<>();
        for (ClassroomMember stu : students) {
            User u = stu.getUser();
            BigDecimal sum = BigDecimal.ZERO;
            for (Assignment a : scopedAssignments) {
                AssignmentStudentRecord rec = recordMap.get(key(u.getId(), a.getId()));
                if (rec != null && rec.getStatus() == RecordStatus.GRADED
                        && rec.getFinalSubmission() != null
                        && rec.getFinalSubmission().getPointsEarned() != null) {
                    sum = sum.add(rec.getFinalSubmission().getPointsEarned());
                }
            }
            pointsByStudent.put(u.getId(), sum);
        }

        entries.sort((e1, e2) -> {
            BigDecimal p1 = pointsByStudent.getOrDefault(e1.getStudentId(), BigDecimal.ZERO);
            BigDecimal p2 = pointsByStudent.getOrDefault(e2.getStudentId(), BigDecimal.ZERO);
            int cmp = p2.compareTo(p1);
            if (cmp != 0) return cmp;
            cmp = Double.compare(e2.getAvgScorePercent(), e1.getAvgScorePercent());
            if (cmp != 0) return cmp;
            cmp = Integer.compare(e2.getCompletedCount(), e1.getCompletedCount());
            if (cmp != 0) return cmp;
            return safeLower(e1.getStudentName()).compareTo(safeLower(e2.getStudentName()));
        });

        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }

        List<LeaderboardEntryDto> podiumTop3 = entries.size() > 3
                ? new ArrayList<>(entries.subList(0, 3))
                : new ArrayList<>(entries);

        LeaderboardPageDto page = new LeaderboardPageDto();
        page.setClassroom(classroomMapper.toStreamDto(classroom, actorMember.getRole()));
        page.setTeacherOrOwner(isTeacherOrOwner);
        page.setPeriods(toPeriodDtos(periods));
        page.setSelectedPeriodId(selectedPeriod != null ? selectedPeriod.getId() : null);
        page.setSelectedPeriodLabel(selectedPeriod != null ? selectedPeriod.getPeriodName() : "All Graded Work");
        page.setPodiumTop3(podiumTop3);
        page.setStandings(entries);

        if (!isTeacherOrOwner) {
            LeaderboardEntryDto me = entries.stream()
                    .filter(LeaderboardEntryDto::isCurrentUser)
                    .findFirst()
                    .orElse(null);
            if (me != null) {
                page.setCurrentStudentRank(me.getRank());
                BigDecimal myPts = pointsByStudent.getOrDefault(me.getStudentId(), BigDecimal.ZERO);
                page.setCurrentStudentPointsDisplay(formatDecimal(myPts) + " pts");
                int thresholdIdx = Math.min(9, entries.size() - 1);
                BigDecimal top10Pts = thresholdIdx >= 0
                        ? pointsByStudent.getOrDefault(entries.get(thresholdIdx).getStudentId(), BigDecimal.ZERO)
                        : BigDecimal.ZERO;
                page.setCurrentStudentTop10ThresholdDisplay(formatDecimal(top10Pts) + " pts");
                if (me.getRank() <= 10) {
                    page.setCurrentStudentGapToTop10("You are in the Top 10! Keep up the great work.");
                    page.setCurrentStudentProgressPercent(100);
                } else {
                    BigDecimal diff = top10Pts.subtract(myPts).max(BigDecimal.ZERO);
                    page.setCurrentStudentGapToTop10("You are " + formatDecimal(diff) + " points away from entering the Top 10!");
                    int pct = top10Pts.compareTo(BigDecimal.ZERO) > 0
                            ? myPts.multiply(BigDecimal.valueOf(100)).divide(top10Pts, 0, RoundingMode.HALF_UP).intValue()
                            : 0;
                    page.setCurrentStudentProgressPercent(Math.min(99, Math.max(0, pct)));
                }
            }
        }

        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportCardsPageDto getReportCardsPage(Integer classroomId, Integer periodId, Integer actorUserId) {
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember actorMember = requireActiveMember(classroomId, actorUserId);
        ClassroomMemberRole role = actorMember.getRole();
        boolean isTeacherOrOwner = role == ClassroomMemberRole.OWNER || role == ClassroomMemberRole.TEACHER;
        boolean isOwner = role == ClassroomMemberRole.OWNER;
        if (role == ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Co-teachers do not have access to Monthly Report Cards management.");
        }
        ZoneId zone = resolveUserZone(actorUserId);

        List<GradingPeriod> periods = gradingRepository.findPeriodsByClassroomId(classroomId);
        GradingPeriod selectedPeriod = null;
        if (periodId != null) {
            selectedPeriod = periods.stream().filter(p -> p.getId().equals(periodId)).findFirst().orElse(null);
        }
        if (selectedPeriod == null && !periods.isEmpty()) {
            selectedPeriod = periods.get(0);
        }

        List<ReportCardDto> cardDtos = new ArrayList<>();
        int draftCount = 0;
        int publishedCount = 0;

        if (isOwner) {
            if (selectedPeriod != null) {
                List<ReportCard> cards = gradingRepository.findReportCardsByPeriodId(selectedPeriod.getId());
                for (ReportCard rc : cards) {
                    if (rc.getStatus() == ReportCardStatus.PUBLISHED) {
                        publishedCount++;
                    } else {
                        draftCount++;
                    }
                    cardDtos.add(toReportCardDto(rc, classroom, zone, false));
                }
            }
        } else {
            List<ReportCard> myPublished = gradingRepository.findPublishedReportCardsByClassroomAndStudent(classroomId, actorUserId);
            publishedCount = myPublished.size();
            for (ReportCard rc : myPublished) {
                if (selectedPeriod == null || rc.getGradingPeriod().getId().equals(selectedPeriod.getId())) {
                    cardDtos.add(toReportCardDto(rc, classroom, zone, false));
                }
            }
        }

        ReportCardsPageDto page = new ReportCardsPageDto();
        page.setClassroom(classroomMapper.toStreamDto(classroom, role));
        page.setTeacherOrOwner(isTeacherOrOwner);
        page.setOwner(isOwner);
        page.setPeriods(toPeriodDtos(periods));
        page.setSelectedPeriod(selectedPeriod != null ? toPeriodDto(selectedPeriod) : null);
        page.setReportCards(cardDtos);
        page.setDraftCount(draftCount);
        page.setPublishedCount(publishedCount);
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncompleteAssignmentDto> getIncompleteAssignments(Integer classroomId, Integer actorUserId) {
        requireOwner(classroomId, actorUserId);
        return findIncompleteAssignments(classroomId);
    }

    private List<IncompleteAssignmentDto> findIncompleteAssignments(Integer classroomId) {
        List<Assignment> assignments = assignmentRepository.findByClassroomId(classroomId);
        List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
        List<AssignmentStudentRecord> records = gradingRepository.findRecordsByClassroomId(classroomId);
        Map<String, AssignmentStudentRecord> recordMap = indexRecords(records);
        List<IncompleteAssignmentDto> incomplete = new ArrayList<>();
        for (Assignment assignment : assignments) {
            int missing = 0;
            for (ClassroomMember student : students) {
                AssignmentStudentRecord record = recordMap.get(key(student.getUser().getId(), assignment.getId()));
                if (record == null) {
                    continue;
                }
                if (record.getStatus() != RecordStatus.GRADED
                        && record.getStatus() != RecordStatus.EXCUSED) missing++;
            }
            if (missing > 0) {
                IncompleteAssignmentDto item = new IncompleteAssignmentDto();
                item.setAssignmentId(assignment.getId());
                item.setAssignmentTitle(assignment.getTitle());
                item.setMissingGradeCount(missing);
                incomplete.add(item);
            }
        }
        return incomplete;
    }

    private void requireAllAssignmentsFinalized(Integer classroomId) {
        List<IncompleteAssignmentDto> incomplete = findIncompleteAssignments(classroomId);
        if (!incomplete.isEmpty()) throw new IncompleteGradesException(incomplete);
    }

    @Override
    public Integer createGradingPeriod(GradingPeriodFormModel form, Integer actorUserId) {
        if (form == null || form.getClassroomId() == null) {
            throw new IllegalArgumentException("Classroom is required.");
        }
        Classroom classroom = requireClassroom(form.getClassroomId());
        requireOwner(classroom.getId(), actorUserId);

        String name = form.getPeriodName() != null ? form.getPeriodName().trim() : "";
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Period name is required (e.g., December 2026).");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Period name cannot exceed 100 characters.");
        }
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(form.getStartDate().trim());
            end = LocalDate.parse(form.getEndDate().trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Please provide valid start and end dates.");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        GradingPeriod gp = new GradingPeriod();
        gp.setClassroom(classroom);
        gp.setPeriodName(name);
        gp.setStatus(GradingPeriodStatus.OPEN);
        gp.setStartDate(start);
        gp.setEndDate(end);
        gp.setCreatedAtUtc(Instant.now());
        GradingPeriod saved = gradingRepository.savePeriod(gp);
        return saved.getId();
    }

    @Override
    public Integer togglePeriodStatus(Integer periodId, String status, Integer actorUserId) {
        GradingPeriod period = gradingRepository.findPeriodById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("Grading period not found."));
        requireOwner(period.getClassroom().getId(), actorUserId);

        GradingPeriodStatus target = "CLOSE".equalsIgnoreCase(status)
                ? GradingPeriodStatus.CLOSE
                : GradingPeriodStatus.OPEN;
        period.setStatus(target);
        gradingRepository.savePeriod(period);
        return period.getClassroom().getId();
    }

    @Override
    public Integer generateReportCards(Integer classroomId, Integer periodId, Integer actorUserId) {
        requireClassroom(classroomId);
        ClassroomMember ownerMember = requireOwner(classroomId, actorUserId);
        GradingPeriod period = gradingRepository.findPeriodById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("Grading period not found."));
        if (!period.getClassroom().getId().equals(classroomId)) {
            throw new SecurityException("Grading period does not belong to this classroom.");
        }
        if (period.getStatus() == GradingPeriodStatus.CLOSE) {
            throw new IllegalStateException("This grading period is closed. Reopen it to generate or refresh drafts.");
        }
        requireAllAssignmentsFinalized(classroomId);

        ZoneId zone = resolveUserZone(ownerMember.getUser().getId());
        List<Assignment> allAssignments = assignmentRepository.findByClassroomId(classroomId);
        List<Assignment> periodAssignments = new ArrayList<>();
        for (Assignment a : allAssignments) {
            if (isAssignmentInPeriod(a, period, zone)) {
                periodAssignments.add(a);
            }
        }
        periodAssignments.sort(Comparator.comparing(a -> a.getDueAtUtc() != null ? a.getDueAtUtc() : a.getCreatedAtUtc()));

        List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
        List<AssignmentStudentRecord> allRecords = gradingRepository.findRecordsByClassroomId(classroomId);
        Map<String, AssignmentStudentRecord> recordMap = indexRecords(allRecords);

        int generated = 0;
        for (ClassroomMember stu : students) {
            User studentUser = stu.getUser();
            ReportCard existing = gradingRepository.findReportCardByPeriodAndStudent(periodId, studentUser.getId()).orElse(null);
            if (existing != null && existing.getStatus() == ReportCardStatus.PUBLISHED) {
                continue;
            }

            ReportCard rc = existing != null ? existing : new ReportCard();
            if (rc.getId() != null) {
                gradingRepository.deleteReportCardItems(rc.getId());
                rc.getItems().clear();
            } else {
                rc.setGradingPeriod(period);
                rc.setStudent(studentUser);
                rc.setStatus(ReportCardStatus.DRAFT);
                rc.setCreatedAtUtc(Instant.now());
            }

            BigDecimal totalEarned = BigDecimal.ZERO;
            BigDecimal totalPossible = BigDecimal.ZERO;
            List<ReportCardItem> newItems = new ArrayList<>();

            for (Assignment a : periodAssignments) {
                AssignmentStudentRecord rec = recordMap.get(key(studentUser.getId(), a.getId()));
                if (rec == null || rec.getStatus() == RecordStatus.EXCUSED) {
                    continue;
                }

                BigDecimal maxScore = a.getMaxScore() != null ? a.getMaxScore() : new BigDecimal("100");
                BigDecimal earned;
                String feedback;

                if (rec.getStatus() == RecordStatus.GRADED && rec.getFinalSubmission() != null) {
                    earned = rec.getFinalSubmission().getPointsEarned() != null
                            ? rec.getFinalSubmission().getPointsEarned()
                            : BigDecimal.ZERO;
                    feedback = rec.getFinalSubmission().getGradeFeedback();
                } else if (rec.getStatus() == RecordStatus.MISSING || rec.getStatus() == RecordStatus.NOT_SUBMITTED) {
                    earned = BigDecimal.ZERO;
                    feedback = "Missing assignment (counted as 0)";
                } else {
                    earned = BigDecimal.ZERO;
                    feedback = "Pending grading";
                }

                BigDecimal pct = maxScore.compareTo(BigDecimal.ZERO) > 0
                        ? earned.multiply(BigDecimal.valueOf(100)).divide(maxScore, 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;

                ReportCardItem item = new ReportCardItem();
                item.setReportCard(rc);
                item.setAssignment(a);
                item.setAssignmentTitleSnapshot(a.getTitle());
                item.setPointsEarnedSnapshot(earned);
                item.setPointsPossibleSnapshot(maxScore);
                item.setPercentageSnapshot(pct);
                item.setFeedbackSnapshot(feedback);
                newItems.add(item);

                totalEarned = totalEarned.add(earned);
                totalPossible = totalPossible.add(maxScore);
            }

            BigDecimal overallPct = totalPossible.compareTo(BigDecimal.ZERO) > 0
                    ? totalEarned.multiply(BigDecimal.valueOf(100)).divide(totalPossible, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            rc.setTotalPointsEarned(totalEarned);
            rc.setTotalPointsPossible(totalPossible);
            rc.setOverallPercentage(overallPct);
            rc.setOverallGrade(totalPossible.compareTo(BigDecimal.ZERO) > 0
                    ? resolveLetterGrade(overallPct.doubleValue())
                    : "N/A");
            rc.getItems().addAll(newItems);

            gradingRepository.saveReportCard(rc);
            generated++;
        }
        return generated;
    }

    @Override
    public Integer updateReportCardDraft(ReportCardUpdateFormModel form, Integer actorUserId) {
        if (form == null || form.getReportCardId() == null) {
            throw new IllegalArgumentException("Report card ID is required.");
        }
        ReportCard rc = gradingRepository.findReportCardByIdWithItems(form.getReportCardId())
                .orElseThrow(() -> new IllegalArgumentException("Report card not found."));
        requireOwner(rc.getGradingPeriod().getClassroom().getId(), actorUserId);
        requireOpenPeriod(rc.getGradingPeriod());

        if (rc.getStatus() == ReportCardStatus.PUBLISHED) {
            throw new IllegalStateException("Published report cards cannot be edited.");
        }

        if (form.getOverallGrade() != null && !form.getOverallGrade().trim().isEmpty()) {
            String grade = form.getOverallGrade().trim();
            if (grade.length() > 10) {
                throw new IllegalArgumentException("Letter grade cannot exceed 10 characters.");
            }
            rc.setOverallGrade(grade);
        }
        String comment = form.getTeacherComment() != null ? form.getTeacherComment().trim() : null;
        rc.setTeacherComment(comment != null && comment.isEmpty() ? null : comment);
        gradingRepository.saveReportCard(rc);
        return rc.getGradingPeriod().getId();
    }

    @Override
    public Integer updateReportCardTeacherComment(Integer reportCardId, String teacherComment, Integer actorUserId) {
        if (reportCardId == null) throw new IllegalArgumentException("Report card ID is required.");
        ReportCard rc = gradingRepository.findReportCardByIdWithItems(reportCardId)
                .orElseThrow(() -> new IllegalArgumentException("Report card not found."));
        requireOwner(rc.getGradingPeriod().getClassroom().getId(), actorUserId);
        requireOpenPeriod(rc.getGradingPeriod());
        String comment = teacherComment != null ? teacherComment.trim() : null;
        rc.setTeacherComment(comment == null || comment.isEmpty() ? null : comment);
        gradingRepository.saveReportCard(rc);
        return rc.getGradingPeriod().getId();
    }

    @Override
    public Integer publishPeriodReportCards(Integer classroomId, Integer periodId, Integer actorUserId) {
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember ownerMember = requireOwner(classroomId, actorUserId);
        GradingPeriod period = gradingRepository.findPeriodById(periodId)
                .orElseThrow(() -> new IllegalArgumentException("Grading period not found."));
        if (!period.getClassroom().getId().equals(classroomId)) {
            throw new SecurityException("Grading period does not belong to this classroom.");
        }
        requireOpenPeriod(period);
        requireAllAssignmentsFinalized(classroomId);

        List<ReportCard> cards = gradingRepository.findReportCardsByPeriodId(periodId);
        Instant now = Instant.now();
        int publishedCount = 0;

        for (ReportCard rc : cards) {
            if (rc.getStatus() == ReportCardStatus.DRAFT) {
                boolean wasPreviouslyPublished = rc.getPublishedAtUtc() != null;
                rc.setStatus(ReportCardStatus.PUBLISHED);
                rc.setReviewedBy(ownerMember.getUser());
                rc.setPublishedAtUtc(now);
                gradingRepository.saveReportCard(rc);
                if (wasPreviouslyPublished) {
                    notificationService.notifyReportCardRepublished(rc.getStudent().getId(), classroomId,
                            classroom.getClassName(), period.getPeriodName());
                } else {
                    notificationService.notifyReportCardPublished(rc.getStudent().getId(), classroomId,
                            classroom.getClassName(), period.getPeriodName());
                }
                publishedCount++;
            }
        }
        return publishedCount;
    }

    @Override
    public Integer unpublishReportCard(Integer reportCardId, Integer actorUserId) {
        ReportCard card = gradingRepository.findReportCardByIdWithItems(reportCardId)
                .orElseThrow(() -> new IllegalArgumentException("Report card not found."));
        requireOwner(card.getGradingPeriod().getClassroom().getId(), actorUserId);
        requireOpenPeriod(card.getGradingPeriod());
        if (card.getStatus() == ReportCardStatus.PUBLISHED) {
            card.setStatus(ReportCardStatus.DRAFT);
            card.setReviewedBy(null);
            gradingRepository.saveReportCard(card);
        }
        return card.getGradingPeriod().getId();
    }

    @Override
    @Transactional(readOnly = true)
    public ReportCardDto getCertificate(Integer reportCardId, Integer actorUserId) {
        ReportCard rc = gradingRepository.findReportCardByIdWithItems(reportCardId)
                .orElseThrow(() -> new IllegalArgumentException("Report card not found."));
        Classroom classroom = rc.getGradingPeriod().getClassroom();
        ClassroomMember member = requireActiveMember(classroom.getId(), actorUserId);
        if (member.getRole() == ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Co-teachers do not have access to report card management.");
        }
        if (member.getRole() == ClassroomMemberRole.STUDENT) {
            if (!rc.getStudent().getId().equals(actorUserId)) {
                throw new SecurityException("You can only view your own report card.");
            }
            if (rc.getStatus() != ReportCardStatus.PUBLISHED) {
                throw new SecurityException("This report card has not been published yet.");
            }
        }

        ZoneId zone = resolveUserZone(actorUserId);
        return toReportCardDto(rc, classroom, zone, true);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassroomReportBranding findByClassroomId(Integer classroomId) {
        return brandingRepository.findByClassroomId(classroomId).orElse(null);
    }

    @Override
    public ClassroomReportBranding saveOrUpdateBranding(Integer classroomId, ClassroomReportBrandingFormModel form, Integer actorUserId) {
        if (form == null) throw new IllegalArgumentException("Branding data is required.");
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember member = requireActiveMember(classroomId, actorUserId);
        if (member.getRole() != ClassroomMemberRole.OWNER) {
            throw new SecurityException("Only the class owner can update report branding.");
        }
        validateBrandingText(form.getSchoolName(), 255, "School name");
        validateBrandingText(form.getEducatorTitle(), 150, "Educator title");
        validateBrandingText(form.getCertTemplate(), 60, "Certificate template");
        validateBrandingText(form.getCertOrientation(), 15, "Certificate orientation");
        validateBrandingText(form.getCertPrimaryColor(), 20, "Primary color");
        validateBrandingText(form.getCertAccentColor(), 20, "Accent color");
        validateBrandingColor(form.getCertPrimaryColor(), "Primary color");
        validateBrandingColor(form.getCertAccentColor(), "Accent color");
        if (form.getCertTemplate() != null && !form.getCertTemplate().isBlank()
                && !List.of("tpl-royal-wave", "tpl-executive-frame", "tpl-classic-crest", "tpl-academic-sash", "tpl-geometric-accent").contains(form.getCertTemplate())) {
            throw new IllegalArgumentException("Invalid certificate template.");
        }
        if (form.getCertOrientation() != null && !form.getCertOrientation().isBlank()
                && !List.of("landscape", "portrait").contains(form.getCertOrientation().toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Certificate orientation must be landscape or portrait.");
        }
        ClassroomReportBranding branding = brandingRepository.findByClassroomId(classroomId)
                .orElseGet(ClassroomReportBranding::new);
        branding.setClassroom(classroom);
        branding.setSchoolName(blankToNull(form.getSchoolName()));
        branding.setSchoolLogoData(blankToNull(form.getSchoolLogoData()));
        branding.setEducatorTitle(blankToNull(form.getEducatorTitle()));
        branding.setSignatureData(blankToNull(form.getSignatureData()));
        branding.setCertTemplate(blankToNull(form.getCertTemplate()));
        if (blankToNull(form.getCertOrientation()) != null) {
            branding.setCertOrientation(form.getCertOrientation().trim().toLowerCase(Locale.ROOT));
        } else if (branding.getId() == null) {
            branding.setCertOrientation("landscape");
        }
        branding.setCertPrimaryColor(blankToNull(form.getCertPrimaryColor()));
        branding.setCertAccentColor(blankToNull(form.getCertAccentColor()));
        branding.setUpdatedBy(member.getUser());
        return brandingRepository.saveOrUpdate(branding);
    }

    private void validateBrandingText(String value, int maxLength, String label) {
        if (value != null && value.length() > maxLength) throw new IllegalArgumentException(label + " is too long.");
    }

    private void validateBrandingColor(String value, String label) {
        if (value != null && !value.isBlank() && !value.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException(label + " must be a six-digit hexadecimal color.");
        }
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    // ==================== PRIVATE HELPERS ====================

    private boolean isAssignmentInPeriod(Assignment a, GradingPeriod period, ZoneId zone) {
        Instant ref = a.getDueAtUtc() != null ? a.getDueAtUtc() : a.getCreatedAtUtc();
        if (ref == null) return false;
        LocalDate d = ref.atZone(zone).toLocalDate();
        return !d.isBefore(period.getStartDate()) && !d.isAfter(period.getEndDate());
    }

    private ReportCardDto toReportCardDto(ReportCard rc, Classroom classroom, ZoneId zone, boolean includeItems) {
        ReportCardDto dto = new ReportCardDto();
        dto.setId(rc.getId());
        dto.setPeriodId(rc.getGradingPeriod().getId());
        dto.setPeriodName(rc.getGradingPeriod().getPeriodName());
        dto.setPeriodDateRange(FULL_DATE_FMT.format(rc.getGradingPeriod().getStartDate())
                + " – " + FULL_DATE_FMT.format(rc.getGradingPeriod().getEndDate()));
        dto.setClassroomId(classroom.getId());
        dto.setClassName(classroom.getClassName());
        dto.setClassSection(classroom.getSection());
        dto.setClassOwnerName(classroom.getTeacher() != null ? classroom.getTeacher().getFullName() : "Class Owner");
        dto.setStudentId(rc.getStudent().getId());
        dto.setStudentName(rc.getStudent().getFullName());
        dto.setStudentEmail(rc.getStudent().getEmail());
        dto.setAvatarInitials(buildInitials(rc.getStudent().getFullName()));
        dto.setTotalPointsEarnedDisplay(rc.getTotalPointsEarned() != null ? formatDecimal(rc.getTotalPointsEarned()) : "0");
        dto.setTotalPointsPossibleDisplay(rc.getTotalPointsPossible() != null ? formatDecimal(rc.getTotalPointsPossible()) : "0");
        dto.setOverallPercentageDisplay(rc.getOverallPercentage() != null
                ? String.format(Locale.ENGLISH, "%.1f%%", rc.getOverallPercentage().doubleValue())
                : "0.0%");
        dto.setOverallPercentageValue(rc.getOverallPercentage() != null
                ? rc.getOverallPercentage().doubleValue()
                : 0.0d);
        String displayedGrade = rc.getOverallGrade() != null ? rc.getOverallGrade() : "N/A";
        if (rc.getOverallPercentage() != null
                && rc.getOverallPercentage().compareTo(BigDecimal.valueOf(50)) >= 0
                && displayedGrade.startsWith("F")) {
            displayedGrade = resolveLetterGrade(rc.getOverallPercentage().doubleValue());
        }
        dto.setOverallLetterGrade(displayedGrade);
        dto.setTeacherComment(rc.getTeacherComment());
        dto.setStatus(rc.getStatus().name());
        dto.setPublished(rc.getStatus() == ReportCardStatus.PUBLISHED);
        dto.setReviewedByName(rc.getReviewedBy() != null ? rc.getReviewedBy().getFullName() : null);
        dto.setPublishedAtFormatted(rc.getPublishedAtUtc() != null
                ? FULL_DATE_FMT.format(rc.getPublishedAtUtc().atZone(zone))
                : null);

        if (includeItems && rc.getItems() != null) {
            List<ReportCardItemDto> itemDtos = new ArrayList<>();
            for (ReportCardItem item : rc.getItems()) {
                ReportCardItemDto idto = new ReportCardItemDto();
                idto.setId(item.getId());
                idto.setAssignmentId(item.getAssignment() != null ? item.getAssignment().getId() : null);
                idto.setAssignmentTitle(item.getAssignmentTitleSnapshot());
                idto.setPointsEarnedDisplay(item.getPointsEarnedSnapshot() != null ? formatDecimal(item.getPointsEarnedSnapshot()) : "0");
                idto.setPointsPossibleDisplay(item.getPointsPossibleSnapshot() != null ? formatDecimal(item.getPointsPossibleSnapshot()) : "0");
                idto.setPercentageDisplay(item.getPercentageSnapshot() != null
                        ? String.format(Locale.ENGLISH, "%.1f%%", item.getPercentageSnapshot().doubleValue())
                        : "0.0%");
                idto.setFeedback(item.getFeedbackSnapshot());
                if (item.getAssignment() != null) {
                    idto.setDueDateDisplay(item.getAssignment().getDueLocalDatetime() != null
                            ? item.getAssignment().getDueLocalDatetime().format(
                                    DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                            : "—");
                    AssignmentStudentRecord record = assignmentRepository
                            .findRecordByAssignmentAndStudent(item.getAssignment().getId(), rc.getStudent().getId())
                            .orElse(null);
                    idto.setStatus(record != null && record.getStatus() != null
                            ? record.getStatus().name().replace('_', ' ') : "GRADED");
                }
                itemDtos.add(idto);
            }
            dto.setItems(itemDtos);
        } else {
            dto.setItems(Collections.emptyList());
        }
        return dto;
    }

    private List<GradingPeriodDto> toPeriodDtos(List<GradingPeriod> periods) {
        List<GradingPeriodDto> list = new ArrayList<>();
        for (GradingPeriod p : periods) {
            list.add(toPeriodDto(p));
        }
        return list;
    }

    private GradingPeriodDto toPeriodDto(GradingPeriod p) {
        GradingPeriodDto dto = new GradingPeriodDto();
        dto.setId(p.getId());
        dto.setPeriodName(p.getPeriodName());
        dto.setStatus(p.getStatus().name());
        dto.setOpen(p.getStatus() == GradingPeriodStatus.OPEN);
        dto.setStartDate(p.getStartDate().toString());
        dto.setEndDate(p.getEndDate().toString());
        dto.setDateRangeDisplay(FULL_DATE_FMT.format(p.getStartDate()) + " – " + FULL_DATE_FMT.format(p.getEndDate()));
        return dto;
    }

    private boolean canManageAssignment(Assignment assignment, ClassroomMemberRole role, Integer userId) {
        if (role == ClassroomMemberRole.OWNER) {
            return true;
        }
        if (role == ClassroomMemberRole.TEACHER && assignment != null && assignment.getCreatedBy() != null) {
            return assignment.getCreatedBy().getId().equals(userId);
        }
        return false;
    }

    private Map<String, AssignmentStudentRecord> indexRecords(List<AssignmentStudentRecord> records) {
        Map<String, AssignmentStudentRecord> map = new HashMap<>();
        for (AssignmentStudentRecord rec : records) {
            if (rec.getStudent() != null && rec.getAssignment() != null) {
                map.put(key(rec.getStudent().getId(), rec.getAssignment().getId()), rec);
            }
        }
        return map;
    }

    private String key(Integer studentId, Integer assignmentId) {
        return studentId + "_" + assignmentId;
    }

    private Classroom requireClassroom(Integer classroomId) {
        if (classroomId == null) {
            throw new IllegalArgumentException("Classroom ID is required.");
        }
        return classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
    }

    private ClassroomMember requireActiveMember(Integer classroomId, Integer userId) {
        if (userId == null) {
            throw new SecurityException("Please sign in to continue.");
        }
        return classroomMemberRepository.findActiveMembership(classroomId, userId)
                .orElseThrow(() -> new SecurityException("You are not an active member of this classroom."));
    }

    private ClassroomMember requireTeacherOrOwner(Integer classroomId, Integer userId) {
        ClassroomMember member = requireActiveMember(classroomId, userId);
        if (member.getRole() != ClassroomMemberRole.OWNER && member.getRole() != ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Only teachers or class owners can perform this action.");
        }
        return member;
    }

    private ClassroomMember requireOwner(Integer classroomId, Integer userId) {
        ClassroomMember member = requireActiveMember(classroomId, userId);
        if (member.getRole() != ClassroomMemberRole.OWNER) {
            throw new SecurityException("Only the class owner can manage grading periods and publish report cards.");
        }
        return member;
    }

    private void requireOpenPeriod(GradingPeriod period) {
        if (period == null || period.getStatus() == GradingPeriodStatus.CLOSE) {
            throw new IllegalStateException("This grading period is closed. Reopen it to make report card changes.");
        }
    }

    private ZoneId resolveUserZone(Integer userId) {
        if (userId == null) return DEFAULT_ZONE;
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (pref != null && pref.getTimezone() != null && !pref.getTimezone().isBlank()) {
            try {
                return ZoneId.of(pref.getTimezone().trim());
            } catch (DateTimeException ignored) {
            }
        }
        return DEFAULT_ZONE;
    }

    private String resolveLetterGrade(double pct) {
        if (pct >= 90.0) return "A+";
        if (pct >= 80.0) return "A";
        if (pct >= 70.0) return "B";
        if (pct >= 60.0) return "C";
        if (pct >= 50.0) return "D";
        return "F";
    }

    private String formatDecimal(BigDecimal val) {
        if (val == null) return "0";
        BigDecimal stripped = val.stripTrailingZeros();
        if (stripped.scale() < 0) {
            stripped = stripped.setScale(0, RoundingMode.UNNECESSARY);
        }
        return stripped.toPlainString();
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ENGLISH);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ENGLISH);
    }

    private String safeLower(String s) {
        return s != null ? s.toLowerCase(Locale.ENGLISH) : "";
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        String escaped = val.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
