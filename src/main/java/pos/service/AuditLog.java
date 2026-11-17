package pos.service;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple audit trail. Every domain event the cashier triggers is appended to
 * an in-memory list (used by tests and the console) and, when a path is given,
 * to a text file so that a demo run leaves evidence behind.
 */
public class AuditLog {

    private final List<String> entries = new ArrayList<>();
    private final Path file;

    public AuditLog() {
        this(null);
    }

    public AuditLog(Path file) {
        this.file = file;
    }

    public void log(String message) {
        String entry = LocalDateTime.now() + " | " + message;
        entries.add(entry);
        if (file != null) {
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                w.write(entry);
                w.write(System.lineSeparator());
            } catch (IOException e) {
                // Logging must never break a sale; report and continue.
                System.err.println("Audit log write failed: " + e.getMessage());
            }
        }
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
