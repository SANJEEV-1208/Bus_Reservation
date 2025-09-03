package bus.java;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class Bookings {
    String passengerName;
    int busNo;
    Date date;
    String destination;
    String starting_point;

    Bookings() {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter the name of the passenger");
        passengerName = sc.nextLine().trim();

        System.out.print("Enter bus no: ");
        busNo = sc.nextInt();
        sc.nextLine(); 

        System.out.println("Enter date dd-mm-yyyy");
        String dateInput = sc.nextLine().trim();
        try {
            date = new SimpleDateFormat("dd-MM-yyyy").parse(dateInput); 
        } catch (ParseException e) {
            throw new RuntimeException("Invalid date format. Use dd-MM-yyyy", e);
        }

        System.out.println("Enter your destination");
        destination = sc.nextLine().trim();

        System.out.println("Enter your pickup point");
        starting_point = sc.nextLine().trim();
    }
    
    public Bookings(String start, String dest, Date travelDate) {
        this.starting_point = start;
        this.destination = dest;
        this.date = travelDate;
    }

    public boolean isAvailable() throws SQLException {
        BusDAO busdao = new BusDAO();
        int capacity = busdao.getCapacity(busNo);

        BookingDAO bookingdao = new BookingDAO();
        int booked = bookingdao.getBookedCount(busNo, date, destination, starting_point);

        return booked < capacity;
    }
    
    public void checkAvailability(String start, String dest, Date date) throws SQLException {
        BusDAO busdao = new BusDAO();
        BookingDAO bookingdao = new BookingDAO();

        List<Integer> busNos = busdao.getBusesByRoute(start, dest);

        if (busNos.isEmpty()) {
            System.out.println("No buses available for this route.");
            return;
        }

        for (int busNo : busNos) {
            int capacity = busdao.getCapacity(busNo);
            int booked = bookingdao.getBookedCount(busNo, date, dest, start);
            int available = capacity - booked;

            System.out.println("Bus " + busNo + " → Remaining Seats: " + available);
        }
    }

}
