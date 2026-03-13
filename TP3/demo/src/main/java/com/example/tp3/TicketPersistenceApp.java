package com.example.tp3;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TicketPersistenceApp extends Application {

    private TicketPersistenceService service;

    private TextField titleField, customerField, searchField;
    private ComboBox<String> priorityBox, statusBox;
    private DatePicker datePicker;
    private TextArea descriptionArea;
    private CheckBox urgentCheck;
    private Label statusLabel;
    private TableView<SupportTicket> tableView;

    @Override
    public void start(Stage stage) {
        DatabaseManager.initializeDatabase();
        service = new TicketPersistenceService();

        // --- Formulaire ---
        titleField = new TextField();
        titleField.setPromptText("Titre");
        customerField = new TextField();
        customerField.setPromptText("Nom du client");

        priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Basse", "Moyenne", "Haute", "Critique");
        priorityBox.setValue("Moyenne");

        statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Ouvert", "En cours", "Résolu", "Fermé");
        statusBox.setValue("Ouvert");

        datePicker = new DatePicker(LocalDate.now());

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(3);

        urgentCheck = new CheckBox("Urgent");

        statusLabel = new Label("");
        statusLabel.getStyleClass().add("status-label");

        searchField = new TextField();
        searchField.setPromptText("Rechercher par titre ou client...");

        VBox formBox = new VBox(8,
                new Label("Titre :"), titleField,
                new Label("Client :"), customerField,
                new Label("Priorité :"), priorityBox,
                new Label("Statut :"), statusBox,
                new Label("Date :"), datePicker,
                new Label("Description :"), descriptionArea,
                urgentCheck
        );
        formBox.setPadding(new Insets(10));

        // --- TableView ---
        tableView = new TableView<>();

        TableColumn<SupportTicket, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<SupportTicket, String> titleCol = new TableColumn<>("Titre");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(150);

        TableColumn<SupportTicket, String> customerCol = new TableColumn<>("Client");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        customerCol.setPrefWidth(120);

        TableColumn<SupportTicket, String> priorityCol = new TableColumn<>("Priorité");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        priorityCol.setPrefWidth(80);

        TableColumn<SupportTicket, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateCol.setPrefWidth(100);

        TableColumn<SupportTicket, Boolean> urgentCol = new TableColumn<>("Urgent");
        urgentCol.setCellValueFactory(new PropertyValueFactory<>("urgent"));
        urgentCol.setPrefWidth(60);

        TableColumn<SupportTicket, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(90);

        tableView.getColumns().addAll(idCol, titleCol, customerCol, priorityCol, dateCol, urgentCol, statusCol);
        tableView.setItems(service.getTickets());

        // --- Boutons ---
        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");
        Button resetButton = new Button("Réinitialiser");
        Button reloadButton = new Button("Recharger");
        Button exportButton = new Button("Exporter CSV");

        addButton.getStyleClass().add("button-add");
        updateButton.getStyleClass().add("button-update");
        deleteButton.getStyleClass().add("button-delete");

        HBox buttonBar = new HBox(10, addButton, updateButton, deleteButton, resetButton, reloadButton, exportButton);
        buttonBar.setPadding(new Insets(10));

        // --- Actions ---
        addButton.setOnAction(e -> {
            try {
                SupportTicket ticket = buildTicketFromForm();
                service.createTicket(ticket);
                clearForm();
                statusLabel.setText("Ticket ajouté avec succès.");
            } catch (Exception ex) {
                statusLabel.setText("Erreur : " + ex.getMessage());
            }
        });

        updateButton.setOnAction(e -> {
            SupportTicket selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Veuillez sélectionner un ticket.");
                return;
            }
            try {
                SupportTicket updated = buildTicketFromForm().withId(selected.getId());
                service.updateTicket(updated);
                clearForm();
                statusLabel.setText("Ticket modifié avec succès.");
            } catch (Exception ex) {
                statusLabel.setText("Erreur : " + ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            SupportTicket selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Veuillez sélectionner un ticket.");
                return;
            }
            service.deleteTicket(selected.getId());
            clearForm();
            statusLabel.setText("Ticket supprimé.");
        });

        resetButton.setOnAction(e -> {
            clearForm();
            tableView.getSelectionModel().clearSelection();
            statusLabel.setText("");
        });

        reloadButton.setOnAction(e -> {
            service.refresh();
            statusLabel.setText("Données rechargées.");
        });

        exportButton.setOnAction(e -> {
            try {
                TicketExporter.exportToCsv(service.getTickets(), "tickets_export.csv");
                statusLabel.setText("Export CSV effectué.");
            } catch (Exception ex) {
                statusLabel.setText("Erreur export : " + ex.getMessage());
            }
        });

        // Clic sur une ligne du tableau
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fillFormFromTicket(newVal);
            }
        });

        // Recherche
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isBlank()) {
                tableView.setItems(service.getTickets());
            } else {
                tableView.setItems(javafx.collections.FXCollections.observableArrayList(service.search(newVal)));
            }
        });

        // --- Layout principal ---
        VBox rightPane = new VBox(10, searchField, tableView, buttonBar, statusLabel);
        rightPane.setPadding(new Insets(10));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        HBox root = new HBox(15, formBox, rightPane);
        HBox.setHgrow(rightPane, Priority.ALWAYS);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/tp3/style.css").toExternalForm());

        stage.setTitle("Gestion des Tickets de Support");
        stage.setScene(scene);
        stage.show();
    }

    private SupportTicket buildTicketFromForm() {
        return new SupportTicket(
                titleField.getText(),
                customerField.getText(),
                priorityBox.getValue(),
                datePicker.getValue(),
                descriptionArea.getText(),
                urgentCheck.isSelected(),
                statusBox.getValue()
        );
    }

    private void fillFormFromTicket(SupportTicket ticket) {
        titleField.setText(ticket.getTitle());
        customerField.setText(ticket.getCustomerName());
        priorityBox.setValue(ticket.getPriority());
        statusBox.setValue(ticket.getStatus());
        datePicker.setValue(ticket.getCreatedAt());
        descriptionArea.setText(ticket.getDescription());
        urgentCheck.setSelected(ticket.isUrgent());
    }

    private void clearForm() {
        titleField.clear();
        customerField.clear();
        priorityBox.setValue("Moyenne");
        statusBox.setValue("Ouvert");
        datePicker.setValue(LocalDate.now());
        descriptionArea.clear();
        urgentCheck.setSelected(false);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
