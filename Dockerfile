FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY SarahaProjectDS.java SarahaGUI.java SarahaWeb.java ./
RUN javac --add-modules jdk.httpserver SarahaProjectDS.java SarahaGUI.java SarahaWeb.java

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/*.class ./
RUN mkdir -p /data && chown 10001:10001 /data
USER 10001:10001
ENV PORT=9080 SARAHA_DATA_DIR=/data
EXPOSE 9080
ENTRYPOINT ["java", "--add-modules", "jdk.httpserver", "SarahaWeb"]
