package dao;

import model.Equipment;

import java.util.List;

public interface IEquipmentDAO {
    boolean addEquipment(Equipment e);
    List<Equipment> getAllEquipments();
    Equipment getEquipmentById(int id);
    boolean existsByName(String name, Integer excludeId);
    boolean hasRelatedBookings(int id);
    boolean updateEquipment(Equipment e);
    boolean deleteEquipment(int id);
    boolean updateAvailableQuantity(int id, int qty);
}
