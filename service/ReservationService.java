package service;
import model.Customer;
import model.IRoom;
import model.Reservation;
import java.util.*;

public class ReservationService {

    private static ReservationService instance = null;
    private static final Map<String, IRoom> rooms = new HashMap<>();
    private static final Set<Reservation> reservations = new HashSet<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        if (instance == null) {
            instance = new ReservationService();
        }
        return instance;
    }

    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }
    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        reservations.add(reservation);
        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        List<IRoom> availableRooms = new ArrayList<>(rooms.values());
        for (Reservation reservation : reservations) {
            if (datesOverlap(checkInDate, checkOutDate,
                    reservation.getCheckInDate(), reservation.getCheckOutDate())) {
                availableRooms.remove(reservation.getRoom());
            }
        }
        return availableRooms;
    }

    private boolean datesOverlap(Date checkIn1, Date checkOut1, Date checkIn2, Date checkOut2) {
        return checkIn1.before(checkOut2) && checkOut1.after(checkIn2);
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        List<Reservation> customerReservations = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getCustomer().equals(customer)) {
                customerReservations.add(reservation);
            }
        }
        return customerReservations;
    }

    public void printAllReservation() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }
        }
    }
}
