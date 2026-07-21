package com.codecrafthub.controller;

import com.codecrafthub.model.Course;
import com.codecrafthub.model.Course.Status;
import com.codecrafthub.service.CourseService;
import com.codecrafthub.service.CourseService.NotFoundException;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller exposing CRUD endpoints under /api/courses
 * All endpoints: POST, GET (all), GET by id, PUT by id, DELETE by id
 * Added: GET /api/courses/stats for simple statistics
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    // CREATE: POST /api/courses
    @PostMapping
    public ResponseEntity<Course> create(@RequestBody @Valid Course course) {
        try {
            Course created = service.create(course);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Missing required fields or invalid input
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .header("X-Error", e.getMessage())
                    .build();
        } catch (Exception e) {
            // File I/O or unexpected error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // READ: GET /api/courses
    @GetMapping
    public ResponseEntity<List<Course>> getAll() {
        try {
            List<Course> courses = service.getAll();
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // READ: GET /api/courses/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        try {
            Optional<Course> course = service.getById(id);
            return course.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // UPDATE: PUT /api/courses/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Course> update(@PathVariable Long id, @RequestBody @Valid Course updated) {
        try {
            Optional<Course> updatedCourse = service.update(id, updated);
            return updatedCourse.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // DELETE: DELETE /api/courses/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            boolean deleted = service.delete(id);
            return deleted ? ResponseEntity.noContent().build()
                    : ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // NEW: GET /api/courses/stats
    @GetMapping("/stats")
    public StatsResponse getStats() {
        List<Course> all = service.getAll();
        long total = all.size();
        long notStarted = all.stream().filter(c -> c.getStatus() == Status.NOT_STARTED).count();
        long inProgress = all.stream().filter(c -> c.getStatus() == Status.IN_PROGRESS).count();
        long completed = all.stream().filter(c -> c.getStatus() == Status.COMPLETED).count();

        return new StatsResponse(total, notStarted, inProgress, completed);
    }

    // Simple error payload for client-friendly messages (optional enhancement)
    private static class ErrorResponse {
        private String message;
        private long timestamp;

        public ErrorResponse(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
    }

    // Stats response payload
    public static class StatsResponse {
        private final long total;
        private final long notStarted;
        private final long inProgress;
        private final long completed;

        public StatsResponse(long total, long notStarted, long inProgress, long completed) {
            this.total = total;
            this.notStarted = notStarted;
            this.inProgress = inProgress;
            this.completed = completed;
        }

        public long getTotal() { return total; }
        public long getNotStarted() { return notStarted; }
        public long getInProgress() { return inProgress; }
        public long getCompleted() { return completed; }
    }
}
