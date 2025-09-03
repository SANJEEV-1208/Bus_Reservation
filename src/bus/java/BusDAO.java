package bus.java;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {
	public void displayBusInfo() throws SQLException {
		String query = "Select * from bus";
		Connection con = DbConnection.getConnection();
		Statement st = con.createStatement();
		ResultSet rs = st.executeQuery(query);
		
		while(rs.next()) {
			System.out.println("Bus No: " + rs.getInt(1));
			if(rs.getInt(2) == 0) {
				System.out.println("Ac: no");
			}else {
				System.out.println("Ac: yes");
			}
			System.out.println("Capacity: " + rs.getInt(3));
		}
		System.out.println("--------------------------------");
	}
	public int getCapacity(int id) throws SQLException{
		String query = "Select capacity from bus where id =" + id;
		Connection con = DbConnection.getConnection();
		Statement st = con.createStatement();
		ResultSet rs = st.executeQuery(query);
		rs.next();
		return rs.getInt(1);
	}
	
	public List<Integer> getBusesByRoute(String start, String dest) {
	    List<Integer> busNos = new ArrayList<>();
	    try (Connection conn = DbConnection.getConnection()) {
	        String sql = "SELECT DISTINCT b.id " +
	                     "FROM bus b " +
	                     "JOIN bus_route r1 ON b.id = r1.bus_no " +
	                     "JOIN bus_route r2 ON b.id = r2.bus_no " +
	                     "WHERE r1.stop_name = ? AND r2.stop_name = ? AND r1.stop_order < r2.stop_order";
	        PreparedStatement stmt = conn.prepareStatement(sql);
	        stmt.setString(1, start);
	        stmt.setString(2, dest);

	        ResultSet rs = stmt.executeQuery();
	        while (rs.next()) {
	            busNos.add(rs.getInt("id"));
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return busNos;
	}


}
