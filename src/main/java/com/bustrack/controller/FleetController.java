package com.bustrack.controller;

import com.bustrack.model.Bus;
import com.bustrack.service.BusService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses")
public class FleetController {
    private final BusService service;
    public FleetController(BusService service) { this.service = service; }
    @GetMapping public List<Bus> list() { return service.list(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestBody Bus bus) { service.add(bus); }
    @PutMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(@PathVariable("id") long id, @RequestBody Bus bus) { service.edit(id,bus); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") long id) { service.remove(id); }
}
