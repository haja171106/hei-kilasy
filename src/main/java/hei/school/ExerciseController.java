package hei.school;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExerciseController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline NULLS LAST, id", (rs, i) -> mapExercise(rs));
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        List<Exercise> found = jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", (rs, i) -> mapExercise(rs), id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercise not found"));
        }
        return ResponseEntity.ok(found.get(0));
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "title is required"));
        }

        LocalDate deadline = null;
        if (body.get("deadline") != null) {
            try {
                deadline = LocalDate.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                return ResponseEntity.badRequest().body(Map.of("error", "deadline must use YYYY-MM-DD format"));
            }
            if (deadline.isBefore(LocalDate.now())) {
                return ResponseEntity.badRequest().body(Map.of("error", "deadline must be in the future"));
            }
        }

        Integer durationMinutes = null;
        if (body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();
            if (durationMinutes <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "durationMinutes must be positive"));
            }
        }
        if (deadline == null && durationMinutes == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "deadline or durationMinutes is required"));
        }

        double maxPoints = body.get("maxPoints") == null ? 20 : ((Number) body.get("maxPoints")).doubleValue();
        if (maxPoints <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "maxPoints must be positive"));
        }
        long teacherId = body.get("teacherId") == null ? 1 : ((Number) body.get("teacherId")).longValue();

        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) VALUES (?, ?, ?, ?, ?, ?)",
                teacherId, title, body.get("description"), maxPoints,
                deadline == null ? null : java.sql.Date.valueOf(deadline), durationMinutes);
        Long id = jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("maxPoints", maxPoints);
        result.put("deadline", deadline);
        result.put("durationMinutes", durationMinutes);
        return ResponseEntity.status(201).body(result);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "studentId is required"));
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        List<Map<String, Object>> exercises = jdbcTemplate.queryForList(
                "SELECT duration_minutes FROM exercise WHERE id = ?", id);
        if (exercises.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercise not found"));
        }
        Integer duration = (Integer) exercises.get(0).get("duration_minutes");
        if (duration == null) {
            return ResponseEntity.unprocessableEntity().body(Map.of("error", "This exercise is not timed"));
        }
        Integer studentExists = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student WHERE id = ?", Integer.class, studentId);
        if (studentExists == null || studentExists == 0) {
            return ResponseEntity.status(404).body(Map.of("error", "Student not found"));
        }

        List<Map<String, Object>> existing = jdbcTemplate.queryForList(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?", id, studentId);
        LocalDateTime startedAt;
        boolean alreadyStarted = !existing.isEmpty();
        if (alreadyStarted) {
            startedAt = ((java.sql.Timestamp) existing.get(0).get("started_at")).toLocalDateTime();
        } else {
            startedAt = LocalDateTime.now();
            jdbcTemplate.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                    id, studentId, java.sql.Timestamp.valueOf(startedAt));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", id);
        result.put("studentId", studentId);
        result.put("startedAt", startedAt);
        result.put("durationMinutes", duration);
        result.put("expiresAt", startedAt.plusMinutes(duration));
        result.put("alreadyStarted", alreadyStarted);
        return ResponseEntity.status(201).body(result);
    }

    private Exercise mapExercise(java.sql.ResultSet rs) throws java.sql.SQLException {
        Exercise e = new Exercise();
        e.setId(rs.getLong("id"));
        e.setTeacherId(rs.getLong("teacher_id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setMaxPoints(rs.getDouble("max_points"));
        java.sql.Date deadline = rs.getDate("deadline");
        e.setDeadline(deadline == null ? null : deadline.toLocalDate());
        e.setDurationMinutes((Integer) rs.getObject("duration_minutes"));
        return e;
    }
}
