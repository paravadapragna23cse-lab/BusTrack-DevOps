# BusTrack — local development

Requirements: Java 21, Maven, Docker with Compose. Run `docker compose -f compose.db.yml up -d`, wait for `docker compose -f compose.db.yml ps` to report healthy, then `mvn clean package` and `mvn spring-boot:run`. Open http://localhost:8081/.

This is a local lab demonstration, not a production deployment. Admin and student pages are not authenticated; locations are manually entered and ETAs are estimates. Do not expose it publicly or use actual student or driver data. Default database credentials are local demonstration values only; replace them before any nonlocal deployment. The database listens on localhost port 3307, and application uses port 8081. Stop with Ctrl+C, then `docker compose -f compose.db.yml down` (keeps data). Do not use `down -v` unless you intend to erase the database.
BusTrack supports simulated bus location tracking and status updates.
