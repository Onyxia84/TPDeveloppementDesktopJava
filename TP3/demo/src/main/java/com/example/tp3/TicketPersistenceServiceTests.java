package com.example.tp3;

import java.time.LocalDate;

public class TicketPersistenceServiceTests {

    public static void main(String[] args) {
        // TODO-1
        DatabaseManager.initializeDatabase();

        // TODO-2
        TicketPersistenceService service = new TicketPersistenceService();

        // TODO-3
        service.deleteAllTickets();

        // TODO-4
        SupportTicket t1 = new SupportTicket(
                "Erreur login", "Alice Martin", "Haute",
                LocalDate.now(), "Page blanche au login", true, "Ouvert"
        );
        SupportTicket t2 = new SupportTicket(
                "Lenteur réseau", "Bob Durand", "Moyenne",
                LocalDate.now(), "Temps de réponse élevé", false, "En cours"
        );
        service.createTicket(t1);
        service.createTicket(t2);

        // TODO-5
        assert service.getTickets().size() == 2 : "Il devrait y avoir 2 tickets";
        System.out.println("✅ ObservableList contient " + service.getTickets().size() + " tickets");

        // TODO-6
        service.search("Alice");
        assert service.getTickets().size() == 1 : "La recherche 'Alice' devrait retourner 1 ticket";
        System.out.println("✅ Search 'Alice' OK - " + service.getTickets().size() + " résultat(s)");

        service.search("");
        assert service.getTickets().size() == 2 : "Recherche vide devrait retourner tous les tickets";
        System.out.println("✅ Search vide OK - " + service.getTickets().size() + " résultat(s)");

        // TODO-7
        service.deleteAllTickets();
        assert service.getTickets().isEmpty() : "La liste devrait être vide";
        System.out.println("✅ deleteAllTickets OK - liste vide");

        System.out.println("\n🎉 Tous les tests du service sont passés avec succès !");
    }
}
