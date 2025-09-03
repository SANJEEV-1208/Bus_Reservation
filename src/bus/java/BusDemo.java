package bus.java;

import java.util.Scanner;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class BusDemo {

    public static void main(String[] args) throws SQLException {
        BusDAO busdao = new BusDAO();
        busdao.displayBusInfo();

        Scanner sc = new Scanner(System.in);
        int userOpt = 0;

        while (true) {
            System.out.println("Enter 1 to book, 2 to cancel booking, 3 to check dates and 4 to exit");
            userOpt = sc.nextInt();
            sc.nextLine(); 

            if (userOpt == 1) {
                Bookings booking = new Bookings();
                if (booking.isAvailable()) {
                    BookingDAO bookingdao = new BookingDAO();
                    int bookingId = bookingdao.addBooking(booking);
                    System.out.println("Your booking is confirmed. Your booking id: " + bookingId);
                    DriverDAO driverDao = new DriverDAO();
                    Driver driver = driverDao.getDriverByBusNo(booking.busNo);
                    if (driver != null) {
                        System.out.println("Driver Details:");
                        System.out.println("Name: " + driver.getDriverName());
                        System.out.println("Phone: " + driver.getPhnNo());
                    } else {
                        System.out.println("No driver assigned for this bus.");
                    }

                } else {
                    System.out.println("Oops! booking failed! seats are full or invalid route.");
                }

            } else if (userOpt == 2) {
                System.out.println("Enter your booking id");
                int bookingId = sc.nextInt();
                System.out.println("Enter the bus number");
                int busNo = sc.nextInt();

                Cancellation cancel = new Cancellation();
                cancel.cancelBooking(bookingId, busNo);
                System.out.println("Your booking was cancelled successfully.");

            } else if (userOpt == 3) {
                System.out.println("Enter the pickup point: ");
                String starting = sc.nextLine().trim();
                System.out.println("Enter the destination: ");
                String dest = sc.nextLine().trim();
                System.out.println("Enter the date of journey (dd-MM-yyyy): ");
                String dateInput = sc.nextLine().trim();

                try {
                	java.util.Date utilDate = new SimpleDateFormat("dd-MM-yyyy").parse(dateInput);
                	java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
                	Bookings booking = new Bookings(starting, dest, sqlDate);
                	booking.checkAvailability(starting, dest, sqlDate);

                } catch (ParseException e) {
                    System.out.println("Invalid date format. Use dd-MM-yyyy");
                }
            }
            else {
                System.out.println("Exiting...");
                break;
            }
        }
    }
}
