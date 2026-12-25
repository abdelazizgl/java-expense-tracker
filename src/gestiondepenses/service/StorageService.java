package gestiondepenses.service;

import gestiondepenses.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StorageService {

    private final Path filePath;

    public StorageService() {
        String home = System.getProperty("user.home");
        filePath = Paths.get(home, "gestion_depenses_operations.csv");
        ensureFileAndMigrateIfNeeded();
    }

    private void ensureFileAndMigrateIfNeeded() {
        try {
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
                Files.writeString(filePath, "id,date,type,category,amount,note\n");
                return;
            }

            // If file exists, check header and migrate old format
            List<String> lines = Files.readAllLines(filePath);
            if (lines.isEmpty()) {
                Files.writeString(filePath, "id,date,type,category,amount,note\n");
                return;
            }

            String header = lines.get(0).trim().toLowerCase();
            if (!header.startsWith("id,")) {
                // ✅ Migrate old csv (date,type,category,amount,note) -> new with id
                List<Operation> ops = readOldFormat(lines);
                writeAllNewFormat(ops);
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot init/migrate storage file: " + filePath, e);
        }
    }

    // Read old format (first line is header without id)
    private List<Operation> readOldFormat(List<String> lines) {
        List<Operation> ops = new ArrayList<>();
        long id = 1;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.trim().isEmpty()) continue;

            String[] p = line.split(",", 5);
            if (p.length < 4) continue;

            LocalDate date = LocalDate.parse(p[0].trim());

            OperationType type = OperationType.fromString(p[1]);
            if (type == null) continue;

            Category cat;
            try {
                cat = Category.valueOf(p[2].trim().toUpperCase());
            } catch (Exception e) {
                cat = Category.AUTRE;
            }

            double amount = Double.parseDouble(p[3].trim());
            String note = (p.length == 5) ? p[4] : "";

            ops.add(new Operation(id++, date, type, cat, amount, note));
        }

        return ops;
    }

    private long nextId() {
        long max = 0;
        for (Operation o : loadAll()) {
            if (o.getId() > max) max = o.getId();
        }
        return max + 1;
    }

    public void add(Operation op) {
        // ✅ ensure id
        if (op.getId() <= 0) op.setId(nextId());

        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            String typeValue = op.getType().name();
            String catValue = op.getCategory().name();

            // keep commas safe
            String safeNote = op.getNote() == null ? "" : op.getNote().replace(",", " ");

            bw.write(op.getId() + "," + op.getDate() + "," + typeValue + "," + catValue + "," + op.getAmount() + "," + safeNote);
            bw.newLine();

        } catch (IOException e) {
            throw new RuntimeException("Cannot save operation", e);
        }
    }

    public List<Operation> loadAll() {
        List<Operation> ops = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            String line;
            boolean first = true;

            boolean hasIdHeader = false;

            while ((line = br.readLine()) != null) {
                if (first) {
                    first = false;
                    String h = line.trim().toLowerCase();
                    hasIdHeader = h.startsWith("id,");
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                if (hasIdHeader) {
                    // id,date,type,category,amount,note
                    String[] p = line.split(",", 6);
                    if (p.length < 5) continue;

                    long id = Long.parseLong(p[0].trim());
                    LocalDate date = LocalDate.parse(p[1].trim());

                    OperationType type = OperationType.fromString(p[2]);
                    if (type == null) continue;

                    Category cat;
                    try {
                        cat = Category.valueOf(p[3].trim().toUpperCase());
                    } catch (Exception e) {
                        cat = Category.AUTRE;
                    }

                    double amount = Double.parseDouble(p[4].trim());
                    String note = (p.length == 6) ? p[5] : "";

                    ops.add(new Operation(id, date, type, cat, amount, note));

                } else {
                    // old format (should not happen after migration, but safe)
                    String[] p = line.split(",", 5);
                    if (p.length < 4) continue;

                    LocalDate date = LocalDate.parse(p[0].trim());
                    OperationType type = OperationType.fromString(p[1]);
                    if (type == null) continue;

                    Category cat;
                    try {
                        cat = Category.valueOf(p[2].trim().toUpperCase());
                    } catch (Exception e) {
                        cat = Category.AUTRE;
                    }

                    double amount = Double.parseDouble(p[3].trim());
                    String note = (p.length == 5) ? p[4] : "";

                    // assign temp id
                    ops.add(new Operation(0L, date, type, cat, amount, note));
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read operations", e);
        }

        return ops;
    }

    public void update(Operation updated) {
        List<Operation> ops = loadAll();
        boolean found = false;

        for (int i = 0; i < ops.size(); i++) {
            if (ops.get(i).getId() == updated.getId()) {
                ops.set(i, updated);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new RuntimeException("Operation not found for update (id=" + updated.getId() + ")");
        }

        writeAllNewFormat(ops);
    }

    public void deleteById(long id) {
        List<Operation> ops = loadAll();
        List<Operation> kept = new ArrayList<>();

        for (Operation o : ops) {
            if (o.getId() != id) kept.add(o);
        }

        writeAllNewFormat(kept);
    }

    private void writeAllNewFormat(List<Operation> ops) {
        // Ensure all have ids
        long id = 1;
        for (Operation o : ops) {
            if (o.getId() <= 0) o.setId(id++);
        }

        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardOpenOption.TRUNCATE_EXISTING)) {
            bw.write("id,date,type,category,amount,note");
            bw.newLine();

            for (Operation op : ops) {
                String safeNote = op.getNote() == null ? "" : op.getNote().replace(",", " ");
                bw.write(op.getId() + "," + op.getDate() + "," + op.getType().name() + "," +
                        op.getCategory().name() + "," + op.getAmount() + "," + safeNote);
                bw.newLine();
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot rewrite operations file", e);
        }
    }
}
