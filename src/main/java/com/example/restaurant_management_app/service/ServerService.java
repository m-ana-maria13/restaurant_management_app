package com.example.restaurant_management_app.service;
import com.example.restaurant_management_app.model.Server;
import com.example.restaurant_management_app.model.Staff;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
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

    public Boolean removeStaff(String id) {
        Server server = existingServer(id);
        return staffService.delete(server);
    }

    public Server changeDesignation(String id, String newDesignation) {
        Server server = existingServer(id);
        server.setDesignation(newDesignation);
        return (Server) staffService.save(server);
    }

    public Boolean isBusy(String id) {
        Server server = existingServer(id);
        return (server.getStatus()).equals(Server.Status.BUSY);
    }

    public Server changeStatus(String id, Server.Status status) {
        Server server = existingServer(id);

        if (status == null
                || !(status.equals(Server.Status.BUSY) || status.equals(Server.Status.FREE))) {
            throw new IllegalArgumentException("Status must be Occupied or Free");
        }

        server.setStatus(status);
        return (Server) staffService.save(server);
    }

    private Server existingServer(String id) {
        Server server = getById(id);
        if (server == null) {
            throw new IllegalArgumentException("Id not valid!");
        }
        return server;
    }

    public Server deleteServer(String serverId) {
        if (serverId == null) {
            throw new IllegalArgumentException("Id null!");
        }

        Server server = getById(serverId);
        if (server == null) {
            throw new IllegalArgumentException("Invalid id!");
        }

        staffService.delete(server);
        return server;
    }

    public Server update(Server server) {
        staffService.save(server);
        return server;
    }

}