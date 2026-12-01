package edu.utsa.cs3443.budgetbuddydeals.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Saves the subscriptions and discounts a student tracks in data/entries.csv.
 * My Subscriptions and Savings History should read them with {@link #getEntries()}.
 *
 * Columns: id, entryType, category, brand, details, cost, billingCycle,
 * amountSaved, startDate, expirationDate, link
 */
public class EntryManager {
    static final String HEADER = "id,entryType,category,brand,details,cost,"
            + "billingCycle,amountSaved,startDate,expirationDate,link";

    private final Path file;

    public EntryManager() {
        this(Path.of(System.getProperty("user.dir"), "data", "entries.csv"));
    }

    public EntryManager(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    public List<TrackedEntry> getEntries() throws IOException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }

        List<TrackedEntry> entries = new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        for (String line : lines) {
            if (line == null || line.isBlank() || line.startsWith("id,")) {
                continue;
            }

            List<String> columns = parseCsvLine(line);
            if (columns.size() != 11) {
                continue;
            }

            try {
                entries.add(new TrackedEntry(
                        columns.get(0),
                        columns.get(1),
                        columns.get(2),
                        columns.get(3),
                        columns.get(4),
                        Double.parseDouble(columns.get(5)),
                        columns.get(6),
                        Double.parseDouble(columns.get(7)),
                        LocalDate.parse(columns.get(8)),
                        LocalDate.parse(columns.get(9)),
                        columns.get(10)
                ));
            } catch (RuntimeException ignored) {
                // Skip a damaged row so one bad line does not hide the rest.
            }
        }

        return entries;
    }

    public TrackedEntry addEntry(TrackedEntry entry) throws IOException {
        List<TrackedEntry> entries = getEntries();
        String id = entry.getId();
        if (id == null || id.isBlank()) {
            id = nextId(entries);
            entry = copyWithId(entry, id);
        }
        entries.add(entry);
        writeEntries(entries);
        return entry;
    }

    /** Replaces the saved entry that has the same id (used when editing). */
    public TrackedEntry updateEntry(TrackedEntry updated) throws IOException {
        List<TrackedEntry> entries = getEntries();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getId().equals(updated.getId())) {
                entries.set(i, updated);
                writeEntries(entries);
                return updated;
            }
        }
        throw new IOException("No saved entry with id " + updated.getId());
    }

    /** Removes the saved entry with this id. Returns false if none matched. */
    public boolean deleteEntry(String id) throws IOException {
        List<TrackedEntry> entries = getEntries();
        boolean removed = entries.removeIf(entry -> entry.getId().equals(id));
        if (removed) {
            writeEntries(entries);
        }
        return removed;
    }

    private void writeEntries(List<TrackedEntry> entries) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (TrackedEntry entry : entries) {
            lines.add(toCsv(entry));
        }

        Path temp = file.resolveSibling(file.getFileName().toString() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(temp, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String nextId(List<TrackedEntry> entries) {
        int max = 0;
        for (TrackedEntry entry : entries) {
            try {
                max = Math.max(max, Integer.parseInt(entry.getId()));
            } catch (NumberFormatException ignored) {
                // Ignore ids that are not numbers.
            }
        }
        return Integer.toString(max + 1);
    }

    private TrackedEntry copyWithId(TrackedEntry entry, String id) {
        return new TrackedEntry(
                id,
                entry.getEntryType(),
                entry.getCategory(),
                entry.getBrand(),
                entry.getDetails(),
                entry.getCost(),
                entry.getBillingCycle(),
                entry.getAmountSaved(),
                entry.getStartDate(),
                entry.getExpirationDate(),
                entry.getLink()
        );
    }

    private String toCsv(TrackedEntry entry) {
        return String.join(",",
                escape(entry.getId()),
                escape(entry.getEntryType()),
                escape(entry.getCategory()),
                escape(entry.getBrand()),
                escape(entry.getDetails()),
                String.format(Locale.US, "%.2f", entry.getCost()),
                escape(entry.getBillingCycle()),
                String.format(Locale.US, "%.2f", entry.getAmountSaved()),
                entry.getStartDate().toString(),
                entry.getExpirationDate().toString(),
                escape(entry.getLink())
        );
    }

    static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        boolean mustQuote = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0;
        String escaped = value.replace("\"", "\"\"");
        if (mustQuote) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (inQuotes) {
                if (character == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(character);
                }
            } else if (character == '"') {
                inQuotes = true;
            } else if (character == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }

        fields.add(current.toString());
        return fields;
    }
}
