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
            URL url = new URI("https://gtfsapi.translink.ca/v3/gtfsposition?apikey="+System.getenv().get("API_KEY")).toURL();
            FeedMessage feed = FeedMessage.parseFrom(url.openStream());
            ArrayList<Integer> vehicles = new ArrayList<Integer>();
            int currentVehicle = 1;
            for (FeedEntity entity : feed.getEntityList()) {
                VehiclePosition vp = entity.getVehicle();
                String vehicleRouteId = vp.getTrip().getRouteId();

                 if (vehicleRouteId.equals(routeId)) {
                      displayResults(currentVehicle, vp);
                      vehicles.add(Integer.parseInt(vp.getVehicle().getId()));
                      currentVehicle++;
                 }
            }

            Set<Integer> vehiclesWithoutDuplicates = new HashSet<Integer>();

            vehiclesWithoutDuplicates.addAll(vehicles);

            System.out.println("Current vehicles from route 99: " + vehicles.size());
            System.out.println("Unique vehicles from route 99: " +vehiclesWithoutDuplicates.size());
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        }    
    }

    void displayResults(int currentVehicle, VehiclePosition vp) {
        System.out.printf("Vehicle %d \n", currentVehicle);
        System.out.printf("Vehicle ID: %s \n", vp.getVehicle().getId());
        System.out.println("Route Number: " + ROUTE_NUMBER);
        System.out.println("Direction: " + vp.getTrip().getDirectionId());
        System.out.println("Timestamp: "+ vp.getTimestamp());
        System.out.println("GPS Coordinates: "+ vp.getPosition());
    }
    
    String getRouteId(String routeNumber) {
        String routeURLColumn = "route_url";
        String routeIdColumn = "route_id";
        int routeURLColumnId = -1;
        int routeIdColumnId = -1;
        Map<String, Integer> routesFileColumns = new HashMap<String, Integer>();
        List<String> columnsToAdd = new ArrayList<>();
        columnsToAdd.add("route_url");
        columnsToAdd.add("route_id");

        String routeId = "";

        try {
            BufferedReader br = new BufferedReader(new FileReader("routes.txt"));
            String schedule = br.readLine();
            String[] columnNamesSplit = schedule.split(",");

            // For the sake of this project, we need the ID from the 99 bus route
            for (int i = 0; i < columnNamesSplit.length; i++) {
                if (columnNamesSplit[i].equals(routeIdColumn)) {
                    routeIdColumnId = i;
                }
                else if (columnNamesSplit[i].equals(routeURLColumn)) {
                    routeURLColumnId = i;
                }
            }

            if (routeURLColumnId != -1) {
                schedule = br.readLine();
                while (schedule != null) {
                    String[] currentRoute = schedule.split(",");
                    String currentRouteURL = currentRoute[routeURLColumnId];
                    // We'll be splitting on the text "/route/" so that the first array element of the 2nd group will be the route number
                    String[] currentRouteURLSplit = currentRouteURL.split("/route/");
                    // Greater than equal to 2, because a skytrain/seabus won't have a route path so we can just ignore it. Only looking for bus.
                    if (currentRouteURLSplit.length >= 2) {
                        String retrievedRouteNumber = currentRouteURLSplit[1].split("/")[0];
                        if (retrievedRouteNumber.equals(routeNumber)) {
                            routeId = currentRoute[routeIdColumnId];
                            break;
                        }
                    }
                    
                    schedule = br.readLine();
                }
            }
            // else { // TODO: throw an incorrectly formatted error?
            //     throw 
            // }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return routeId;
    }


}
