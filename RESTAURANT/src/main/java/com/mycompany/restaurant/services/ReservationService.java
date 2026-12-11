package com.mycompany.restaurant.services;

import com.mycompany.restaurant.models.Reservation;
import com.mycompany.restaurant.utils.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * ReservationService - Manages table reservations.
 *
 * Standalone service: it creates its own "reservations" table on first
 * use, so DatabaseHelper and the existing order flow stay untouched.
 * The reservation view (next step) will read and update bookings
 * through this service only.
 */
public class ReservationService {

    private static ReservationService instance;
    private final ObservableList<Reservation> reservations;

    private ReservationService() {
        reservations = FXCollections.observableArrayList();
        createReservationsTable();
        loadReservations();
    }

    public static ReservationService getInstance() {
        if (instance == null) {
            instance = new ReservationService();
        }
        return instance;
    }

    private void createReservationsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS reservations ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "customer_name TEXT NOT NULL,"
                + "phone_number TEXT,"
                + "party_size INTEGER NOT NULL,"
                + "reservation_time TEXT NOT NULL,"
                + "table_number INTEGER DEFAULT 0,"
                + "status TEXT DEFAULT 'PENDING',"
                + "special_requests TEXT"
                + ");";

        try (Connection conn = DatabaseHelper.connect();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Reloads all reservations from the database, soonest first. */
    public void loadReservations() {
        reservations.clear();
        String query = "SELECT * FROM reservations ORDER BY reservation_time";

        try (Connection conn = DatabaseHelper.connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Reservation reservation = new Reservation(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getString("phone_number"),
                        rs.getInt("party_size"),
                        LocalDateTime.parse(rs.getString("reservation_time")));
                reservation.setTableNumber(rs.getInt("table_number"));
                reservation.setStatus(rs.getString("status"));
                String requests = rs.getString("special_requests");
                reservation.setSpecialRequests(requests == null ? "" : requests);
                reservations.add(reservation);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves a new reservation and reloads the list so the booking
     * carries the id assigned by the database.
     */
    public void addReservation(Reservation reservation) {
        String sql = "INSERT INTO reservations"
                + "(customer_name, phone_number, party_size, reservation_time,"
                + " table_number, status, special_requests)"
                + " VALUES(?,?,?,?,?,?,?)";

        try (Connection conn = DatabaseHelper.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reservation.getCustomerName());
            pstmt.setString(2, reservation.getPhoneNumber());
            pstmt.setInt(3, reservation.getPartySize());
            pstmt.setString(4, reservation.getReservationDateTime().toString());
            pstmt.setInt(5, reservation.getTableNumber());
            pstmt.setString(6, reservation.getStatus());
            pstmt.setString(7, reservation.getSpecialRequests());
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
        loadReservations();
    }

    /** Confirms a booking and assigns it a table. */
    public void confirmReservation(Reservation reservation, int tableNumber) {
        reservation.confirm(tableNumber);
        updateReservation(reservation);
    }

    public void cancelReservation(Reservation reservation) {
        reservation.cancel();
        updateReservation(reservation);
    }

    /** Writes the current state of one reservation back to the database. */
    public void updateReservation(Reservation reservation) {
        String sql = "UPDATE reservations SET customer_name=?, phone_number=?,"
                + " party_size=?, reservation_time=?, table_number=?,"
                + " status=?, special_requests=? WHERE id=?";

        try (Connection conn = DatabaseHelper.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reservation.getCustomerName());
            pstmt.setString(2, reservation.getPhoneNumber());
            pstmt.setInt(3, reservation.getPartySize());
            pstmt.setString(4, reservation.getReservationDateTime().toString());
            pstmt.setInt(5, reservation.getTableNumber());
            pstmt.setString(6, reservation.getStatus());
            pstmt.setString(7, reservation.getSpecialRequests());
            pstmt.setInt(8, reservation.getReservationId());
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ObservableList<Reservation> getReservations() {
        return reservations;
    }

    /** Bookings for one day, in time order. */
    public ObservableList<Reservation> getReservationsForDate(LocalDate date) {
        return reservations.stream()
                .filter(r -> r.getReservationDateTime().toLocalDate().equals(date))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }
}
