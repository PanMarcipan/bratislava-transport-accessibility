package com.example.ddvb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.ddvb.service.GoogleMapsService;
import com.example.ddvb.service.TravelService;
import com.example.ddvb.repository.TravelRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Transport extends Application {

    private final TravelService travelService =
            new TravelService();
    private final GoogleMapsService mapsService = new GoogleMapsService();
    private final TravelRepository travelRepository = new TravelRepository();
    private Random random = new Random();
    public Stage stage = null;
    public List<Area> areas = new ArrayList<Area>();
    public List<Ticket> paper_tickets = new ArrayList<Ticket>();
    public List<Ticket> e_tickets = new ArrayList<Ticket>();
    public boolean data_inserted = false;
    public boolean discount = false;
    public boolean eTicket = false;

    public double fuelPrice = 0;
    public double fuelConsumption = 0;

    public String mode = "durations";

    String database_last_updated = "1715236200";  //Epoch Unix Timestamp for last date of database update
    private List<Shape> area_drawn_objects = new ArrayList<>();

    private static Transport INSTANCE;

    private static final Logger logger =
            LoggerFactory.getLogger(Transport.class);
    public static Transport getInstance() {
        if(INSTANCE == null) {
            INSTANCE = new Transport();
        }
        return INSTANCE;
    }

    @Override
    public void start(Stage stage) throws IOException {

        DatabaseInitializer.initializeDatabase();

        FXMLLoader fxmlLoader = new FXMLLoader(Transport.class.getResource("/fxml/map-view.fxml"));
        Parent pane = fxmlLoader.load();

        pane.setOnMouseClicked(event -> {
            for (int i = 0; i < areas.size(); i++) {
                Area area = areas.get(i);
                if (isPointInPolygon(area.boundary_points, new Point2D(event.getX(), event.getY()))) {

                    logger.info("Clicked on area {}", area.area_name);
                    if (mode.equals("durations")) {
                        drawAreas(travelService.getSimpleTravelMap(area));
                    } else {
                        if (data_inserted) {
                            drawAreas(travelService.getCostTravelMap(area));
                        } else {
                            TransportController tc = fxmlLoader.getController();
                            tc.warnAboutData();
                        }
                    }

                    break;
                }
            }
        });

        Scene scene = new Scene(pane);
        this.stage = stage;
        INSTANCE = this;
        stage.setTitle("Dopravná dostupnosť v Bratislave");
        stage.setScene(scene);
        stage.sizeToScene(); // Adjust stage size to scene size
        initializeAreas();
        initializeTickets();

        drawAreas(null);
        stage.show();

    }

    public void changeScene(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        Parent pane = loader.load();

        double newWidth = pane.prefWidth(-1);
        double newHeight = pane.prefHeight(-1);

        stage.getScene().setRoot(pane);

        stage.getScene().getWindow().setWidth(newWidth);
        stage.getScene().getWindow().setHeight(newHeight);

        stage.setResizable(false);

        centerStage(stage);
    }


    private void centerStage(Stage stage) {
        double screenWidth = javafx.stage.Screen.getPrimary().getVisualBounds().getWidth();
        double screenHeight = javafx.stage.Screen.getPrimary().getVisualBounds().getHeight();

        double centerX = screenWidth/2 - stage.getWidth()/2;
        double centerY = screenHeight/2 - stage.getHeight()/2;

        stage.setX(centerX);
        stage.setY(centerY);
    }

    private void initializeAreas(){
        try {
            InputStream inputStream = Transport.class.getResourceAsStream("/data/areas.txt");

            if (inputStream == null) {
                logger.error("Areas file not found: /data/areas.txt");
                return;
            }

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            Area current_area = new Area(null, 0);
            int id = 1;

            while ((line = bufferedReader.readLine()) != null) {
                String[] split = line.split(" ");
                if (split.length == 1){
                    current_area = new Area(split[0], id);
                    current_area.setLocation(bufferedReader.readLine());
                    areas.add(current_area);

                    id++;
                }
                if (split.length == 2){
                    double x = Double.parseDouble(split[0]);
                    double y = Double.parseDouble(split[1]);
                    current_area.addBoundaryPoint(new Point2D(x,y));
                }
            }
            bufferedReader.close();
        } catch (IOException e) {
            logger.error("Error reading file", e);
        }

    }

    private void initializeTickets(){
        try {
            InputStream inputStream = Transport.class.getResourceAsStream("/data/ticketprices.txt");

            if (inputStream == null) {
                logger.error("Ticket pricing file not found: /data/ticketprices.txt");
                return;
            }

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

            String line;
            bufferedReader.readLine();
            while ((line = bufferedReader.readLine()) != null) {
                String[] split = line.split(" ");
                String type = split[0];
                int duration = Integer.parseInt(split[1]);
                double price = Double.parseDouble(split[2]);
                double discounted_price = Double.parseDouble(split[3]);
                if (type.equals("p")) {
                    paper_tickets.add(new Ticket(duration, price, discounted_price));
                } else {
                    e_tickets.add(new Ticket(duration, price, discounted_price));
                }
            }
            bufferedReader.close();
        } catch (IOException e) {
            logger.error("Error reading file", e);
        }

    }

    //SINGULARNE POUZITIE
    private void initializeTravelDurationsTable(){
        for (int i = 0; i < areas.size(); i++){
            for (int j = 0; j < areas.size(); j++){
                if (i != j){
                    Area origin = areas.get(i);
                    Area destination = areas.get(j);
                    try{

                        String response_foot = mapsService.sendRequest(origin, destination, "walking", database_last_updated);
                        String response_driving = mapsService.sendRequest(origin, destination, "driving", database_last_updated);
                        String response_transit = mapsService.sendRequest(origin, destination, "transit", database_last_updated);

                        int foot_duration = mapsService.extractDuration(response_foot);
                        int driving_duration = mapsService.extractDuration(response_driving);
                        int transit_duration = mapsService.extractDuration(response_transit);

                        travelRepository.insertTravelDuration(origin, destination,
                                foot_duration, driving_duration, transit_duration);
                    } catch (IOException e){
                        logger.error("Failed to fetch travel durations", e);
                        break;
                    }
                }
            }
        }
    }

    private  void addTravelDistances(){
        for (int i = 0; i < areas.size(); i++){
            for (int j = 0; j < areas.size(); j++){
                if (i != j){
                    Area origin = areas.get(i);
                    Area destination = areas.get(j);
                    try{
                        String response_driving = mapsService.sendRequest(origin, destination, "driving", "now");
                        int driving_distance = mapsService.extractDistance(response_driving);
                        travelRepository.updateTravelDistance(origin, destination, driving_distance);

                    } catch (IOException e){
                        logger.error("Failed to fetch travel durations", e);
                        break;
                    }

                }
            }
        }
    }

    private void initializeTestingTravelDurationsTable(){
        for (int i = 0; i < areas.size(); i++){
            for (int j = 0; j < areas.size(); j++){
                if (i != j){
                    Area origin = areas.get(i);
                    Area destination = areas.get(j);
                    travelRepository.insertTravelDuration(origin, destination,
                            random.nextInt(900, 1000),
                            random.nextInt(10, 1000),
                            random.nextInt(300, 1000));

                }
            }
        }
    }



    private void drawAreas(Map<Integer, String> travel_map){
        ((AnchorPane)stage.getScene().getRoot()).getChildren().removeAll(area_drawn_objects);
        area_drawn_objects.clear();


        for (Area area : areas) {
            Polygon polygon = new Polygon();
            for (Point2D point2D : area.boundary_points) {
                polygon.getPoints().add(point2D.x);
                polygon.getPoints().add(point2D.y);
            }
            if (travel_map == null){

                polygon.setFill(Color.rgb(255, 255, 255, 0.7));
                ((AnchorPane)stage.getScene().getRoot()).getChildren().add(polygon);
                area_drawn_objects.add(polygon);
                continue;
            }

            String means_of_travel = travel_map.get(area.id);
            if (means_of_travel == null) {
                polygon.setFill(Color.rgb(255, 0, 0, 0.4)); // Fill color
                for (int i = 0; i < polygon.getPoints().size(); i += 2){
                    Line line = new Line();
                    line.setStroke(Color.RED); // Set line color
                    line.setStrokeWidth(1.5); // Set line width

                    line.setStartX(polygon.getPoints().get(i));
                    line.setStartY(polygon.getPoints().get((i + 1) % polygon.getPoints().size()));
                    line.setEndX(polygon.getPoints().get((i + 2) % polygon.getPoints().size()));
                    line.setEndY(polygon.getPoints().get((i + 3) % polygon.getPoints().size()));

                    ((AnchorPane)stage.getScene().getRoot()).getChildren().add(line);
                    area_drawn_objects.add(line);
                }
            } else if (means_of_travel.equals("foot")) {
                polygon.setFill(Color.rgb(0, 255, 0, 0.7)); // Fill color
            } else if (means_of_travel.equals("car")){
                polygon.setFill(Color.rgb(4, 128, 255, 0.7)); // Fill color
            } else if (means_of_travel.equals("transit")){
                polygon.setFill(Color.rgb(248, 228, 66, 0.7)); // Fill color
            }

            ((AnchorPane)stage.getScene().getRoot()).getChildren().add(polygon);
            area_drawn_objects.add(polygon);
        }
    }

    public boolean isPointInPolygon(List<Point2D> boundary_points, Point2D point) {
        int crossings = 0;
        for (int i = 0; i < boundary_points.size(); i++) {
            Point2D a = boundary_points.get(i);
            Point2D b = boundary_points.get((i + 1) % boundary_points.size());
            if (a.y <= point.y && b.y > point.y ||
                    a.y > point.y && b.y <= point.y) {
                double slope = (b.x - a.x) / (b.y - a.y);
                double x = a.x + (point.y - a.y) * slope;
                if (x < point.x) {
                    crossings++;
                }
            }
        }
        return crossings % 2 != 0;
    }

    public class Point2D {
        public double x = 0;
        public double y = 0;

        public Point2D(double x, double y){
            this.x = x;
            this.y = y;
        }

    }

    public class Area {
        public int id;
        public List<Point2D> boundary_points;
        public String area_name;
        public String location;
        public Area(String name, int id){
            this.area_name = name;
            this.boundary_points = new ArrayList<Point2D>();
            this.id = id;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public void addBoundaryPoint(Point2D point){
            boundary_points.add(point);
        }
    }

    public class Ticket {
        public int duration;
        public double price;
        public double discounted_price;

        public Ticket(int duration, double price, double discounted_price){
            this.duration = duration;
            this.price = price;
            this.discounted_price = discounted_price;
        }

    }

    public static void main(String[] args) {
        launch();
    }
}