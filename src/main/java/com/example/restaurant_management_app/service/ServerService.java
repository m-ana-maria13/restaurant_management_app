package com.example.restaurant_management_app.service;
import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Server;
import com.example.restaurant_management_app.model.Staff;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ServerService {
    private final StaffService staffService;

    public ServerService(StaffService staffService) {
        this.staffService = staffService;
    }


    public Server addNewServer(String name, String designation) {
        Server server = new Server(name, designation);
        return (Server) staffService.save(server);

    }


    public List<Server> getAll() {
        List<Server> servers = new ArrayList<>();
        for (Staff staff : staffService.getAllStaff()) {
            if (staff instanceof Server) {
                servers.add((Server) staff);
            }
        }
        return servers;
    }

    public Server getById(String id) {
        Staff staff = staffService.findById(id);
        if (staff instanceof Server) {
            return (Server) staff;
        }
        return null;
    }


    public Server changeDesignation(String id, String newDesignation) {
        Server server = existingServer(id);
        server.setDesignation(newDesignation);
        return (Server) staffService.update(server);
    }

    public Boolean isBusy(String id) {
        Server server = existingServer(id);
        return (server.getStatus()).equals(Server.Status.BUSY);
    }

    public Server changeStatus(String id, Server.Status status) {
        existingServer(id);
        return (Server) staffService.changeStatus(id, status);
    }

    private Server existingServer(String id) {
        Server server = getById(id);
        if (server == null) {
            throw new BusinessValidationException("Server not found!");
        }
        return server;
    }

    public Server deleteServer(String serverId) {
        Server server = existingServer(serverId);
        staffService.delete(server);
        return server;
    }

    public Server update(Server server) {
        existingServer(server.getId());
        return (Server) staffService.update(server);
    }


    public List<Server> getFilteredAndSortedServers(String name,
                                                    String designation,
                                                    Staff.Status status,
                                                    String sortBy,
                                                    String sortDir) {
        List<Server> result = new ArrayList<>();
        for (Server s : getAll()) {
            if (name != null && !name.isBlank()) {
                if (s.getName() == null ||
                        !s.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                    continue;
                }
            }
            if (designation != null && !designation.isBlank()) {
                if (s.getDesignation() == null ||
                        !s.getDesignation().toLowerCase().contains(designation.trim().toLowerCase())) {
                    continue;
                }
            }
            if (status != null && s.getStatus() != status) {
                continue;
            }
            result.add(s);
        }

        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Server> comparator = switch (field) {
            case "name" -> Comparator.comparing(
                    s -> s.getName() != null ? s.getName() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "designation" -> Comparator.comparing(
                    s -> s.getDesignation() != null ? s.getDesignation() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "status" -> Comparator.comparing(
                    s -> s.getStatus() != null ? s.getStatus().name() : ""
            );
            default -> Comparator.comparing(
                    s -> s.getId() != null ? s.getId() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
        };

        if (desc) {
            comparator = comparator.reversed();
        }
        result.sort(comparator);
        return result;
    }

}