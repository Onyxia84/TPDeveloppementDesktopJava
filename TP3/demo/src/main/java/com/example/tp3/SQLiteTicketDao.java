package com.example.tp3;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLiteTicketDao implements TicketDao {

    private SupportTicket mapRow(ResultSet rs) throws SQLException {
        return new SupportTicket(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("customer_name"),
                rs.getString("priority"),
                LocalDate.parse(rs.getString("created_at")),
                rs.getString("description"),
                rs.getInt("urgent") == 1,
                rs.getString("status")
        );
    }

    @Override
    public SupportTicket insert(SupportTicket ticket) {
        String sql = "INSERT INTO support_tickets (title, customer_name, priority, created_at, description, urgent, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getCustomerName());
            ps.setString(3, ticket.getPriority());
            ps.setString(4, ticket.getCreatedAt().toString());
            ps.setString(5, ticket.getDescription());
            ps.setInt(6, ticket.isUrgent() ? 1 : 0);
            ps.setString(7, ticket.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return ticket.withId(keys.getLong(1));
                }
            }
            throw new SQLException("Aucune clé générée");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<SupportTicket> findAll() {
        String sql = "SELECT * FROM support_tickets ORDER BY id DESC";
        List<SupportTicket> tickets = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tickets.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return tickets;
    }

    @Override
    public Optional<SupportTicket> findById(long id) {
        String sql = "SELECT * FROM support_tickets WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public List<SupportTicket> searchByTitleOrCustomer(String keyword) {
        String sql = "SELECT * FROM support_tickets WHERE title LIKE ? OR customer_name LIKE ? ORDER BY id DESC";
        List<SupportTicket> tickets = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return tickets;
    }

    @Override
    public void update(SupportTicket ticket) {
        String sql = "UPDATE support_tickets SET title = ?, customer_name = ?, priority = ?, created_at = ?, description = ?, urgent = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getCustomerName());
            ps.setString(3, ticket.getPriority());
            ps.setString(4, ticket.getCreatedAt().toString());
            ps.setString(5, ticket.getDescription());
            ps.setInt(6, ticket.isUrgent() ? 1 : 0);
            ps.setString(7, ticket.getStatus());
            ps.setLong(8, ticket.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(long id) {
        String sql = "DELETE FROM support_tickets WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteAll() {
        String sql = "DELETE FROM support_tickets";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
