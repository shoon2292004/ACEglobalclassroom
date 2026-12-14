package com.globalclassroom.controller;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.globalclassroom.dto.AnnouncementCreateDto;
import com.globalclassroom.dto.AnnouncementCreateResponseDto;
import com.globalclassroom.dto.AnnouncementDto;
import com.globalclassroom.dto.ApiStatusDto;
import com.globalclassroom.dto.BannerOptionDto;
import com.globalclassroom.dto.ClassCodeResetDto;
import com.globalclassroom.dto.ClassroomAppearanceDto;
import com.globalclassroom.dto.ClassroomAppearanceSaveDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.ClassroomCreateDto;
import com.globalclassroom.dto.ClassroomEditDto;
import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.ClassworkItemDto;
import com.globalclassroom.dto.ClassworkPageDto;
import com.globalclassroom.dto.CommentCreateDto;
import com.globalclassroom.dto.CommentDto;
import com.globalclassroom.dto.InviteAcceptDto;
import com.globalclassroom.dto.InviteCandidateDto;
import com.globalclassroom.dto.InvitePeopleDto;
import com.globalclassroom.dto.InviteResultDto;
import com.globalclassroom.dto.MemberActionDto;
import com.globalclassroom.dto.PeoplePageDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.mapper.AnnouncementMapper;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.mapper.PeopleMapper;
import com.globalclassroom.mapper.StreamFeedItemMapper;
import com.globalclassroom.model.AnnouncementFormModel;
import com.globalclassroom.model.ClassroomAppearanceFormModel;
import com.globalclassroom.model.ClassroomCreateFormModel;
import com.globalclassroom.model.ClassroomEditFormModel;
import com.globalclassroom.model.CommentFormModel;
import com.globalclassroom.model.InviteAcceptFormModel;
import com.globalclassroom.model.InvitePeopleFormModel;
import com.globalclassroom.model.JoinClassroomFormModel;
import com.globalclassroom.model.MemberActionFormModel;
import com.globalclassroom.service.AnnouncementService;
import com.globalclassroom.service.ClassroomService;
import com.globalclassroom.service.ClassworkService;
import com.globalclassroom.service.DashboardService;
import com.globalclassroom.service.PeopleService;

@Controller
@RequestMapping("/classroom")
public class ClassroomController {

	private final ClassroomService classroomService;
	private final ClassworkService classworkService;
	private final DashboardService dashboardService;
	private final AnnouncementService announcementService;
	private final PeopleService peopleService;
	private final ClassroomMapper classroomMapper;
	private final AnnouncementMapper announcementMapper;
	private final PeopleMapper peopleMapper;
	private final StreamFeedItemMapper streamFeedItemMapper;

	@Autowired
	public ClassroomController(ClassroomService classroomService,
			ClassworkService classworkService,
			DashboardService dashboardService,
			AnnouncementService announcementService,
			PeopleService peopleService,
			ClassroomMapper classroomMapper,
			AnnouncementMapper announcementMapper,
			PeopleMapper peopleMapper,
			StreamFeedItemMapper streamFeedItemMapper) {
		this.classroomService = classroomService;
		this.classworkService = classworkService;
		this.dashboardService = dashboardService;
		this.announcementService = announcementService;
		this.peopleService = peopleService;
		this.classroomMapper = classroomMapper;
		this.announcementMapper = announcementMapper;
		this.peopleMapper = peopleMapper;
		this.streamFeedItemMapper = streamFeedItemMapper;
	}

	@PostMapping("/create")
	public String processCreateClassroom(@ModelAttribute ClassroomCreateFormModel form,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			ClassroomCreateDto createDto = classroomMapper.toCreateDto(form);
			ClassroomCardDto created = classroomService.createClassroom(createDto, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Class \"" + created.getTitle()
					+ "\" created successfully! Share class code: " + created.getClassCode());
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@GetMapping("/join")
	public String joinClassroomByInviteLink(@RequestParam("cjc") String classCode,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			session.setAttribute("pendingInviteCode", classCode);
			redirectAttributes.addFlashAttribute("infoMessage", "Please log in to join the classroom.");
			return "redirect:/login";
		}

		try {
			ClassroomCardDto joined = classroomService.joinClassroom(classCode, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					"Successfully enrolled in \"" + joined.getTitle() + "\"!");
			return "redirect:/classroom/stream?id=" + joined.getId();
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/dashboard";
		}
	}

	@PostMapping("/join")
	public String processJoinClassroom(@ModelAttribute JoinClassroomFormModel form,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			ClassroomCardDto joined = classroomService.joinClassroom(form != null ? form.getClassCode() : null, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					"Successfully enrolled in \"" + joined.getTitle() + "\"!");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@GetMapping("/stream")
	public String showClassroomStream(@RequestParam("id") Integer classroomId,
			HttpSession session,
			Model model,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		ClassroomStreamDto classroom;
		try {
			classroom = classroomService.getClassroomStream(classroomId, userId);
		} catch (SecurityException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/dashboard";
		}

		if (classroom == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Classroom not found.");
			return "redirect:/dashboard";
		}

		Long userLongId = userId.longValue();
		model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
		model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
		model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
		model.addAttribute("activeClassId", classroom.getId().longValue());

		model.addAttribute("classroom", classroom);
		model.addAttribute("bannerTheme", classroom.getBannerTheme());
		model.addAttribute("bannerImageUrl", classroom.getBannerImageUrl());
		model.addAttribute("currentMemberRole", classroom.getCurrentMemberRole());
		model.addAttribute("isTeacherOrOwner", classroom.isTeacherOrOwner());
		model.addAttribute("isStudent", classroom.isStudent());
		model.addAttribute("presetBanners",
				classroom.isTeacherOrOwner() ? loadPresetBanners(session.getServletContext()) : List.of());
		model.addAttribute("classroomStudents",
				classroom.isTeacherOrOwner() ? announcementService.getClassroomStudents(classroomId, userId) : List.of());
		List<AnnouncementDto> announcements = announcementService.getClassroomAnnouncements(classroomId, userId);
		ClassworkPageDto classwork = classworkService.getClassworkPage(classroomId, userId);
		List<ClassworkItemDto> streamActivities = classwork.getItems().stream()
				.filter(item -> "ASSIGNMENT".equals(item.getItemType()) || "MATERIAL".equals(item.getItemType()))
				.toList();
		List<com.globalclassroom.dto.StreamActivityDto> reportCardActivities = classroomService
				.getPublishedReportCardActivities(classroomId, userId);
		model.addAttribute("streamFeed", streamFeedItemMapper.toFeed(
				announcements,
				streamActivities, reportCardActivities, classroomId));
		java.time.LocalDateTime now = java.time.LocalDateTime.now(java.time.ZoneId.of(classwork.getViewerTimezone()));
		List<ClassworkItemDto> upcomingAssignments = streamActivities.stream()
				.filter(item -> "ASSIGNMENT".equals(item.getItemType()) && item.isHasDueDate())
				.filter(item -> {
					try {
						java.time.LocalDateTime due = java.time.LocalDate.parse(item.getDueDateLocal()).atTime(java.time.LocalTime.parse(item.getDueTimeLocal()));
						return !due.isBefore(now) && !due.isAfter(now.plusDays(7));
					} catch (RuntimeException ignored) { return false; }
				})
				.sorted(java.util.Comparator.comparing(item -> java.time.LocalDateTime.parse(item.getDueDateLocal() + "T" + item.getDueTimeLocal())))
				.limit(3).toList();
		for (ClassworkItemDto item : upcomingAssignments) {
			java.time.LocalDateTime due = java.time.LocalDateTime.parse(item.getDueDateLocal() + "T" + item.getDueTimeLocal());
			String label = due.toLocalDate().equals(now.toLocalDate()) ? "Due Today" : due.toLocalDate().equals(now.toLocalDate().plusDays(1)) ? "Due Tomorrow" : "Due " + due.format(java.time.format.DateTimeFormatter.ofPattern("MMM d"));
			item.setDueFormatted(label + " · " + due.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a")));
		}
		model.addAttribute("upcomingAssignments", upcomingAssignments);

		return "classroom/stream";
	}

	@PostMapping(value = "/code/reset", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> resetClassCodeApi(@RequestParam("classroomId") Integer classroomId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			String newCode = classroomService.resetClassCode(classroomId, userId);
			return ResponseEntity.ok(ClassCodeResetDto.ok(newCode));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/appearance", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> updateAppearanceApi(@ModelAttribute ClassroomAppearanceFormModel form,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			ClassroomAppearanceSaveDto saveDto = classroomMapper.toAppearanceSaveDto(form);
			ClassroomAppearanceDto updated = classroomService.updateAppearance(saveDto, userId);
			return ResponseEntity.ok(updated);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@GetMapping("/api/banners/{classroomId}")
	public ResponseEntity<Resource> serveCustomBannerImage(@PathVariable("classroomId") Integer classroomId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).build();
		}
		try {
			ClassroomService.AuthorizedBannerFile bannerFile =
					classroomService.getAuthorizedBannerImage(classroomId, userId);
			Resource resource = new FileSystemResource(bannerFile.filePath());
			MediaType mediaType = MediaType.parseMediaType(bannerFile.mimeType());

			return ResponseEntity.ok()
					.contentType(mediaType)
					.cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePrivate())
					.header("X-Content-Type-Options", "nosniff")
					.contentLength(bannerFile.filePath().toFile().length())
					.body(resource);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).build();
		} catch (Exception ex) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping(value = "/api/announcements/create", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> createAnnouncementApi(@ModelAttribute AnnouncementFormModel form,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			AnnouncementCreateDto requestDto = announcementMapper.toCreateDto(form);
			AnnouncementCreateResponseDto responseDto = announcementService.createAnnouncements(requestDto, userId);
			responseDto.setSuccess(true);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(responseDto);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/publish", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> publishAnnouncementApi(@RequestParam("announcementId") Integer announcementId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			AnnouncementDto published = announcementService.publishAnnouncement(announcementId, userId);
			Map<String, Object> result = new java.util.LinkedHashMap<>();
			result.put("success", true);
			result.put("primary", published);
			result.put("post", published);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@GetMapping("/api/announcements/attachments/{attachmentId}")
	public ResponseEntity<Resource> serveAnnouncementAttachment(
			@PathVariable("attachmentId") Integer attachmentId,
			@RequestParam(value = "download", required = false, defaultValue = "false") boolean forceDownload,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).build();
		}
		try {
			AnnouncementService.AuthorizedAttachmentFile authorized =
					announcementService.getAuthorizedAttachmentFile(attachmentId, userId);
			Resource resource = new FileSystemResource(authorized.filePath());

			String mimeType = authorized.mimeType() != null && !authorized.mimeType().isBlank()
					? authorized.mimeType()
					: MediaType.APPLICATION_OCTET_STREAM_VALUE;
			MediaType mediaType;
			try {
				mediaType = MediaType.parseMediaType(mimeType);
			} catch (Exception ex) {
				mediaType = MediaType.APPLICATION_OCTET_STREAM;
			}

			String filename = authorized.originalFileName() != null ? authorized.originalFileName() : "attachment";
			if (mediaType.equals(MediaType.APPLICATION_OCTET_STREAM)) {
				String lowerName = filename.toLowerCase(Locale.ROOT);
				if (lowerName.endsWith(".pdf")) {
					mediaType = MediaType.APPLICATION_PDF;
				} else if (lowerName.endsWith(".png")) {
					mediaType = MediaType.IMAGE_PNG;
				} else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
					mediaType = MediaType.IMAGE_JPEG;
				} else if (lowerName.endsWith(".gif")) {
					mediaType = MediaType.IMAGE_GIF;
				} else if (lowerName.endsWith(".webp")) {
					mediaType = MediaType.parseMediaType("image/webp");
				}
			}

			boolean inlineAllowed = !forceDownload && (
					mediaType.getType().equalsIgnoreCase("image")
					|| mediaType.equals(MediaType.APPLICATION_PDF)
					|| mediaType.equals(MediaType.TEXT_PLAIN));

			ContentDisposition disposition = (inlineAllowed ? ContentDisposition.inline() : ContentDisposition.attachment())
					.filename(filename, StandardCharsets.UTF_8)
					.build();

			return ResponseEntity.ok()
					.contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
					.header("X-Content-Type-Options", "nosniff")
					.contentLength(authorized.filePath().toFile().length())
					.body(resource);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).build();
		} catch (Exception ex) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping(value = "/api/announcements/comment", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> addAnnouncementCommentApi(@ModelAttribute CommentFormModel form,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			CommentCreateDto requestDto = announcementMapper.toCommentCreateDto(form);
			CommentDto created = announcementService.addComment(requestDto, userId);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(created);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/comment/edit", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> editAnnouncementCommentApi(@RequestParam("commentId") Integer commentId,
			@RequestParam("commentText") String commentText,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			CommentDto updated = announcementService.editComment(commentId, commentText, userId);
			Map<String, Object> result = new java.util.LinkedHashMap<>();
			result.put("success", true);
			result.put("comment", updated);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/comment/delete", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> deleteAnnouncementCommentApi(@RequestParam("commentId") Integer commentId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			announcementService.deleteComment(commentId, userId);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.ok("Comment deleted."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/edit", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> editAnnouncementApi(@RequestParam("announcementId") Integer announcementId,
			@RequestParam("content") String content,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			AnnouncementDto updated = announcementService.editAnnouncement(announcementId, content, userId);
			Map<String, Object> result = new java.util.LinkedHashMap<>();
			result.put("success", true);
			result.put("primary", updated);
			result.put("post", updated);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/move-to-top", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> moveAnnouncementToTopApi(@RequestParam("announcementId") Integer announcementId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			AnnouncementDto moved = announcementService.moveAnnouncementToTop(announcementId, userId);
			Map<String, Object> result = new java.util.LinkedHashMap<>();
			result.put("success", true);
			result.put("primary", moved);
			result.put("post", moved);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/report", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> reportAnnouncementApi(@RequestParam("announcementId") Integer announcementId,
			@RequestParam("reason") String reason,
			@RequestParam(value = "note", required = false) String note,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			announcementService.reportAbuse(announcementId, reason, note, userId);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
					.body(ApiStatusDto.ok("Report submitted to the class owner."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (IllegalStateException ex) {
			return ResponseEntity.status(409).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/announcements/delete", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> deleteAnnouncementApi(@RequestParam("announcementId") Integer announcementId,
			HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			announcementService.deleteAnnouncement(announcementId, userId);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.ok());
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@GetMapping("/people")
	public String showClassroomPeople(@RequestParam("id") Integer classroomId,
			@RequestParam(value = "sort", required = false, defaultValue = "default") String sort,
			HttpSession session,
			Model model,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		PeoplePageDto people;
		try {
			people = peopleService.getPeoplePage(classroomId, userId, sort);
		} catch (SecurityException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/dashboard";
		}

		if (people == null || people.getClassroom() == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Classroom not found.");
			return "redirect:/dashboard";
		}

		Long userLongId = userId.longValue();
		model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
		model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
		model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
		model.addAttribute("activeClassId", people.getClassroom().getId().longValue());

		model.addAttribute("people", people);
		model.addAttribute("classroom", people.getClassroom());
		model.addAttribute("bannerTheme", people.getClassroom().getBannerTheme());
		model.addAttribute("bannerImageUrl", people.getClassroom().getBannerImageUrl());
		model.addAttribute("currentUserId", people.getCurrentUserId());
		model.addAttribute("isOwner", people.isOwner());
		model.addAttribute("isCoTeacher", people.isCoTeacher());
		model.addAttribute("isTeacherOrOwner", people.isTeacherOrOwner());
		model.addAttribute("isStudent", people.isStudent());

		return "classroom/people";
	}

	@GetMapping(value = "/api/people/lookup-email", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> lookupInviteCandidates(
			@RequestParam("classroomId") Integer classroomId,
			@RequestParam(value = "q", required = false) String query,
			HttpSession session) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(ApiStatusDto.error("Session expired. Please sign in again."));
		}

		try {
			List<InviteCandidateDto> candidates = peopleService.lookupInviteCandidates(classroomId, query, userId);
			return ResponseEntity.ok(candidates);
		} catch (SecurityException ex) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiStatusDto.error(ex.getMessage()));
		} catch (IllegalArgumentException ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/invite-teachers", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> inviteTeachersApi(@ModelAttribute InvitePeopleFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			InvitePeopleDto dto = peopleMapper.toInviteDto(form);
			InviteResultDto result = peopleService.inviteTeachers(dto, userId);
			return ResponseEntity.ok(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/invite-students", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> inviteStudentsApi(@ModelAttribute InvitePeopleFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			InvitePeopleDto dto = peopleMapper.toInviteDto(form);
			InviteResultDto result = peopleService.inviteStudents(dto, userId);
			return ResponseEntity.ok(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/invitations/revoke", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> revokeInvitationApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			peopleService.revokeInvitation(dto, userId);
			return ResponseEntity.ok(ApiStatusDto.ok("Invitation cancelled."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/remove", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> removeMembersApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			peopleService.removeMembers(dto, userId);
			return ResponseEntity.ok(ApiStatusDto.ok("Member(s) removed."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/mute", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> setStudentsMutedApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			peopleService.setStudentsMuted(dto, userId);
			return ResponseEntity.ok(ApiStatusDto.ok(Boolean.TRUE.equals(dto.getMuted()) ? "Student(s) muted." : "Student(s) unmuted."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/make-owner", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> transferOwnershipApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			peopleService.transferOwnership(dto, userId);
			return ResponseEntity.ok(ApiStatusDto.ok("Class ownership transferred."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/resend-invite", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> resendInvitationApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			InviteResultDto result = peopleService.resendInvitation(dto, userId);
			return ResponseEntity.ok(result);
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@PostMapping(value = "/api/people/leave", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public ResponseEntity<?> leaveClassroomApi(@ModelAttribute MemberActionFormModel form, HttpSession session) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON).body(ApiStatusDto.error("Session expired. Please log in again."));
		}
		try {
			MemberActionDto dto = peopleMapper.toMemberActionDto(form);
			peopleService.leaveClassroom(dto, userId);
			return ResponseEntity.ok(ApiStatusDto.ok("You have left the class."));
		} catch (SecurityException ex) {
			return ResponseEntity.status(403).body(ApiStatusDto.error(ex.getMessage()));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
		}
	}

	@GetMapping("/invite/accept")
	public String showInviteAcceptPage(
			@RequestParam(value = "token", required = false) String token,
			HttpServletRequest request,
			Model model,
			RedirectAttributes redirectAttributes) {

		HttpSession session = request.getSession(true);
		Integer userId = extractUserId(session);
		if (userId == null) {
			String encodedToken = token != null ? URLEncoder.encode(token, StandardCharsets.UTF_8) : "";
			session.setAttribute("pendingRedirectUrl", "/classroom/invite/accept?token=" + encodedToken);
			String invitedEmail = peopleService.findPendingInviteEmailByToken(token);
			if (invitedEmail != null) {
				session.setAttribute("pendingInviteEmail", invitedEmail);
			}
			redirectAttributes.addFlashAttribute("infoMessage", "Please sign in or create an account to accept your classroom invitation.");
			return "redirect:/login";
		}

		InviteAcceptDto invite = peopleService.getInviteAcceptDetails(token, userId);
		String pageTitle = (invite != null && invite.isValid())
				? (invite.isCoTeacherInvite() ? "Co-teach class | Global Classroom" : "Join class | Global Classroom")
				: "Invitation | Global Classroom";
		model.addAttribute("pageTitle", pageTitle);
		model.addAttribute("invite", invite);
		model.addAttribute("inviteAcceptForm", new InviteAcceptFormModel());
		return "classroom/invite-accept";
	}

	@PostMapping("/invite/accept")
	public String processInviteAccept(
			@ModelAttribute InviteAcceptFormModel form,
			HttpServletRequest request,
			RedirectAttributes redirectAttributes) {

		HttpSession session = request.getSession(true);
		Integer userId = extractUserId(session);
		String rawToken = form != null ? form.getToken() : "";
		String encodedToken = rawToken != null ? URLEncoder.encode(rawToken, StandardCharsets.UTF_8) : "";

		if (userId == null) {
			session.setAttribute("pendingRedirectUrl", "/classroom/invite/accept?token=" + encodedToken);
			String invitedEmail = peopleService.findPendingInviteEmailByToken(rawToken);
			if (invitedEmail != null) {
				session.setAttribute("pendingInviteEmail", invitedEmail);
			}
			redirectAttributes.addFlashAttribute("infoMessage", "Please sign in or create an account to accept your classroom invitation.");
			return "redirect:/login";
		}

		try {
			Integer classroomId = peopleService.acceptInvitation(rawToken, userId);
			session.removeAttribute("pendingRedirectUrl");
			session.removeAttribute("pendingInviteEmail");
			redirectAttributes.addFlashAttribute("successMessage", "Invitation accepted! Welcome to the classroom.");
			return "redirect:/classroom/stream?id=" + classroomId;
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/classroom/invite/accept?token=" + encodedToken;
		}
	}

	@GetMapping("/invite/switch-account")
	public String switchAccountForInvite(
			@RequestParam(value = "token", required = false) String token,
			HttpServletRequest request,
			RedirectAttributes redirectAttributes) {

		HttpSession oldSession = request.getSession(false);
		if (oldSession != null) {
			oldSession.invalidate();
		}
		HttpSession newSession = request.getSession(true);
		String encodedToken = token != null ? URLEncoder.encode(token, StandardCharsets.UTF_8) : "";
		newSession.setAttribute("pendingRedirectUrl", "/classroom/invite/accept?token=" + encodedToken);
		String invitedEmail = peopleService.findPendingInviteEmailByToken(token);
		if (invitedEmail != null) {
			newSession.setAttribute("pendingInviteEmail", invitedEmail);
		}
		redirectAttributes.addFlashAttribute("infoMessage", "Sign in with the invited account to accept this invitation.");
		return "redirect:/login";
	}

	@GetMapping("/archive")
	public String archiveClassroom(@RequestParam("id") Integer classroomId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			classroomService.setArchiveStatus(classroomId, userId, true);
			redirectAttributes.addFlashAttribute("successMessage", "Class moved to Archived classes");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@GetMapping("/restore")
	public String restoreClassroom(@RequestParam("id") Integer classroomId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			classroomService.setArchiveStatus(classroomId, userId, false);
			redirectAttributes.addFlashAttribute("successMessage", "Class restored to active classes.");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@PostMapping("/unenroll")
	public String unenrollClassroom(@RequestParam("classroomId") Integer classroomId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			classroomService.unenrollClassroom(classroomId, userId);
			redirectAttributes.addFlashAttribute("successMessage", "You have unenrolled from the class.");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@PostMapping("/edit")
	public String editClassroom(@ModelAttribute ClassroomEditFormModel form,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			ClassroomEditDto dto = classroomMapper.toEditDto(form);
			classroomService.editClassroom(dto, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Class details updated.");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@PostMapping("/copy")
	public String copyClassroom(@RequestParam("classroomId") Integer classroomId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			ClassroomCardDto copied = classroomService.copyClassroom(classroomId, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					"Created \"" + copied.getTitle() + "\"! Class code: " + copied.getClassCode());
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard";
	}

	@PostMapping("/delete")
	public String deleteClassroom(@RequestParam("classroomId") Integer classroomId,
			@RequestParam(value = "returnTo", required = false) String returnTo,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		try {
			classroomService.deleteClassroom(classroomId, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Class permanently deleted and members notified.");
		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		if ("dashboard".equalsIgnoreCase(returnTo)) {
			return "redirect:/dashboard";
		}
		return "redirect:/classroom/archived";
	}

	@GetMapping("/archived")
	public String showArchivedClasses(HttpSession session, Model model) {
		Integer userId = extractUserId(session);
		if (userId == null) {
			return "redirect:/login";
		}

		Long userLongId = userId.longValue();
		List<ClassroomCardDto> archivedList = dashboardService.getArchivedClasses(userLongId);

		model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
		model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
		model.addAttribute("archivedClasses", archivedList);
		model.addAttribute("archivedCount", archivedList.size());
		model.addAttribute("activePage", "archived");

		return "classroom/archived";
	}

	private List<BannerOptionDto> loadPresetBanners(ServletContext servletContext) {
		if (servletContext == null) {
			return List.of();
		}
		Set<String> fileNames = new LinkedHashSet<>();

		Set<String> resourcePaths = servletContext.getResourcePaths(ClassroomMapper.PRESET_BANNER_PREFIX);
		if (resourcePaths != null) {
			for (String path : resourcePaths) {
				String fileName = path.substring(path.lastIndexOf('/') + 1);
				if (isSupportedBannerFilename(fileName)) {
					fileNames.add(fileName);
				}
			}
		}

		if (fileNames.isEmpty()) {
			String realPath = servletContext.getRealPath(ClassroomMapper.PRESET_BANNER_PREFIX);
			if (realPath != null) {
				File dir = new File(realPath);
				File[] files = dir.listFiles();
				if (files != null) {
					for (File file : files) {
						if (file.isFile() && isSupportedBannerFilename(file.getName())) {
							fileNames.add(file.getName());
						}
					}
				}
			}
		}

		List<String> sortedNames = new ArrayList<>(fileNames);
		sortedNames.sort(Comparator.comparing(name -> name.toLowerCase(Locale.ROOT)));

		List<BannerOptionDto> options = new ArrayList<>(sortedNames.size());
		for (String name : sortedNames) {
			BannerOptionDto dto = classroomMapper.toBannerOptionDto(name);
			if (dto != null) {
				options.add(dto);
			}
		}
		return options;
	}

	private boolean isSupportedBannerFilename(String name) {
		if (name == null || name.isBlank()) {
			return false;
		}
		String lower = name.toLowerCase(Locale.ROOT);
		return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
				|| lower.endsWith(".webp") || lower.endsWith(".svg");
	}

	private Integer extractUserId(HttpSession session) {
		if (session == null) {
			return null;
		}
		Object userObj = session.getAttribute("loggedInUser");
		if (userObj instanceof UserResponseDto dto) {
			return dto.getId();
		}
		return null;
	}
}
