package bus.java;

import java.util.Date;
import java.sql.*;

public class BookingDAO {

    // ---- overlap count by segment (pickup->destination) on the same bus & date
    public int getBookedCount(int busNo, Date date, String dest, String starting) throws SQLException {
        int startOrder = getStopOrderOrMinus1(busNo, starting);
        int destOrder  = getStopOrderOrMinus1(busNo, dest);

        // If user typed a stop that doesn't exist on this route, treat as not available
        if (startOrder == -1 || destOrder == -1 || startOrder >= destOrder) {
            // either stop not found or reversed segment; no reason to overbook
            return Integer.MAX_VALUE; // force isAvailable() to fail
        }

        String query = "SELECT starting_point, destination " +
                       "FROM booking WHERE bus_no=? AND travel_date=?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, busNo);
            pst.setDate(2, new java.sql.Date(date.getTime()));

            int overlapCount = 0;
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String exStart = rs.getString("starting_point");
                    String exDest  = rs.getString("destination");

                    int existingStart = getStopOrderOrMinus1(busNo, exStart);
                    int existingDest  = getStopOrderOrMinus1(busNo, exDest);

                    // Skip corrupted rows
                    if (existingStart == -1 || existingDest == -1) continue;

                    // intervals overlap? [existingStart, existingDest) vs [startOrder, destOrder)
                    if (existingStart < destOrder && startOrder < existingDest) {
                        overlapCount++;
                    }
                }
            }
            return overlapCount;
        }
    }

    // ---- create booking and return generated booking_id
    public int addBooking(Bookings booking) throws SQLException {
        String sql = "INSERT INTO booking " +
                     "(passenger_name, bus_no, travel_date, destination, starting_point) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            java.sql.Date sqldate = new java.sql.Date(booking.date.getTime());
            pst.setString(1, booking.passengerName);
            pst.setInt(2, booking.busNo);
            pst.setDate(3, sqldate);
            pst.setString(4, booking.destination);
            pst.setString(5, booking.starting_point);
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // ---- safe look-up: returns -1 if stop not found or input is null/blank
    private int getStopOrderOrMinus1(int busNo, String stopName) throws SQLException {
        if (stopName == null) return -1;
        String trimmed = stopName.trim();
        if (trimmed.isEmpty()) return -1;

        String query = "SELECT stop_order FROM bus_route " +
                       "WHERE bus_no=? AND LOWER(TRIM(stop_name)) = LOWER(TRIM(?))";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, busNo);
            pst.setString(2, trimmed);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }
}
