package edu.txstate.cs3354.todo.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Task {
    private final UUID id;
    private String title;
    private boolean completed;
    private final LocalDateTime createdAt;

    public Task(UUID id, String title, boolean completed, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id);
        this.createdAt = Objects.requireNonNull(createdAt);
        setTitle(title);
        this.completed = completed;
    }

    public static Task create(String title) {
        return new Task(UUID.randomUUID(), title, false, LocalDateTime.now());
    }

    public UUID getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        String t = (title == null) ? "" : title.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Title cannot be empty.");
        this.title = t;
    }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task task)) return false;
        return id.equals(task.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
