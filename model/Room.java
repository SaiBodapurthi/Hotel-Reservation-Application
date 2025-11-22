package model;

public class Room implements IRoom{
    private final String roomNumber;
    private final Double price;
    private final RoomType roomType;
    private boolean free;

    public Room(String roomNumber, Double price, RoomType roomType){
        this.roomNumber = roomNumber;
        this.price = price;
        this.roomType = roomType;
        this.free = true;
    }

    @Override
    public String getRoomNumber(){
        return roomNumber;
    }

    @Override
    public Double getRoomPrice() {
        return price;
    }

    @Override
    public RoomType getRoomType(){
        return roomType;
    }

    @Override
    public boolean isFree(){
        return free;
    }

    public void setFree(boolean free){
        this.free = free;
    }

    @Override
    public String toString(){
        return "room "+roomNumber+" - "+roomType+" | price per night: $"+price+" | "+(free ? "Available" : "Booked");
    }
}
