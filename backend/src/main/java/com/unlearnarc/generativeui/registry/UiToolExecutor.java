package com.unlearnarc.generativeui.registry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unlearnarc.algoviz.service.AlgorithmService;
import com.unlearnarc.contest.entity.Contest;
import com.unlearnarc.contest.repository.ContestRepository;
import com.unlearnarc.course.dto.CourseResponse;
import com.unlearnarc.course.service.CourseService;
import com.unlearnarc.enrollment.service.LearningProgressService;
import com.unlearnarc.note.service.NoteService;
import com.unlearnarc.quspool.service.QuestionPoolService;
import com.unlearnarc.role.service.RoleService;
import com.unlearnarc.studymaterial.dto.StudyMaterialResponse;
import com.unlearnarc.studymaterial.service.StudyMaterialService;
import com.unlearnarc.topic.dto.TopicResponse;
import com.unlearnarc.topic.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Exposes read-only UnlearnArc catalog & progress APIs as Ollama function tools
 * so the AI grounds its generated UI strictly in real platform resources.
 */
@Component
@RequiredArgsConstructor
public class UiToolExecutor {

    private static final Pattern YT_ID_PATTERN = Pattern.compile(
            "(?:youtu\\.be/|youtube\\.com/(?:watch\\?v=|embed/|shorts/))([a-zA-Z0-9_-]{6,20})");

    private final CourseService courseService;
    private final TopicService topicService;
    private final StudyMaterialService studyMaterialService;
    private final NoteService noteService;
    private final QuestionPoolService poolService;
    private final AlgorithmService algorithmService;
    private final ContestRepository contestRepository;
    private final RoleService roleService;
    private final LearningProgressService progressService;
    private final ObjectMapper mapper;

    public List<Map<String, Object>> toolDefinitions() {
        return List.of(
                tool("list_courses", "List all real courses available in UnlearnArc.", Map.of(), List.of()),
                tool("get_course_details",
                        "Get a real course's topics, study materials (including YouTube videoIds), notes, and quiz pools.",
                        Map.of("courseId", Map.of("type", "string", "description", "The course ID from list_courses")),
                        List.of("courseId")),
                tool("list_algorithms", "List all published interactive algorithm visualizers in UnlearnArc.", Map.of(), List.of()),
                tool("list_contests", "List all published coding contests in UnlearnArc.", Map.of(), List.of()),
                tool("list_roadmaps", "List all career roadmaps/roles available in UnlearnArc.", Map.of(), List.of()),
                tool("get_my_progress",
                        "Get the current student's real completion progress and quiz scores for a course.",
                        Map.of("courseId", Map.of("type", "string", "description", "The course ID")),
                        List.of("courseId"))
        );
    }

    public String execute(String studentId, String name, JsonNode args) {
        try {
            Object result = switch (name) {
                case "list_courses" -> courseService.findAll().stream().map(c -> Map.of(
                        "id", c.getId(),
                        "name", c.getName(),
                        "level", c.getLevel(),
                        "totalTime", c.getTotalTime() != null ? c.getTotalTime().toString() : "00:00:00",
                        "topicsCount", c.getTopicsCount() != null ? c.getTopicsCount() : 0,
                        "resourceRef", "course:" + c.getId(),
                        "link", "/courses/" + c.getId()
                )).toList();

                case "get_course_details" -> buildCourseDetails(args.path("courseId").asText(""));

                case "list_algorithms" -> algorithmService.findPublished().stream().map(a -> Map.of(
                        "slug", a.getSlug(),
                        "title", a.getTitle(),
                        "category", a.getCategory() != null ? a.getCategory() : "",
                        "difficulty", a.getDifficulty() != null ? a.getDifficulty().name() : "",
                        "summary", a.getSummary() != null ? a.getSummary() : "",
                        "resourceRef", "algo:" + a.getSlug(),
                        "link", "/algorithms/" + a.getSlug()
                )).toList();

                case "list_contests" -> contestRepository.findByStatusOrderByStartTimeDesc(Contest.ContestStatus.PUBLISHED)
                        .stream().map(c -> Map.of(
                                "id", c.getId(),
                                "title", c.getTitle(),
                                "durationMinutes", c.getDurationMinutes(),
                                "resourceRef", "contest:" + c.getId(),
                                "link", "/contests/" + c.getId()
                        )).toList();

                case "list_roadmaps" -> roleService.findAll().stream().map(r -> Map.of(
                        "id", r.getId(),
                        "name", r.getName(),
                        "description", r.getDescription() != null ? r.getDescription() : "",
                        "link", "/roadmap"
                )).toList();

                case "get_my_progress" -> progressService.forCourse(studentId, args.path("courseId").asText(""));

                default -> Map.of("error", "Unknown tool: " + name);
            };
            return mapper.writeValueAsString(result);
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}";
        }
    }

    private Map<String, Object> buildCourseDetails(String courseId) {
        CourseResponse course = courseService.findById(courseId);
        List<TopicResponse> topics = topicService.findByCourseId(courseId);
        List<Map<String, Object>> topicViews = new ArrayList<>();
        for (TopicResponse t : topics) {
            List<Map<String, Object>> materials = new ArrayList<>();
            for (StudyMaterialResponse sm : studyMaterialService.findByTopicId(t.getId())) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", sm.getType().name());
                m.put("url", sm.getUrl());
                String ytId = extractYoutubeId(sm.getUrl());
                if (ytId != null) m.put("youtubeVideoId", ytId);
                materials.add(m);
            }
            int noteCount = noteService.findPublishedByTopicId(t.getId()).size();
            int quizPoolCount = poolService.findPoolsByTopic(t.getId()).size();
            Map<String, Object> tv = new LinkedHashMap<>();
            tv.put("id", t.getId());
            tv.put("name", t.getName());
            tv.put("level", t.getLevel());
            tv.put("time", t.getTime() != null ? t.getTime().toString() : "00:00:00");
            tv.put("topicOrder", t.getTopicOrder());
            tv.put("resourceRef", "topic:" + t.getId());
            tv.put("link", "/courses/" + courseId + "?topic=" + t.getId());
            tv.put("quizLink", quizPoolCount > 0
                    ? "/tests?scope=TOPIC&entityId=" + t.getId() + "&courseId=" + courseId
                    : null);
            tv.put("studyMaterials", materials);
            tv.put("publishedNotesCount", noteCount);
            tv.put("quizPoolCount", quizPoolCount);
            topicViews.add(tv);
        }
        int courseQuizPools = poolService.findPoolsByCourse(courseId).size();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", course.getId());
        out.put("name", course.getName());
        out.put("level", course.getLevel());
        out.put("totalTime", course.getTotalTime() != null ? course.getTotalTime().toString() : "00:00:00");
        out.put("link", "/courses/" + course.getId());
        out.put("courseQuizLink", courseQuizPools > 0 ? "/tests?scope=COURSE&entityId=" + course.getId() : null);
        out.put("topics", topicViews);
        return out;
    }

    private String extractYoutubeId(String url) {
        if (url == null) return null;
        Matcher m = YT_ID_PATTERN.matcher(url);
        return m.find() ? m.group(1) : null;
    }

    private Map<String, Object> tool(
            String name,
            String description,
            Map<String, Object> properties,
            List<String> required) {
        return Map.of(
                "type", "function",
                "function", Map.of(
                        "name", name,
                        "description", description,
                        "parameters", Map.of(
                                "type", "object",
                                "properties", properties,
                                "required", required
                        )
                )
        );
    }
}
