package menu;
import api.AdminResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.RoomType;
import java.util.*;

public class AdminMenu {

    private static final AdminResource adminResource = AdminResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void startAdminMenu() {
        String choice;
        do {
            System.out.println("\nAdmin Menu");
            System.out.println("---------------------------------------------");
            System.out.println("1. See all Customers");
            System.out.println("2. See all Rooms");
            System.out.println("3. See all Reservations");
            System.out.println("4. Add a Room");
            System.out.println("5. Back to Main Menu");
            System.out.println("---------------------------------------------");
            System.out.print("Please select a number for the menu option: ");
            choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    seeAllCustomers();
                    break;
                case "2":
                    seeAllRooms();
                    break;
                case "3":
                    seeAllReservations();
                    break;
                case "4":
                    addRoom();
                    break;
                case "5":
                    System.out.println("Returning to Main Menu...");
                    break;
                default:
                    System.out.println("Invalid input. Please select a valid option (1-5).");
            }
        } while (!choice.equals("5"));
    }

    private static void seeAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            for (Customer customer : customers) {
                System.out.println(customer);
            }
        }
    }

    private static void seeAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void seeAllReservations() {
        adminResource.displayAllReservations();
    }

    private static void addRoom() {
        List<IRoom> roomsToAdd = new ArrayList<>();

        while (true) {
            System.out.print("Enter room number: ");
            String roomNumber = scanner.nextLine();

            Double price = null;
            while (price == null) {
                System.out.print("Enter price per night: ");
                try {
                    price = Double.parseDouble(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price. Please enter a valid number.");
                }
            }
            System.out.print("Enter room type (1 for SINGLE, 2 for DOUBLE): ");
            RoomType roomType = null;
            while (roomType == null) {
                String typeInput = scanner.nextLine();
                if (typeInput.equals("1")) {
                    roomType = RoomType.SINGLE;
                } else if (typeInput.equals("2")) {
                    roomType = RoomType.DOUBLE;
                } else {
                    System.out.println("Invalid selection. Please enter '1' or '2' : ");
                }
            }

            IRoom room = new Room(roomNumber, price, roomType);
            roomsToAdd.add(room);
            System.out.print("Would you like to add another room? (Y/N): ");
            String another;
            do{
                another = scanner.nextLine().trim().toLowerCase();
                if (another.equals("y")) {
                    break;
                }
                else if(another.equals("n")) {
                    break;
                }
                else{
                    System.out.print("Invalid input. Please enter 'Y' or 'N' : ");
                }
            }while(true);
            if(another.equals("n")){
                break;
            }

        }

        adminResource.addRoom(roomsToAdd);
        System.out.println("Rooms added successfully!");
    }
}
