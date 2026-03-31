package dao;

import model.Service;

import java.util.List;

public interface IServiceDAO {
    boolean addService(Service service);
    List<Service> getAllServices();
    Service getServiceById(int serviceId);
    boolean existsByName(String name, Integer excludeId);
    boolean hasRelatedBookings(int serviceId);
    boolean updateService(Service service);
    boolean deleteService(int serviceId);
}
