package com.example.ddvb.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.ddvb.Transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
public class GoogleMapsService {

    private static final Logger logger =
            LoggerFactory.getLogger(GoogleMapsService.class);
    private static final String API_KEY =
            System.getenv("GOOGLE_MAPS_API_KEY");

    public String sendRequest(Transport.Area originArea,
                              Transport.Area destinationArea,
                              String mode,
                              String departureTime) throws IOException {

        if (API_KEY == null || API_KEY.isEmpty()) {
            logger.warn("API key missing, skipping API call");
            return "no_api_key";
        }

        String URL = String.format(
                "https://maps.googleapis.com/maps/api/directions/json?origin=%s&destination=%s&mode=%s&departure_time=%s&key=%s",
                originArea.location,
                destinationArea.location,
                mode,
                departureTime,
                API_KEY
        );

        URL googleUrl = new URL(URL);
        HttpURLConnection connection = (HttpURLConnection) googleUrl.openConnection();
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));

            StringBuilder response = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }

            in.close();
            return response.toString();
        } else {
            return "faulty_response";
        }
    }

    public int extractDuration(String response) {
        if (response.equals("faulty_response") || response.equals("no_api_key")) {
            return 0;
        }

        Gson gson = new Gson();
        JsonObject jsonObject = gson.fromJson(response, JsonObject.class);

        JsonObject route = jsonObject.getAsJsonArray("routes").get(0).getAsJsonObject();
        JsonObject leg = route.getAsJsonArray("legs").get(0).getAsJsonObject();

        return leg.getAsJsonObject("duration").get("value").getAsInt();
    }

    public int extractDistance(String response) {
        if (response.equals("faulty_response") || response.equals("no_api_key")) {
            return 0;
        }

        Gson gson = new Gson();
        JsonObject jsonObject = gson.fromJson(response, JsonObject.class);

        JsonObject route = jsonObject.getAsJsonArray("routes").get(0).getAsJsonObject();
        JsonObject leg = route.getAsJsonArray("legs").get(0).getAsJsonObject();

        return leg.getAsJsonObject("distance").get("value").getAsInt();
    }
}