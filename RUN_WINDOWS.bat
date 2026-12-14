@echo off
 echo Infrastructure runs in Docker: PostgreSQL (5433, all five databases auto-created),
 echo Kafka (9092) and Keycloak realm civicpulse (8180).
 echo Run START_ALL_WINDOWS.bat from this folder - it starts the Docker services,
 echo sets DB env vars, then launches all backends, the gateway and the frontend.
 pause
