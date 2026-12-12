package com.mycompany.restaurant.views;

import com.mycompany.restaurant.models.Reservation;
import com.mycompany.restaurant.services.ReservationService;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Standalone view for table reservations.
 *
 * <p>All reservation data is read and updated through
 * {@link ReservationService}; this view does not access the database
 * directly. It is not wired into the main application navigation yet.</p>
 */
public class ReservationView {

    private final ReservationService reservationService;

    private TableView<Reservation> reservationTable;
    private TextField customerNameField;
    private TextField phoneField;
    private TextField partySizeField;
    private DatePicker datePicker;
    private TextField timeField;
    private TextField tableNumberField;
    private TextField specialRequestsField;

    public ReservationView() {
        this.reservationService = ReservationService.getInstance();
    }

    public BorderPane getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(24));

        VBox content = new VBox(20);
        content.getChildren().addAll(createHeader(), createForm(),
                createTable(), createActions());

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        root.setCenter(scrollPane);

        refreshReservations();
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Table Reservations");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Book a table, then confirm or cancel a selected reservation.");
        subtitle.getStyleClass().add("text-secondary");

        VBox header = new VBox(4, title, subtitle);
        return header;
    }

    private VBox createForm() {
        customerNameField = new TextField();
        customerNameField.setPromptText("Customer name");

        phoneField = new TextField();
        phoneField.setPromptText("Phone number");

        partySizeField = new TextField();
        partySizeField.setPromptText("e.g. 4");

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setPromptText("Reservation date");

        timeField = new TextField();
        timeField.setPromptText("HH:mm, e.g. 19:30");

        tableNumberField = new TextField();
        tableNumberField.setPromptText("Optional, e.g. 5");

        specialRequestsField = new TextField();
        specialRequestsField.setPromptText("Special requests (optional)");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(formLabel("Customer name *"), 0, 0);
        grid.add(customerNameField, 1, 0);
        grid.add(formLabel("Phone"), 2, 0);
        grid.add(phoneField, 3, 0);
        grid.add(formLabel("Party size *"), 0, 1);
        grid.add(partySizeField, 1, 1);
        grid.add(formLabel("Table number"), 2, 1);
        grid.add(tableNumberField, 3, 1);
        grid.add(formLabel("Date *"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(formLabel("Time (HH:mm) *"), 2, 2);
        grid.add(timeField, 3, 2);
        grid.add(formLabel("Special requests"), 0, 3);
        grid.add(specialRequestsField, 1, 3, 3, 1);
        GridPane.setHgrow(customerNameField, Priority.ALWAYS);
        GridPane.setHgrow(phoneField, Priority.ALWAYS);
        GridPane.setHgrow(specialRequestsField, Priority.ALWAYS);

        Button addButton = new Button("Add Reservation");
        addButton.getStyleClass().add("btn-primary");
        addButton.setOnAction(event -> addReservation());

        Label formTitle = new Label("New Reservation");
        formTitle.getStyleClass().add("section-title");

        VBox form = new VBox(14, formTitle, grid, addButton);
        form.getStyleClass().add("card");
        form.setPadding(new Insets(20));
        return form;
    }

    private Label formLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        return label;
    }

    private TableView<Reservation> createTable() {
        reservationTable = new TableView<>();
        reservationTable.setPlaceholder(
                new Label("No reservations yet. Add one using the form above."));

        TableColumn<Reservation, String> customerColumn =
                new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(
                cell -> cell.getValue().customerNameProperty());
        customerColumn.setPrefWidth(170);

        TableColumn<Reservation, String> phoneColumn =
                new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(
                cell -> cell.getValue().phoneNumberProperty());
        phoneColumn.setPrefWidth(140);

        TableColumn<Reservation, Integer> partySizeColumn =
                new TableColumn<>("Party Size");
        partySizeColumn.setCellValueFactory(
                cell -> cell.getValue().partySizeProperty().asObject());
        partySizeColumn.setPrefWidth(90);

        TableColumn<Reservation, String> dateTimeColumn =
                new TableColumn<>("Date / Time");
        dateTimeColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFormattedDateTime()));
        dateTimeColumn.setPrefWidth(170);

        TableColumn<Reservation, Integer> tableColumn =
                new TableColumn<>("Table");
        tableColumn.setCellValueFactory(
                cell -> cell.getValue().tableNumberProperty().asObject());
        tableColumn.setPrefWidth(70);

        TableColumn<Reservation, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(
                cell -> cell.getValue().statusProperty());
        statusColumn.setPrefWidth(110);

        TableColumn<Reservation, String> requestsColumn =
                new TableColumn<>("Special Requests");
        requestsColumn.setCellValueFactory(
                cell -> cell.getValue().specialRequestsProperty());
        requestsColumn.setPrefWidth(220);

        reservationTable.getColumns().addAll(customerColumn, phoneColumn,
                partySizeColumn, dateTimeColumn, tableColumn, statusColumn,
                requestsColumn);
        reservationTable.setPrefHeight(320);
        VBox.setVgrow(reservationTable, Priority.ALWAYS);
        return reservationTable;
    }

    private HBox createActions() {
        Button confirmButton = new Button("Confirm Selected");
        confirmButton.getStyleClass().add("btn-success");
        confirmButton.setOnAction(event -> confirmSelectedReservation());

        Button cancelButton = new Button("Cancel Selected");
        cancelButton.getStyleClass().add("btn-danger");
        cancelButton.setOnAction(event -> cancelSelectedReservation());

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("btn-ghost");
        refreshButton.setOnAction(event -> refreshReservations());

        Label hint = new Label(
                "Confirm uses the table number above, or the selected "
                + "reservation's table when that field is blank.");
        hint.getStyleClass().add("text-secondary");

        HBox actions = new HBox(12, confirmButton, cancelButton,
                refreshButton, hint);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private void addReservation() {
        String customerName = customerNameField.getText().trim();
        if (customerName.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Missing Customer Name",
                    "Please enter the customer name.");
            return;
        }

        int partySize;
        try {
            partySize = Integer.parseInt(partySizeField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Party Size",
                    "Please enter the party size as a whole number.");
            return;
        }
        if (partySize <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Party Size",
                    "Party size must be at least 1.");
            return;
        }

        LocalDate date = datePicker.getValue();
        if (date == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Date",
                    "Please choose a reservation date.");
            return;
        }

        LocalTime time;
        try {
            time = LocalTime.parse(timeField.getText().trim(),
                    DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time",
                    "Please enter the time in HH:mm format, e.g. 19:30.");
            return;
        }

        int tableNumber;
        try {
            tableNumber = parseOptionalTableNumber();
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Table Number",
                    "Please enter the table number as a whole number, "
                    + "or leave it blank.");
            return;
        }

        LocalDateTime dateTime = LocalDateTime.of(date, time);
        Reservation reservation = new Reservation(0, customerName,
                phoneField.getText().trim(), partySize, dateTime);
        if (tableNumber > 0) {
            reservation.setTableNumber(tableNumber);
        }
        String specialRequests = specialRequestsField.getText().trim();
        if (!specialRequests.isEmpty()) {
            reservation.setSpecialRequests(specialRequests);
        }

        reservationService.addReservation(reservation);
        refreshReservations();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Reservation Added",
                "Reservation for " + customerName + " was added.");
    }

    private void confirmSelectedReservation() {
        Reservation selected =
                reservationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.ERROR, "No Reservation Selected",
                    "Please select a reservation to confirm.");
            return;
        }

        int tableNumber;
        try {
            tableNumber = parseOptionalTableNumber();
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Table Number",
                    "Please enter the table number as a whole number, "
                    + "or leave it blank.");
            return;
        }
        if (tableNumber <= 0) {
            tableNumber = selected.getTableNumber();
        }
        if (tableNumber <= 0) {
            showAlert(Alert.AlertType.ERROR, "Missing Table Number",
                    "Enter a table number above before confirming "
                    + "this reservation.");
            return;
        }

        reservationService.confirmReservation(selected, tableNumber);
        refreshReservations();
        showAlert(Alert.AlertType.INFORMATION, "Reservation Confirmed",
                "Reservation for " + selected.getCustomerName()
                + " was confirmed for table " + tableNumber + ".");
    }

    private void cancelSelectedReservation() {
        Reservation selected =
                reservationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.ERROR, "No Reservation Selected",
                    "Please select a reservation to cancel.");
            return;
        }

        reservationService.cancelReservation(selected);
        refreshReservations();
        showAlert(Alert.AlertType.INFORMATION, "Reservation Cancelled",
                "Reservation for " + selected.getCustomerName()
                + " was cancelled.");
    }

    private int parseOptionalTableNumber() {
        String text = tableNumberField.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        int tableNumber = Integer.parseInt(text);
        if (tableNumber < 0) {
            throw new NumberFormatException("Table number cannot be negative");
        }
        return tableNumber;
    }

    private void refreshReservations() {
        reservationService.loadReservations();
        reservationTable.setItems(reservationService.getReservations());
        reservationTable.refresh();
    }

    private void clearForm() {
        customerNameField.clear();
        phoneField.clear();
        partySizeField.clear();
        datePicker.setValue(LocalDate.now());
        timeField.clear();
        tableNumberField.clear();
        specialRequestsField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        URL stylesheet = getClass().getResource("/styles/application.css");
        if (stylesheet != null) {
            alert.getDialogPane().getStylesheets()
                    .add(stylesheet.toExternalForm());
        }
        alert.showAndWait();
    }
}
