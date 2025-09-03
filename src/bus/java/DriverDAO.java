package bus.java;

import java.sql.*;

public class DriverDAO {
    public Driver getDriverByBusNo(int busNo) {
        Driver driver = null;
        try (Connection con = DbConnection.getConnection()) {
            String query = "SELECT driver_name, phn_no FROM driver WHERE bus_no = ?";
            PreparedStatement st = con.prepareStatement(query);
            st.setInt(1, busNo);
            ResultSet rs = st.executeQuery();
            
            if (rs.next()) {
                driver = new Driver();
                driver.setDriverName(rs.getString("driver_name"));
                driver.setPhnNo(rs.getString("phn_no"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return driver;
    }
}
