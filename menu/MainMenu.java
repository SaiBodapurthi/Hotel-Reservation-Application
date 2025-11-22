package menu;
import api.HotelResource;
import model.Customer;
import model.IRoom;
import model.Reservation;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;

public class MainMenu {

    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        startMainMenu();
    }

    public static void startMainMenu() {
        String choice;
        do {
            System.out.println("\nWelcome to the Hotel Reservation Application");
            System.out.println("---------------------------------------------");
            System.out.println("1. Find and reserve a room");
            System.out.println("2. See my reservations");
            System.out.println("3. Create an account");
            System.out.println("4. Admin");
            System.out.println("5. Exit");
            System.out.println("---------------------------------------------");
            System.out.print("Please select a number for the menu option: ");
            choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    findAndReserveRoom();
                    break;
                case "2":
                    seeMyReservations();
                    break;
                case "3":
                    createAccount();
                    break;
                case "4":
                    AdminMenu.startAdminMenu();
                    break;
                case "5":
                    System.out.println("Exiting application... Goodbye!");
                    break;
                default:
                    System.out.println("Invalid input. Please select a valid option (1-5).");
            }
        } while (!choice.equals("5"));
    }

    private static void findAndReserveRoom() {
        Date checkInDate = null;
        Date checkOutDate = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        dateFormat.setLenient(false);

        while (checkInDate == null) {
            System.out.print("Enter Check-In Date (dd/MM/yyyy): ");
            String input = scanner.nextLine();
            try {
                checkInDate = dateFormat.parse(input);
                Date today = new Date();
                if (checkInDate.before(today)) {
                    System.out.println("Can't book for past dates\n");
                    return;
                }
            } catch (ParseException e) {
                System.out.println("Invalid date format. Try again.\n");
            }

        }

        while (checkOutDate == null) {
            System.out.print("Enter Check-Out Date (dd/MM/yyyy): ");
            String input = scanner.nextLine();
            try {
                Date tempDate = dateFormat.parse(input);
                if (tempDate.after(checkInDate)) {
                    checkOutDate = tempDate;
                } else {
                    System.out.println("Check-out date must be After check-in date. Try again.\n");
                }
            } catch (ParseException e) {
                System.out.println("Invalid date format. Try again.\n");
            }
        }

        Collection<IRoom> availableRooms = hotelResource.findARoom(checkInDate, checkOutDate);

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for the given dates.");
            Calendar cal = Calendar.getInstance();

            System.out.print("Do you want to Search available rooms for alternate dates (+7 days)? (Y/N) : ");
            String choice1 = scanner.nextLine().trim().toLowerCase();

            while (!choice1.equals("y") && !choice1.equals("n")) {
                System.out.print("Please enter Y or N: ");
                choice1 = scanner.nextLine().trim().toLowerCase();
            }
            if (choice1.equals("y")) {
                cal.setTime(checkInDate);
                cal.add(Calendar.DATE, 7);
                Date newCheckIn = cal.getTime();

                cal.setTime(checkOutDate);
                cal.add(Calendar.DATE, 7);
                Date newCheckOut = cal.getTime();

                System.out.println("Checking availability for alternate dates (+7 days)...\n");
                Collection<IRoom> alternateRooms = hotelResource.findARoom(newCheckIn, newCheckOut);

                if(!alternateRooms.isEmpty()) {
                    System.out.println("Rooms available for new dates ");

                    for (IRoom room : alternateRooms) {
                        System.out.println(room);
                    }

                    System.out.print("\n(Check-in: " + newCheckIn + "\n Check-out: " + newCheckOut + ")\n Would you like to book for the new dates (Y/N): ");
                    String choice = scanner.nextLine().trim().toLowerCase();

                    while (!choice.equals("y") && !choice.equals("n")) {
                        System.out.print("Please enter Y or N: ");
                        choice = scanner.nextLine().trim().toLowerCase();
                    }

                    if (choice.equals("y")) {
                        System.out.print("Enter your email: ");
                        String customerEmail = scanner.nextLine();
                        Customer customer = hotelResource.getCustomer(customerEmail);

                        if (customer != null) {
                            System.out.println("Enter the room number to book : ");
                            String roomNumber = scanner.nextLine();

                            IRoom room = hotelResource.getRoom(roomNumber);

                            if (room != null && alternateRooms.contains(room)) {
                                Reservation reservation = hotelResource.bookARoom(customerEmail, room, newCheckIn, newCheckOut);
                                System.out.println("Reservation successful!");
                                System.out.println(reservation);
                            } else {
                                System.out.println("Invalid room number or not available for new dates.");
                            }
                        }
                        else {
                            System.out.println("No customer found with that email.");
                        }
                    }
                    else {
                        System.out.println("Booking cancelled.");
                    }
                }
                else {
                    System.out.println("We are sorry, \nNo rooms available even after  7 days. \nPlease try different dates.");
                }
            }
            else {
                System.out.println("Search cancelled.");
            }

            return;
        }
        System.out.println("Available rooms:");
        for (IRoom room : availableRooms) {
            System.out.println(room);
        }

        System.out.print("Would you like to book a room? (y/n): ");
        String bookRoom;
        do {
            bookRoom = scanner.nextLine().trim().toLowerCase();
            if (!bookRoom.equals("y") && !bookRoom.equals("n")) {
                System.out.println("Invalid input. Enter 'Y' or 'N' : ");
            }
        } while (!bookRoom.equals("y") && !bookRoom.equals("n"));

        if ("y".equals(bookRoom)) {
            System.out.print("Enter your email (e.g., name@domain.com): ");
            String email = scanner.nextLine().trim();

            Customer customer = hotelResource.getCustomer(email);
            if (customer == null) {
                System.out.println("No account found. Please create an account first.");
                return;
            }

            IRoom selectedRoom = null;
            while (selectedRoom == null) {
                System.out.print("Enter the room number to reserve from the available rooms: ");
                String roomNumber = scanner.nextLine().trim();

                for (IRoom room : availableRooms) {
                    if (room.getRoomNumber().equals(roomNumber)) {
                        selectedRoom = room;
                        break;
                    }
                }

                if (selectedRoom == null) {
                    System.out.println("Invalid selection. Please enter a room number from the available rooms.");
                }
            }

            Reservation reservation = hotelResource.bookARoom(email, selectedRoom, checkInDate, checkOutDate);
            System.out.println("Reservation confirmed: \n" + reservation);
        }
    }

    private static void seeMyReservations() {
        System.out.print("Enter your email (e.g., name@domain.com): ");
        String email = scanner.nextLine().trim();

        Customer customer = hotelResource.getCustomer(email);
        if (customer == null) {
            System.out.println("No account found. Please create an account first.");
            return;
        }

        Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);

        if (reservations == null || reservations.isEmpty()) {
            System.out.println("No reservations found for this email.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }
        }
    }

    private static void createAccount() {
        String email = null;

        Pattern emailPattern = Pattern.compile("^([A-Za-z0-9+_.-]+)@([A-Za-z0-9.-]+)\\.(com|org|net|co)$");

        while (email == null) {
            System.out.print("Enter your email (e.g., name@domain.com): ");
            String input = scanner.nextLine().trim();

            if (emailPattern.matcher(input).matches()) {
                email = input;
            } else {
                System.out.println("Invalid email format. Please use a valid email format");
            }
        }

        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static Date parseDate(String dateStr) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        dateFormat.setLenient(false);
        return dateFormat.parse(dateStr);
    }

    private static boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
}
