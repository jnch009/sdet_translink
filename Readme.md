### How to Setup:
Preface, I am using a Windows OS for my project, but other OS should be able to use similar instructions.
1. Install a JDK from here https://learn.microsoft.com/en-us/java/openjdk/download
2. In the installation, make sure you enable "Modify Path Variable" and "Set or override JAVA_HOME variable"
3. Now you will have the JDK added to your path variable and a new JAVA_HOME system variable.
4. Install Maven from one of the following methods here https://maven.apache.org/install.html
5. Run "mvn clean install -U" to make sure all dependencies are installed and the code is compiled
6. To run the project, use the command "mvn exec:java"
7. To run tests and have the coverage report created, use the command "mvn clean install test -U"
8. Repeat step 5 if code has changed
   
For steps 5-7, you will run them from a command line/powershell/terminal.

### Environment Variables required:
JAVA_HOME: Should be set to the JDK's directory after installing it

API_KEY: Should be set to the API key retrieved from TransLink Open API
- Powershell: $env:API_KEY = "your_api_key"
- Command Line: set API_KEY=123

### Code Coverage:
The code coverage report can be found at "target\site\jacoco\index.html"
Current coverage percentage is 63%.

### Tools/External assistance used:
- Stack Overflow
- Baeldung
- Google Search
    - These websites were only used for looking up syntax and reminding myself on how to perform  operations like reading from a file, creating classes, try/catch, etc...
    - The implementation itself came from me only. No generative AI was used to formulate my solution.

- https://gtfs.org/documentation/realtime/language-bindings/java/
    - I utilized the example here for parsing GTFS-realtime data
- https://www.translink.ca/about-us/doing-business-with-translink/app-developer-resources/gtfs

### Assumptions:
- I need to find the ID which links to Route 99, therefore I downloaded the latest GTFS static data (Dec 18th 2026)
- route_short_name is assumed to be the route number (Won't perform this, correction below)
    - Instead, I will split the "route_url" on the "/route/" part.
        - I am assuming that each route has a URL and that only bus routes will contain "route/" in their URL (ie. https://translink.ca/schedules-and-maps/route/745/direction/0/schedule)
        - This is better than my first approach of using the route_short_name because skytrain/rail won't have one and the route_short_name for numbers is generally in 3 digits too. ie. 099 is equivalent to the 99. So I wouldn't need to force my code to handle that.

### Known issues/Confusions:
1. I did not implement a test for the displayResults method in Route99.java. The /gtfsposition API returns us an input stream that we parse using FeedMessage.parseFrom, but there does not appear to be a simple way to mock the FeedMessage/FeedEntity without downloading it, decoding it, etc...

2. The test "assertReturnedVehiclesHaveNoDuplicates" handles this step "The reported Route 99 vehicle count contains no duplicate vehicle IDs. " in Task B. The logic I am using in this test is to take the returned list from getGTFSRealtime() and compare it with the size of the set, however I am doing almost the exact same logic starting from Line 36 in getGTFSRealtime(). 
