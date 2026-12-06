package com.bustrack.model;

public record Bus(Long id, String busNumber, String route, String driver,
                  String location, String eta, String status) {}
