package bus.java;

import java.sql.*;

public class Cancellation {
	public void cancelBooking(int bookingId, int busNum) throws SQLException{
		Connection con = DbConnection.getConnection();
		String query = "delete from booking where booking_id = ? and bus_no = ?";
		PreparedStatement pst = con.prepareStatement(query);
		pst.setInt(1, bookingId);
		pst.setInt(2, busNum);
		pst.executeUpdate();
		System.out.println("Your booking was cancelled successfully");
	}
}
