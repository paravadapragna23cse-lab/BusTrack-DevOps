package com.bustrack.service;

import com.bustrack.model.Bus;
import com.bustrack.repository.BusRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusService {
    private final BusRepository repo;
    private static final Set<String> STATUSES = Set.of("Running", "Delayed", "Arrived", "Breakdown", "Not Started");
    public BusService(BusRepository repo) { this.repo = repo; }
    public List<Bus> list() { return repo.findAll(); }
    private static boolean valid(String s, int max) { return s != null && !s.isBlank() && s.length() <= max; }
    static void validate(Bus b) {
        if (b == null || !valid(b.busNumber(),30) || !valid(b.route(),120) || !valid(b.driver(),100)
            || !valid(b.location(),120) || !valid(b.eta(),40) || b.status()==null || !STATUSES.contains(b.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid bus details");
        }
    }
    public void add(Bus b) {
        validate(b);
        try { repo.insert(b); }
        catch (DuplicateKeyException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Bus number already exists"); }
    }
    public void edit(long id, Bus b) {
        validate(b);
        try {
            if (repo.update(id,b)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bus not found");
        } catch (DuplicateKeyException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Bus number already exists"); }
    }
    public void remove(long id) {
        if (repo.delete(id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bus not found");
    }
}
