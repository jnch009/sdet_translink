package com.translink;

import com.google.transit.realtime.GtfsRealtime;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @org.junit.jupiter.api.Test
    void assertAPIReturnsSuccessfully() {
        Response translinkRealtimePosition = RestAssured.get("https://gtfsapi.translink.ca/v3/gtfsposition?apikey="+System.getenv().get("API_KEY"));
        assertEquals(200, translinkRealtimePosition.getStatusCode());
    }

    @org.junit.jupiter.api.Test
    void assertResponseCanBeDecodedAsFeedMessage() {
        Response translinkRealtimePosition = RestAssured.get("https://gtfsapi.translink.ca/v3/gtfsposition?apikey="+System.getenv().get("API_KEY"));
        // Ensuring that we are able to decode the response as a FeedMessage type otherwise the test will fail
        assertDoesNotThrow(() -> {
            GtfsRealtime.FeedMessage.parseFrom(translinkRealtimePosition.asInputStream());
        });
    }

    //
    @org.junit.jupiter.api.Test
    void assertReturnedVehiclesHaveNoDuplicates() {
        Route99 route99 = new Route99();
        List<GtfsRealtime.VehiclePosition> gtfsRealtimeVehiclePositions = route99.getGTFSRealtime();

        Set<Integer> uniqueVehicleIds = new HashSet<>();

        for (GtfsRealtime.VehiclePosition vp : gtfsRealtimeVehiclePositions) {
            uniqueVehicleIds.add(Integer.parseInt(vp.getVehicle().getId()));
        }

        assertEquals(gtfsRealtimeVehiclePositions.size(), uniqueVehicleIds.size());
    }

    @org.junit.jupiter.api.Test
    void assertGetDirectionReturnsDirection() {
        Route99 route99 = new Route99();
        String returnedDirection = route99.getDirection("6641", 0);
        assertEquals("EAST", returnedDirection);
    }

    @org.junit.jupiter.api.Test
    void assertGetDirectionCannotReturnDirection() {
        Route99 route99 = new Route99();
        String returnedDirection = route99.getDirection("6641", 12);
        assertEquals("N/A", returnedDirection);
    }

    @org.junit.jupiter.api.Test
    void assertGetRouteIdFindsRouteId() {
        Route99 route99 = new Route99();
        String returnedRouteId = route99.getRouteId("99");
        assertEquals("6641", returnedRouteId);
    }

    @org.junit.jupiter.api.Test
    void assertGetRouteIdCannotFindRouteId() {
        Route99 route99 = new Route99();
        String returnedRouteId = route99.getRouteId("1000");
        assertEquals("-1", returnedRouteId);
    }
}