FROM gradle:8.5-jdk17 AS build
WORKDIR /app
COPY build.gradle settings.gradle ./
COPY src ./src
RUN gradle installDist -x test --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/install/SalonService /app/
RUN chmod +x bin/SalonService

ENTRYPOINT ["bin/SalonService"]
