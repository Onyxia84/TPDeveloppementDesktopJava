package com.example.tp3;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TicketDaoTests {

    public static void main(String[] args) {
        // TODO-1
        DatabaseManager.initializeDatabase();

        // TODO-2
        SQLiteTicketDao dao = new SQLiteTicketDao();

        // TODO-3
        dao.deleteAll();

        // TODO-4
        SupportTicket ticket = new SupportTicket(
                "Bug connexion", "Jean Dupont", "Haute",
                LocalDate.now(), "Impossible de se connecter", true, "Ouvert"
        );
        SupportTicket inserted = dao.insert(ticket);

        // TODO-5
        assert inserted.getId() > 0 : "L'id devrait être généré";
        System.out.println("✅ Insert OK - id généré : " + inserted.getId());

        // TODO-6
        List<SupportTicket> all = dao.findAll();
        assert !all.isEmpty() : "findAll() ne devrait pas être vide";
        System.out.println("✅ findAll OK - nombre de tickets : " + all.size());

        // TODO-7
        SupportTicket updated = new SupportTicket(
                inserted.getId(), "Bug connexion résolu", "Jean Dupont", "Haute",
                LocalDate.now(), "Problème corrigé", false, "Résolu"
        );
        dao.update(updated);
        Optional<SupportTicket> found = dao.findById(inserted.getId());
        assert found.isPresent() : "Le ticket devrait exister";
        assert found.get().getTitle().equals("Bug connexion résolu") : "Le titre devrait être mis à jour";
        assert found.get().getStatus().equals("Résolu") : "Le statut devrait être mis à jour";
        System.out.println("✅ Update OK - nouveau titre : " + found.get().getTitle());

        // TODO-8
        dao.deleteById(inserted.getId());
        List<SupportTicket> afterDelete = dao.findAll();
        assert afterDelete.isEmpty() : "La table devrait être vide après suppression";
        System.out.println("✅ Delete OK - table vide");

        // TODO-9
        System.out.println("\n🎉 Tous les tests sont passés avec succès !");
    }
}
