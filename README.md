# Smart Campus Sensor and Room Management API

**Module:** 5COSC022W Client-Server Architectures  
**Student:** Isuri Alwis  
**Student ID:** 20232660  
**Year:** 2025/26

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

## Overview

This is a RESTful API built for the University of Westminster's Smart Campus initiative. It manages campus rooms and the IoT sensors deployed within them, including a full history of sensor readings. The API is built using JAX-RS (Jersey 2.34) deployed on Apache Tomcat 9, with all data stored in-memory using `ConcurrentHashMap`.

The resource hierarchy is:

```
/api/v1/
├── /rooms
│   ├── GET    - list all rooms
│   ├── POST   - create a room
│   └── /{roomId}
│       ├── GET    - get one room
│       └── DELETE - delete room (blocked if sensors exist)
└── /sensors
    ├── GET    - list all sensors (optional ?type= filter)
    ├── POST   - register a sensor (validates roomId)
    └── /{sensorId}/readings
        ├── GET  - get reading history
        └── POST - add a new reading
```

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

## Tech Stack

- Java 17
- JAX-RS / Jersey 2.34
- Apache Tomcat 9
- Maven
- Jackson (JSON)
- NetBeans 18

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

## How to Build and Run

### Prerequisites
- Java JDK 17
- Apache Tomcat 9
- NetBeans 18 (or any IDE with Maven support)

### Steps

1. Clone the repository:
```bash
git clone https://github.com/Alwis777/SmartCampusAPI.git
```

2. Open the project in NetBeans via **File -> Open Project**

3. In NetBeans, go to **Tools -> Servers** and add your Apache Tomcat 9 installation if not already configured

4. Right-click the project -> **Clean and Build** - wait for `BUILD SUCCESS`

5. Right-click the project -> **Run** - Tomcat will start and deploy the application

6. The API is now live at:
```
http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/
```

### Sample Data on Startup

The application loads three rooms and three sensors automatically when the server starts:

| Room ID | Name |
|---|---|
| LIB-301 | Library Quiet Study |
| CS-101 | Computer Science Lab |
| ENG-205 | Engineering Workshop |

| Sensor ID | Type | Status | Room |
|---|---|---|---|
| TEMP-001 | Temperature | ACTIVE | LIB-301 |
| CO2-001 | CO2 | ACTIVE | CS-101 |
| OCC-001 | Occupancy | MAINTENANCE | ENG-205 |

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

## Sample curl Commands

**1. Discovery endpoint**
```bash
curl -X GET http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/
```

**2. Create a new room**
```bash
curl -X POST http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"HALL-101","name":"Main Hall","capacity":100}'
```

**3. Filter sensors by type**
```bash
curl -X GET "http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/sensors?type=CO2"
```

**4. Post a sensor reading**
```bash
curl -X POST http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":26.5}'
```

**5. Attempt to delete a room with sensors (triggers 409)**
```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI-Tomcat/api/v1/rooms/LIB-301
```

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

## Conceptual Report

### Part 1: Service Architecture and Setup

#### 1.1 - JAX-RS Resource Lifecycle and In-Memory Data Management

By default, JAX-RS creates a new instance of each Resource class for every incoming HTTP request. This behavior is called a request-scoped lifecycle. While this method is great for thread isolation, it creates a big challenge for in-memory data storage. If data were kept as instance variables inside a Resource class, it would be completely lost the moment the request finishes.

To solve this issue, all application data in this project is stored in static ConcurrentHashMap fields inside a dedicated DataStore class. Static fields belong to the class itself rather than to any specific instance. This means they stay the same across all requests for the entire time the server runs. A ConcurrentHashMap is used instead of a regular HashMap because multiple HTTP requests can come in at the same time. A standard HashMap is not safe for use by multiple threads, which means that simultaneous reads and writes can easily corrupt its internal data. On the other hand, a ConcurrentHashMap safely manages concurrent access without needing explicit synchronized blocks.

Another option would be to annotate a Resource class with @Singleton, which would make JAX-RS reuse a single instance. While this approach works, it brings its own synchronization challenges since all threads share the same object state. The static DataStore pattern is much cleaner and does a better job of separating architectural concerns.

#### 1.2 - HATEOAS and the Discovery Endpoint

HATEOAS (Hypermedia as the Engine of Application State) is a design principle stating that an API response should include links that guide clients to related resources and available actions, instead of requiring clients to know all URLs beforehand.

The discovery endpoint at `GET /api/v1/` shows this idea by returning not just metadata but also a detailed map of available resource paths. A client that has never interacted with this API can start at the root URL and navigate the whole system without needing to consult external documentation.

The practical benefit of this approach is significant. With static documentation, any change to a server-side URL can break client integrations without warning. With HATEOAS, clients follow dynamic links from responses and adjust automatically. This method also reduces the connection between the client and server. The server can change its URL layout, and clients will logically find the new paths during use. This flexibility is especially useful in large enterprise systems where multiple teams develop clients independently.

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

### Part 2: Room Management

#### 2.1 - Returning Full Objects vs IDs Only

When a client calls `GET /api/v1/rooms`, the API sends back the complete Room object for each entry. An alternative design could return just a list of identifiers, like `["LIB-301", "CS-101"]`.

Returning full objects needs only one HTTP request to get all usable data. In typical campus management situations where room objects are relatively small, the network overhead is minimal. The main benefit is that clients can immediately display a complete list without needing any follow-up API calls.

On the other hand, returning only IDs gives a smaller initial response but requires the client to make additional GET requests to get the details. This situation is known as the N+1 problem. It creates much more network traffic, increases latency, and places extra processing on the client device. Although a hybrid approach — like returning a summary object for each room - might work well in high-frequency or bandwidth-limited circumstances, full objects were chosen for this application to focus on simplicity and maximum convenience for the client.

#### 2.2 - DELETE Idempotency

An operation in HTTP is said to be idempotent when repeating the same request produces the same server state as making it once. In this implementation, `DELETE /api/v1/rooms/{roomId}` is fully idempotent with regard to overall server state, but it is not necessarily identical in terms of HTTP response codes. The first call returns 204 No Content. A second identical request returns 404 Not Found because the room no longer exists. This behaviour is acceptable under the HTTP specification since the resource is successfully gone in both cases, which is the intended outcome.

This is much different compared to a non-idempotent operation such as POST, where each call creates a new resource and the server changes with each subsequent call. The practical implication for clients is that it is perfectly safe to resend a DELETE request after a network failure - there is no risk of accidentally deleting a different resource or corrupting overall system state.

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

### Part 3: Sensor Operations

#### 3.1 - @Consumes and Content-Type Mismatch

The `@Consumes(MediaType.APPLICATION_JSON)` annotation instructs JAX-RS that this POST method only accepts requests containing a `Content-Type: application/json` header. If a client sends a request with a different content type - such as `text/plain` or `application/xml` - JAX-RS rejects the request before it reaches the method body.

The framework automatically returns an HTTP 415 Unsupported Media Type response during the request matching phase. No resource method is invoked. The client receives a clear signal that the format of the data is incorrect rather than the data itself, which is important for debugging.

Without the `@Consumes` annotation, JAX-RS would attempt to deserialise the unsupported format and likely throw a parsing exception. This exception would need to be handled separately, resulting in error handling that is less clean and less informative.

#### 3.2 - Query Parameters vs Path Parameters for Filtering

The filtering is implemented using `@QueryParam("type")`, so requests like `GET /api/v1/sensors?type=CO2` return only sensors matching that type. An alternative design would embed the type in the path: `GET /api/v1/sensors/type/CO2`.

Filtering with query parameters is more suitable for several reasons. First, they are optional by nature - when no type parameter is provided, a complete list of sensors is returned. A path-based design would not handle this easily and would need a separate endpoint. Second, query parameters clearly indicate that the request is a search operation on a collection, not navigation to a specific sub-resource. A URL like `/sensors/type/CO2` implies a resource exists at `type/CO2`, which is semantically misleading.

Multiple filters are also supported by query parameters - for example `GET /api/v1/sensors?type=CO2&status=ACTIVE` - without any need to alter the URL structure. REST conventions suggest using path segments to locate resources and query parameters to narrow down collections.

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

### Part 4: Sub-Resources

#### 4.1 - Sub-Resource Locator Pattern

The sub-resource locator is implemented in `SensorResource` using a method annotated with `@Path("/{sensorId}/readings")` but without any HTTP method annotation. When a request is made to `/sensors/{id}/readings`, JAX-RS calls this method, which returns an instance of `SensorReadingResource`. The framework then continues processing the request within that class.

This approach provides clear separation of concerns. All reading-related logic is placed in `SensorReadingResource` instead of being added to `SensorResource`. In large APIs, placing all endpoints in a single class leads to poor maintainability - the class becomes too large, harder to test, and more difficult to modify safely. By separating responsibilities, each class remains focused and easier to extend. If readings need to support pagination or additional filtering in the future, only `SensorReadingResource` needs to change.

___________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________________

### Part 5: Advanced Error Handling and Security

#### 5.1 - HTTP 422 vs HTTP 404 for Missing References

When a client attempts to create a sensor with a `roomId` that does not exist, the API returns 422 Unprocessable Entity instead of 404 Not Found.

A 404 response indicates that the requested URL does not exist. In this case, the endpoint `/api/v1/sensors` is valid. The issue lies within the request body, where the `roomId` references a resource that does not exist. The request is valid JSON and was successfully parsed, but it failed due to a logical validation error. The 422 status code correctly represents this situation.

Using 404 here would mislead clients into thinking the endpoint itself is missing. Using 422 provides a more accurate and useful error response, making client-side debugging significantly clearer.

#### 5.2 - Cybersecurity Risks of Exposing Stack Traces

If an unhandled exception reaches the HTTP response, many Java frameworks return the full stack trace. This creates a serious security risk. A stack trace exposes internal class names, package structure, line numbers, and library versions. It also reveals how the application processes requests internally. Attackers can use this information to identify known vulnerabilities in specific library versions and exploit weaknesses in the system.

To prevent this, a `GlobalExceptionMapper<Throwable>` is used to intercept all unhandled exceptions. It logs detailed information server-side and returns a generic message to the client without exposing any internal details. This is standard practice in any production-grade API.

#### 5.5 - JAX-RS Filters vs Manual Logging

Adding `Logger.info()` statements manually inside each resource method is time-consuming, repetitive, and prone to errors. If a developer adds a new endpoint and forgets to include logging, that endpoint will have no observability at all.

Using `ContainerRequestFilter` and `ContainerResponseFilter` addresses this centrally. Every request and response is automatically monitored by the filter. The `LoggingFilter` records the incoming HTTP method and URI, and the outgoing response status code, from a single class. This approach follows the DRY (Don't Repeat Yourself) principle and keeps resource classes focused on business logic. It also makes future improvements straightforward, everything is adjusted at a single point with no changes needed in any resource class.
