package com.bustrack.repository;

import com.bustrack.model.Bus;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BusRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Bus> mapper = (r, n) -> new Bus(r.getLong("id"),
        r.getString("bus_number"), r.getString("route"), r.getString("driver"),
        r.getString("location"), r.getString("eta"), r.getString("status"));

    public BusRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Bus> findAll() {
        return jdbc.query("SELECT * FROM buses ORDER BY bus_number", mapper);
    }
    public int insert(Bus b) {
        return jdbc.update("INSERT INTO buses (bus_number,route,driver,location,eta,status) VALUES (?,?,?,?,?,?)",
            b.busNumber(), b.route(), b.driver(), b.location(), b.eta(), b.status());
    }
    public int update(long id, Bus b) {
        return jdbc.update("UPDATE buses SET bus_number=?,route=?,driver=?,location=?,eta=?,status=? WHERE id=?",
            b.busNumber(), b.route(), b.driver(), b.location(), b.eta(), b.status(), id);
    }
    public int delete(long id) { return jdbc.update("DELETE FROM buses WHERE id=?", id); }
}
