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

    List<VehiclePosition> getGTFSRealtime() {
        try {
            URL url = new URI("https://gtfsapi.translink.ca/v3/gtfsposition?apikey="+System.getenv().get("API_KEY")).toURL();
            FeedMessage feed = FeedMessage.parseFrom(url.openStream());
            List<VehiclePosition> vehicles = new ArrayList<>();
            String routeId = getRouteId(ROUTE_NUMBER);

            if (routeId.equals("-1")) {
                System.out.printf("No route ID for %s was successfully found, returning all vehicles\n", ROUTE_NUMBER);
            }

            // To avoid duplicate vehicle IDs, my approach is to add all the vehicle IDs from Route 99 into a Set
            // data structure. A set can only have unique values.
            Set<Integer> vehiclesIDsWithoutDuplicates = new HashSet<>();

            for (FeedEntity entity : feed.getEntityList()) {
                VehiclePosition vp = entity.getVehicle();
                Integer currentVehicleId = Integer.parseInt(vp.getVehicle().getId());
                String vehicleRouteId = vp.getTrip().getRouteId();

                // How this logic works: If we have a route id from bus route 99, then the first condition
                // runs which checks that the route id matches AND there are no duplicates
                // If we don't have a route id returned (-1 is the fallback) then the second condition
                // runs which checks that the route id is -1 (assumption that all route ids should be positive)
                // and that there are no duplicates
                if (vehicleRouteId.equals(routeId) && !vehiclesIDsWithoutDuplicates.contains(currentVehicleId)
                        || routeId.equals("-1") && !vehiclesIDsWithoutDuplicates.contains(currentVehicleId)) {
                    vehiclesIDsWithoutDuplicates.add(currentVehicleId);
                    vehicles.add(vp);
                }
            }

            return vehicles;
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

    void displayResults(List<VehiclePosition> vps) {
        String routeId = getRouteId(ROUTE_NUMBER);
        int numberOfVehicles = vps.size();

        for (int i = 0; i < vps.size(); i++) {
            VehiclePosition currentVehicle = vps.get(i);

            System.out.printf("Vehicle %d \n", i+1);
            System.out.printf("Vehicle ID: %s \n", currentVehicle.getVehicle().getId());

            if (!routeId.equals("-1")) {
                System.out.println("Route Number: " + ROUTE_NUMBER);
            }

            System.out.println("Direction: " + getDirection(currentVehicle.getTrip().getRouteId(), currentVehicle.getTrip().getDirectionId()));
            System.out.println("Timestamp: "+ currentVehicle.getTimestamp());
            System.out.println("GPS Coordinates: "+ currentVehicle.getPosition());
        }

        if (!routeId.equals("-1")) {
            System.out.printf("Unique vehicles from route %s: %d\n", ROUTE_NUMBER, numberOfVehicles);
        } else {
            System.out.printf("Unique vehicles: %d\n", numberOfVehicles);
        }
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
            // Reading through the first row to match the column names we want to put in our map
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String directionsLine = br.readLine();
            String[] columnNamesSplit = directionsLine.split(",");

            for (int i = 0; i < columnNamesSplit.length; i++) {
                if (columnsToAdd.contains(columnNamesSplit[i])) {
                    directionsFileColumns.put(columnNamesSplit[i], i);
                }
            }

            // Validating we have the three required columns: direction, direction_id and route_id so that we can
            // iterate the remainder of the file and return the direction that the bus is going
            if (directionsFileColumns.containsKey("direction")
                    && directionsFileColumns.containsKey("direction_id")
                    && directionsFileColumns.containsKey("route_id")) {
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
                System.out.println("Cannot retrieve bus direction.");
            }

            br.close();
        } catch (IOException e) {
            System.out.printf("ERROR: %s was not found or could not be read. N/A will be returned\n", fileName);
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
            // Reading through the first row to match the column names we want to put in our map
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String schedule = br.readLine();
            String[] columnNamesSplit = schedule.split(",");

            for (int i = 0; i < columnNamesSplit.length; i++) {
                if (columnsToAdd.contains(columnNamesSplit[i])) {
                    routesFileColumns.put(columnNamesSplit[i], i);
                }
            }

            // Validating we have the two required columns: route_url and route_id so that we can iterate the
            // remainder of the file and return the route_id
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
            System.out.printf("ERROR: %s could not be read or found\n", fileName);
        }

        return routeId;
    }


}
