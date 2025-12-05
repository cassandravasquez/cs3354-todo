package edu.txstate.cs3354.todo.storage;

import edu.txstate.cs3354.todo.model.Task;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Base64;

public class TaskRepository {
    private final Path file;
    private final List<Task> tasks = new ArrayList<>();

    // Format per line (TSV):
    // id \t completed \t createdAt \t base64(title)
    public TaskRepository(Path file) {
        this.file = Objects.requireNonNull(file);
        load();
    }

    public List<Task> getAll() {
        return Collections.unmodifiableList(tasks);
    }

    public void add(Task task) {
        tasks.add(task);
        save();
    }

    public void delete(Task task) {
        tasks.remove(task);
        save();
    }

    public void save() {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);

            try (BufferedWriter w = Files.newBufferedWriter(
                    file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

                for (Task t : tasks) {
                    w.write(serialize(t));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save: " + file.toAbsolutePath(), e);
        }
    }

    public void load() {
        tasks.clear();
        if (!Files.exists(file)) return;

        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) continue;
                try {
                    tasks.add(deserialize(line));
                } catch (Exception ignoredBadLine) {
                    // skip bad line
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load: " + file.toAbsolutePath(), e);
        }
    }

    private static String serialize(Task t) {
        String id = t.getId().toString();
        String completed = Boolean.toString(t.isCompleted());
        String createdAt = t.getCreatedAt().toString();
        String titleB64 = b64(t.getTitle());
        return String.join("\t", id, completed, createdAt, titleB64);
    }

    private static Task deserialize(String line) {
        String[] p = line.split("\t", -1);
        if (p.length < 4) throw new IllegalArgumentException("Bad row");

        UUID id = UUID.fromString(p[0]);
        boolean completed = Boolean.parseBoolean(p[1]);
        LocalDateTime createdAt = LocalDateTime.parse(p[2]);
        String title = unb64(p[3]);

        return new Task(id, title, completed, createdAt);
    }

    private static String b64(String s) {
        byte[] bytes = (s == null ? "" : s).getBytes(StandardCharsets.UTF_8);
        return Base64.getUrlEncoder().encodeToString(bytes);
    }

    private static String unb64(String s) {
        if (s == null || s.isBlank()) return "";
        return new String(Base64.getUrlDecoder().decode(s), StandardCharsets.UTF_8);
    }
}
