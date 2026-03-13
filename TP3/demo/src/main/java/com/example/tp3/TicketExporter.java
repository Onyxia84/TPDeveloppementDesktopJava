package com.example.tp3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class TicketExporter {

    private TicketExporter() {
    }

    public static void exportToCsv(Collection<SupportTicket> tickets, String filePath) throws IOException {
        Path path = Path.of(filePath);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        List<String> lines = new ArrayList<>();
        lines.add("id,title,customer_name,priority,created_at,description,urgent,status");

        for (SupportTicket t : tickets) {
            lines.add(String.join(",",
                    String.valueOf(t.getId()),
                    escapeCsv(t.getTitle()),
                    escapeCsv(t.getCustomerName()),
                    escapeCsv(t.getPriority()),
                    t.getCreatedAt().toString(),
                    escapeCsv(t.getDescription()),
                    String.valueOf(t.isUrgent()),
                    escapeCsv(t.getStatus())
            ));
        }

        Files.write(path, lines);
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
