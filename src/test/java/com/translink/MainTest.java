package com.translink;

import com.google.transit.realtime.GtfsRealtime;
import io.restassured.RestAssured;
import io.restassured.response.Response;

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

    @org.junit.jupiter.api.Test
    void assertGetRouteIdIsCalled() {
        Route99 route99 = new Route99();
        String returnedRouteId = route99.getRouteId("99");
        assertNotEquals("", returnedRouteId);
    }
}