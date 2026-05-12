package com.example.ddvb.service;

import com.example.ddvb.Transport;
import com.example.ddvb.repository.TravelRepository;

import java.util.HashMap;
import java.util.Map;

public class TravelService {

    private final TravelRepository repository = new TravelRepository();

    public Map<Integer, String> getSimpleTravelMap(Transport.Area originArea) {

        Map<Integer, int[]> data = repository.getTravelDurations(originArea.id);
        Map<Integer, String> travelMap = new HashMap<>();

        for (Map.Entry<Integer, int[]> entry : data.entrySet()) {

            int destinationId = entry.getKey();
            int[] values = entry.getValue();

            int durationFoot = values[0];
            int durationCar = values[1];
            int durationTransit = values[2];

            int min = Integer.MAX_VALUE;
            String mode = "";

            if (durationFoot < min) {
                min = durationFoot;
                mode = "foot";
            }

            if (durationCar < min) {
                min = durationCar;
                mode = "car";
            }

            if (durationTransit < min) {
                mode = "transit";
            }

            travelMap.put(destinationId, mode);
        }

        travelMap.put(originArea.id, null);

        return travelMap;
    }

    public Map<Integer, String> getCostTravelMap(Transport.Area originArea) {

        Map<Integer, int[]> data = repository.getTravelDurations(originArea.id);
        Map<Integer, String> travelMap = new HashMap<>();

        Transport transport = Transport.getInstance();

        for (Map.Entry<Integer, int[]> entry : data.entrySet()) {

            int destinationId = entry.getKey();
            int[] values = entry.getValue();

            int transitDuration = values[2];
            int distance = values[3];

            double transitPrice = calculateTransitPrice(transitDuration, transport);
            double drivingPrice = calculateDrivingPrice(distance, transport);

            String mode = (transitPrice < drivingPrice) ? "transit" : "car";

            travelMap.put(destinationId, mode);
        }

        travelMap.put(originArea.id, null);

        return travelMap;
    }

    private double calculateTransitPrice(int duration, Transport transport) {

        int timeLeft = duration;
        double price = 0;

        var tickets = transport.eTicket ? transport.e_tickets : transport.paper_tickets;

        while (timeLeft > 0) {

            boolean added = false;

            for (var ticket : tickets) {
                if (timeLeft - (ticket.duration * 60) <= 0) {

                    price += transport.discount ? ticket.discounted_price : ticket.price;
                    timeLeft -= (ticket.duration * 60);
                    added = true;
                    break;
                }
            }

            if (!added) {
                var last = tickets.get(tickets.size() - 1);
                price += transport.discount ? last.discounted_price : last.price;
                timeLeft -= last.duration * 60;
            }
        }

        return price;
    }

    private double calculateDrivingPrice(int distance, Transport transport) {

        double fuelConsumption = transport.fuelConsumption;
        double fuelPrice = transport.fuelPrice;

        return fuelPrice * (((distance / 1000.0) * fuelConsumption) / 100.0);
    }
}