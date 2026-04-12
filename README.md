**Smart Campus API**



**Overview**



This project is a RESTful API built for the University of Westminster Smart Campus initiative. The API manages rooms and sensors across campus and keeps a history of sensor readings. It was built using Java with the JAX-RS framework (Jersey implementation), Maven for dependency management, and deployed on Apache Tomcat 9.



**How to Build and Run**



**Prerequisites**

\- Java JDK 21

\- Apache NetBeans

\- Apache Tomcat 9

\- Maven (comes with NetBeans)



**Steps**

1\. Clone the repository:

```

git clone https://github.com/W1892980/SmartCampusAPI.git

```

2\. Open NetBeans and go to \*\*File > Open Project\*\*

3\. Navigate to the cloned folder and open it

4\. Right-click the project and click \*\*Clean and Build\*\*

5\. Right-click the project and click \*\*Run\*\*

6\. The API will be running at: `http://localhost:8080/SmartCampusAPI/api/v1`



**API Endpoints**

GET /api/v1 - Discovery endpoint

GET /api/v1/rooms - Get all rooms

POST /api/v1/rooms - Create a new room

GET /api/v1/rooms/{roomId} - Get a specific room

DELETE /api/v1/rooms/{roomId} - Delete a room

GET /api/v1/sensors - Get all sensors

GET /api/v1/sensors?type={type} - Filter sensors by type

GET /api/v1/sensors/{sensorId} - Get a specific sensor

POST /api/v1/sensors - Create a new sensor

DELETE /api/v1/sensors/{sensorId} - Delete a sensor

GET /api/v1/sensors/{sensorId}/readings - Get all readings for a sensor

POST /api/v1/sensors/{sensorId}/readings - Add a new reading to a sensor





**Sample curl Commands**



1\. Get all rooms:

```

curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms

```



2\. Create a new room:

```

curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms -H "Content-Type: application/json" -d "{\\"id\\":\\"ENG-101\\",\\"name\\":\\"Engineering Lab\\",\\"capacity\\":25}"

```



3\. Create a new sensor:

```

curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors -H "Content-Type: application/json" -d "{\\"id\\":\\"TEMP-002\\",\\"type\\":\\"Temperature\\",\\"status\\":\\"ACTIVE\\",\\"currentValue\\":21.0,\\"roomId\\":\\"LIB-301\\"}"

```



4\. Add a reading to a sensor:

```

curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d "{\\"value\\":24.5}"

```



5\. Get all readings for a sensor:

```

curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings

```



**Report Questions**



1\. Part 1.1 - JAX-RS Resource Lifecycle



In JAX-RS, every time a new HTTP request comes in, a brand new instance of the resource class gets created to handle it. This means the resource class is not a singleton - it does not stay alive between requests. This had a direct impact on how I managed data in this project. If I had stored data inside the resource class itself, it would have been wiped out after every single request. To get around this, I created a separate DataStore class that uses static HashMaps to hold all the rooms, sensors and readings. Because the variables are static, they belong to the class itself rather than any one instance, so the data stays in memory for as long as the server is running regardless of how many resource instances get created and destroyed.



2\. Part 1.2 - HATEOAS



HATEOAS stands for Hypermedia as the Engine of Application State. The idea is that when a client calls your API, the response should not just return data but also include links pointing to related actions and resources. For example, instead of just returning a room object, the response could also include a link to that room's sensors. This is considered a sign of advanced REST design because it makes the API self-navigating. Client developers benefit because they do not have to memorise or hard-code URLs from a static document - the API itself tells them where to go next. It reduces the chance of clients using wrong URLs and makes the API easier to explore and integrate with.



3\. Part 2.1 - Returning IDs Only vs Full Objects



If a list endpoint returns only the IDs of rooms, the response will be very small and lightweight which saves bandwidth, especially when there are thousands of rooms. However, the downside is that the client then has to make a separate request for each ID to get the actual details, which increases the total number of network calls. On the other hand, returning the full room objects in the list means the client gets everything in one go without needing follow-up requests, but the response payload becomes much larger. For a campus with a small number of rooms, returning full objects makes more sense. For a system at a much larger scale, returning IDs with pagination would be more efficient.



4\. Part 2.2 - Is DELETE Idempotent?



Yes, DELETE is idempotent in my implementation. The first time you send a DELETE request for a room that exists, the server removes it and returns 200 OK. If the same DELETE request is sent again, the server will return 404 Not Found because the room is already gone. Even though the status code is different on the second call, the actual state of the server is the same both times - the room does not exist. Idempotency is about the end result on the server, not the response code. So no matter how many times the same DELETE request is sent, the outcome on the server is identical after the first call.



5\. Part 3.1 - @Consumes and Content Type Mismatch



The @Consumes(MediaType.APPLICATION\_JSON) annotation tells JAX-RS that the POST endpoint will only accept requests where the Content-Type header is set to application/json. If a client sends data in a different format like text/plain or application/xml, JAX-RS will reject the request automatically before it even reaches my code. The server will send back an HTTP 415 Unsupported Media Type response. This is useful because it means I do not have to manually check the format of incoming data - the framework handles it for me and prevents badly formatted requests from causing errors inside the application.



6\. Part 3.2 - @QueryParam vs Path Parameter for Filtering



Using a query parameter like ?type=CO2 is the better approach for filtering because query parameters are optional by design. This means the same endpoint GET /sensors can return all sensors when no parameter is given, and return only filtered results when the parameter is included. If the filter was part of the URL path like /sensors/type/CO2, it would imply that "type" is a specific resource with its own identity, which is not correct - it is just a search condition. Query parameters are also easier to combine, for example ?type=CO2\&status=ACTIVE, whereas path-based filters would require a completely different URL structure for every combination.



7\. Part 4.1 - Sub-Resource Locator Pattern



The sub-resource locator pattern means that instead of handling every nested URL inside one big resource class, you delegate the work to a separate dedicated class. In this project, the SensorResource class handles requests to /sensors, and when a request comes in for /sensors/{sensorId}/readings, it delegates that to a separate SensorReadingResource class. This keeps the code clean and organised because each class only has one job. If everything was written inside one class, it would become very large and difficult to navigate as the API grew. Having separate classes also makes it easier to update or fix one part of the API without accidentally breaking another.



8\. Part 5.2 - Why 422 Instead of 404



A 404 Not Found response is meant to tell the client that the URL they requested does not exist on the server. But in this case, the URL /api/v1/sensors is completely valid and working - the problem is not the URL, it is the data inside the request body. The client is trying to register a sensor with a roomId that does not exist in the system. HTTP 422 Unprocessable Entity is more accurate here because it tells the client that the server understood the request and the URL is fine, but the content itself has a logical problem. Returning 404 would be misleading and confusing for the client developer because they would think the endpoint does not exist.



9\. Part 5.4 - Security Risks of Exposing Stack Traces



Exposing a raw Java stack trace to anyone calling the API is a serious security risk. Stack traces contain the names of classes, packages, and methods inside the application, which gives an attacker a detailed map of how the code is structured. They can also show which third-party libraries and frameworks are being used along with version numbers, which makes it easy for an attacker to look up known vulnerabilities for those exact versions. Line numbers in the stack trace show exactly where something went wrong in the code, which helps attackers figure out how to trigger specific errors on purpose. By using a global exception mapper that catches all errors and returns a simple generic message, none of this internal information is ever sent to the client.



10\. Part 5.5 - Why Use Filters for Logging



Adding a JAX-RS filter for logging means that every single request and response is automatically logged without having to touch any of the resource classes. If I had manually added Logger.info() statements inside each method instead, I would have had to remember to add it to every new endpoint I create in the future, and if I wanted to change the log format I would have to update every single method. With a filter, all of that is handled in one place. It keeps the resource classes focused purely on their own logic and makes the logging easy to maintain or extend. It also guarantees that nothing is missed - every request goes through the filter regardless of which endpoint it hits.





