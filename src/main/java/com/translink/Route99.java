package com.translink;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

import com.google.transit.realtime.GtfsRealtime.FeedEntity;
import com.google.transit.realtime.GtfsRealtime.FeedMessage;
import com.google.transit.realtime.GtfsRealtime.VehiclePosition;

// scaffolded from https://gtfs.org/documentation/realtime/language-bindings/java/

public class Route99 {

    public String ROUTE_NUMBER = "99";

    public Route99() { }

    void getGTFSRealtime() {
        try {
            String routeId = getRouteId(ROUTE_NUMBER);

            if (routeId.equals("-1")) {
                return;
            }

            URL url = new URI("https://gtfsapi.translink.ca/v3/gtfsposition?apikey="+System.getenv().get("API_KEY")).toURL();
            FeedMessage feed = FeedMessage.parseFrom(url.openStream());
            ArrayList<Integer> vehicles = new ArrayList<Integer>();
            int currentVehicle = 1;
            for (FeedEntity entity : feed.getEntityList()) {
                VehiclePosition vp = entity.getVehicle();
                String vehicleRouteId = vp.getTrip().getRouteId();

                 if (vehicleRouteId.equals(routeId)) {
                      displayResult(currentVehicle, vp);
                      vehicles.add(Integer.parseInt(vp.getVehicle().getId()));
                      currentVehicle++;
                 }
            }

            // To avoid duplicate vehicle IDs, my approach is to add all the vehicle IDs from Route 99 into a Set
            // data structure. A set can only have unique values.
            Set<Integer> vehiclesWithoutDuplicates = new HashSet<Integer>();

            vehiclesWithoutDuplicates.addAll(vehicles);

            System.out.println("Current vehicles from route 99: " + vehicles.size());
            System.out.println("Unique vehicles from route 99: " +vehiclesWithoutDuplicates.size());
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        }    
    }

    void displayResult(int currentVehicle, VehiclePosition vp) {
        System.out.printf("Vehicle %d \n", currentVehicle);
        System.out.printf("Vehicle ID: %s \n", vp.getVehicle().getId());
        System.out.println("Route Number: " + ROUTE_NUMBER);
        System.out.println("Direction: " + getDirection(vp.getTrip().getRouteId(), vp.getTrip().getDirectionId()));
        System.out.println("Timestamp: "+ vp.getTimestamp());
        System.out.println("GPS Coordinates: "+ vp.getPosition());
    }

    String getDirection(String routeId, int directionId) {
        String fileName = "directions.txt";
        String direction = "N/A";

        // This map represents the column header name and its' position in the file
        Map<String, Integer> directionsFileColumns = new HashMap<String, Integer>();
        // Using a set here because lookup operation is O(1) instead of O(n) with an ArrayList
        Set<String> columnsToAdd = new HashSet<>();
        columnsToAdd.add("direction");
        columnsToAdd.add("direction_id");
        columnsToAdd.add("route_id");

        try {
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String directionsLine = br.readLine();
            String[] columnNamesSplit = directionsLine.split(",");

            for (int i = 0; i < columnNamesSplit.length; i++) {
                if (columnsToAdd.contains(columnNamesSplit[i])) {
                    directionsFileColumns.put(columnNamesSplit[i], i);
                }
            }

            if (directionsFileColumns.containsKey("direction") && directionsFileColumns.containsKey("direction_id") && directionsFileColumns.containsKey("route_id")) {
                directionsLine = br.readLine();
                while (directionsLine != null) {
                    String[] currentDirection = directionsLine.split(",");
                    if (Integer.parseInt(currentDirection[directionsFileColumns.get("direction_id")]) == directionId
                            && currentDirection[directionsFileColumns.get("route_id")].equals(routeId)) {
                        direction = currentDirection[directionsFileColumns.get("direction")];
                        return direction;
                    }

                    directionsLine = br.readLine();
                }
            }
            else {
                System.out.printf("Cannot retrieve bus direction.\n");
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return direction;
    }

    String getRouteId(String routeNumber) {
        String fileName = "routes.txt";
        // This map represents the column header name and its' position in the file
        Map<String, Integer> routesFileColumns = new HashMap<String, Integer>();
        // Using a set here because lookup operation is O(1) instead of O(n) with an ArrayList
        Set<String> columnsToAdd = new HashSet<>();
        columnsToAdd.add("route_url");
        columnsToAdd.add("route_id");

        // -1 will be our fallback RouteId in case we couldn't find one.
        String routeId = "-1";

        try {
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String schedule = br.readLine();
            String[] columnNamesSplit = schedule.split(",");

            for (int i = 0; i < columnNamesSplit.length; i++) {
                if (columnsToAdd.contains(columnNamesSplit[i])) {
                    routesFileColumns.put(columnNamesSplit[i], i);
                }
            }

            if (routesFileColumns.containsKey("route_url") && routesFileColumns.containsKey("route_id")) {
                schedule = br.readLine();
                while (schedule != null) {
                    String[] currentRoute = schedule.split(",");
                    String currentRouteURL = currentRoute[routesFileColumns.get("route_url")];
                    // We'll be splitting on the text "/route/" so that the first array element of the 2nd group will be the route number
                    String[] currentRouteURLSplit = currentRouteURL.split("/route/");
                    // Greater than equal to 2, because a skytrain/seabus won't have a route path so we can just ignore it. Only looking for bus.
                    if (currentRouteURLSplit.length >= 2) {
                        String retrievedRouteNumber = currentRouteURLSplit[1].split("/")[0];
                        if (retrievedRouteNumber.equals(routeNumber)) {
                            routeId = currentRoute[routesFileColumns.get("route_id")];
                            break;
                        }
                    }
                    
                    schedule = br.readLine();
                }
            }
             else {
                 System.out.printf("No column %s exists in file %s. Cannot continue.\n", "route_url", fileName);
             }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return routeId;
    }


}
