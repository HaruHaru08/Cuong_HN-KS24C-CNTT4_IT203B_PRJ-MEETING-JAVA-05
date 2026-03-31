package dao;

import model.Room;

import java.sql.Timestamp;
import java.util.List;

public interface IRoomDAO {
    boolean addRoom(Room room);
    List<Room> getAllRooms();
    List<Room> getAvailableRooms(Timestamp start, Timestamp end);
    List<Room> searchRoomsByName(String keyword);
    Room getRoomById(int roomId);
    boolean existsByName(String roomName, Integer excludeId);
    boolean hasRelatedBookings(int roomId);
    boolean updateRoom(Room room);
    boolean deleteRoom(int roomId);
}
