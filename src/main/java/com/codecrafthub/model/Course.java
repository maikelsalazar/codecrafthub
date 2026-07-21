package com.codecrafthub.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Course model representing a learning course to track.
 * JSON mapping:
 * - target_date -> LocalDate (yyyy-MM-dd)
 * - created_at -> LocalDateTime (auto-generated on create)
 * - id, name, description are standard fields
 * - status uses a small enum with allowed values
 */
public class Course {

    private Long id;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "description is required")
    private String description;

    // Map to JSON field "target_date"
    @JsonProperty("target_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "target_date is required")
    private LocalDate targetDate;

    // Status must be one of Not Started / In Progress / Completed
    @NotNull(message = "status is required")
    private Status status;

    // Map to JSON field "created_at"
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    public Course() {
    }

    public Course(Long id, String name, String description, LocalDate targetDate, Status status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.targetDate = targetDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Status enum with mappings to human-friendly strings in JSON.
     * The JSON values for status will be the strings:
     * "Not Started", "In Progress", "Completed"
     */
    public enum Status {
        NOT_STARTED("Not Started"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed");

        private final String display;

        Status(String display) { this.display = display; }

        @JsonValue
        public String getDisplay() { return display; }

        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        public static Status fromDisplay(String value) {
            if (value == null) return null;
            for (Status s : Status.values()) {
                if (s.display.equalsIgnoreCase(value)) return s;
            }
            throw new IllegalArgumentException("Invalid status: " + value);
        }
    }
}
