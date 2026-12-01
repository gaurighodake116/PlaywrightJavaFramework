package tests;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;

public class APITest {
    @Test
    public void e2eApiTest() {

        // Step 1: Login to get the token
        HashMap <Object, Object> loginPaylolad = new HashMap<>();
        loginPaylolad.put("email","gaurighodake116@gmail.com");
        loginPaylolad.put("password", "MyNewPractice26@");

        Playwright playwright = Playwright.create();
        APIRequestContext apiRequest = playwright.request().newContext();
        APIResponse loginResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginPaylolad));
        Assert.assertTrue(loginResponse.ok());
        System.out.println("apiResponse: "+loginResponse.text());

        String token = JsonPath.read(loginResponse.text(), "$.token");
        System.out.println("Login success: "+token);

        // Step 2:  Create event
        String evenTitle = "Playwright API Test Event";
        HashMap <Object, Object> createEventPayload = new HashMap<>();
        createEventPayload.put("title", evenTitle);
        createEventPayload.put("description", "Description of My New Event");
        createEventPayload.put("category", "Sports");
        createEventPayload.put("city", "Test City");
        createEventPayload.put("venue", "Test Venue");
        createEventPayload.put("eventDate", "2026-11-30T18:18");
        createEventPayload.put("price", 80);
        createEventPayload.put("totalSeats", 80);

        APIResponse eventResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create()
                        .setHeader("Authorization", "Bearer "+token)
                        .setData(createEventPayload));

        Assert.assertTrue(eventResponse.ok(), "Event creation shuld be successful");
        int eventId = JsonPath.read(eventResponse.text(), "$.data.id");
        System.out.println("Event created with ID: "+eventId);

        // Step 3: Get created event
        APIResponse retrieveEvent = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events?",
                RequestOptions.create()
                .setQueryParam("page", "1").setQueryParam("limit", "12")
                .setHeader("Authorization", "Bearer "+token));
        System.out.println("retrieveEvent response: "+retrieveEvent.text());
        Assert.assertTrue(retrieveEvent.ok(), "Retrieve event should be successful");

        List<Integer> allEventIds = JsonPath.read(retrieveEvent.text(), "$.data[*].id");
        Assert.assertTrue((allEventIds.contains(eventId)), "Created event should be present in the list of events");

        // Step 4: Delete created event
        APIResponse deleteEvent = apiRequest.delete("https://api.eventhub.rahulshettyacademy.com/api/events/"+eventId,
                RequestOptions.create()
                        .setHeader("Authorization", "Bearer "+token));
        Assert.assertTrue(deleteEvent.ok(), "Delete event should be successful");
        System.out.println("Event deleted with ID: "+eventId);

        // Step 5: Verify event deletion: Get events response and check that the deleted event is not present
        APIResponse retrieveEventAfterDeletion = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events?",
                RequestOptions.create()
                        .setQueryParam("page", "1").setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer "+token));
        System.out.println("retrieveEventAfterDeletion response: "+retrieveEventAfterDeletion.text());
        Assert.assertTrue(retrieveEventAfterDeletion.ok(), "Retrieve event after deletion should be successful");
        List<Integer> allEventIdsAfterDeletion = JsonPath.read(retrieveEventAfterDeletion.text(), "$.data[*].id");
        Assert.assertFalse((allEventIdsAfterDeletion.contains(eventId)), "Deleted event should not be present in the list of events after deletion");
        System.out.println("Deletion verified. eventID: "+eventId+" is not present in the list of events after deletion");
    }
}
