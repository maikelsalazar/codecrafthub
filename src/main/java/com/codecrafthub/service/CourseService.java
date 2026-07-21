package com.codecrafthub.service;

import com.codecrafthub.model.Course;
import com.codecrafthub.model.Course.Status;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 * Service layer that handles all CRUD operations and JSON-file persistence.
 * All file I/O is done here (no database).
 *
 * Simple, beginner-friendly implementation with basic error handling.
 */
@Service
public class CourseService {

    // JSON storage file path (relative to project root)
    private static final Path STORAGE_PATH = Paths.get("courses.json");
    private final ObjectMapper objectMapper = new ObjectMapper();

    // In-memory cache of courses for quick access during runtime
    private List<Course> cache = new ArrayList<>();

    // Tracks the next id to assign (starts at 1)
    private long nextId = 1;

    public CourseService() {
        initializeStorage();
    }

    // Initialize storage: create file if missing, load data, compute nextId
    private synchronized void initializeStorage() {
        try {
            // Ensure directory exists (if a directory is part of the path)
            if (STORAGE_PATH.getParent() != null) {
                Files.createDirectories(STORAGE_PATH.getParent());
            }

            // If file doesn't exist, create with empty array
            if (Files.notExists(STORAGE_PATH)) {
                Files.write(STORAGE_PATH, "[]".getBytes());
                cache = new ArrayList<>();
                nextId = 1;
                return;
            }

            // Load existing data
            TypeReference<List<Course>> typeRef = new TypeReference<List<Course>>() {};
            List<Course> loaded = objectMapper.readValue(STORAGE_PATH.toFile(), typeRef);
            cache = loaded != null ? loaded : new ArrayList<>();

            // Compute nextId from current data
            long maxId = cache.stream().mapToLong(Course::getId).max().orElse(0L);
            nextId = maxId + 1;
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize storage (read)", e);
        }
    }

    // Persist the in-memory list to the JSON file
    private synchronized void persist() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(STORAGE_PATH.toFile(), cache);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write storage file", e);
        }
    }

    // Read all courses
    public synchronized List<Course> getAll() {
        // Return a copy to avoid external mutation
        return new ArrayList<>(cache);
    }

    // Read a single course by id
    public synchronized Optional<Course> getById(Long id) {
        return cache.stream().filter(c -> c.getId() != null && c.getId().equals(id)).findFirst();
    }

    // Create a new course
    public synchronized Course create(Course course) {
        // Basic validation
        if (course == null) {
            throw new IllegalArgumentException("Course payload is required");
        }
        if (course.getName() == null || course.getName().isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (course.getDescription() == null || course.getDescription().isBlank()) {
            throw new IllegalArgumentException("description is required");
        }
        if (course.getTargetDate() == null) {
            throw new IllegalArgumentException("target_date is required");
        }
        if (course.getStatus() == null) {
            throw new IllegalArgumentException("status is required");
        }

        // Assign ID and timestamp
        course.setId(nextId++);
        if (course.getCreatedAt() == null) {
            course.setCreatedAt(LocalDateTime.now());
        }

        // Persist
        cache.add(course);
        persist();

        return course;
    }

    // Update an existing course (partial updates allowed)
    public synchronized Optional<Course> update(Long id, Course updated) {
        Optional<Course> existingOpt = getById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }
        Course existing = existingOpt.get();

        // Update fields if provided
        if (updated.getName() != null && !updated.getName().isBlank()) {
            existing.setName(updated.getName());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getTargetDate() != null) {
            existing.setTargetDate(updated.getTargetDate());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }

        // Do not modify createdAt
        // Write back
        int idx = cache.indexOf(existing);
        if (idx >= 0) {
            cache.set(idx, existing);
            persist();
        }

        return Optional.of(existing);
    }

    // Delete by id
    public synchronized boolean delete(Long id) {
        boolean removed = cache.removeIf(c -> c.getId() != null && c.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    // Custom exception class for not-found scenarios
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String msg) { super(msg); }
    }
}
