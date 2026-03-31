# time-app


## examples of requests

- `/time`
- `/time?timezone=UTC%2B2`
- `/time?timezone=UTC-3`

## Run

1. build project:
   `mvn clean package`

2. copy `target/time-app.war` into directory `webapps` of Tomcat

3. Open:
   `http://localhost:8080/time-app/time`
