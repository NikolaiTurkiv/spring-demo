FROM gradle:8.14-jdk21-alpine AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY src ./src
RUN gradle --no-daemon -Dhttps.protocols=TLSv1.2 bootJar

RUN jlink \
    --add-modules java.base,java.desktop,java.instrument,java.logging,java.management,java.naming,java.security.jgss,java.xml,jdk.management,jdk.unsupported \
    --strip-debug \
    --no-header-files \
    --no-man-pages \
    --compress=2 \
    --exclude-files='**/libawt*,**/libfontmanager*,**/libjavajpeg*,**/liblcms*,**/libjsound*,**/libsplashscreen*,**/libjawt*' \
    --output /opt/java-runtime \
    && rm /opt/java-runtime/lib/security/cacerts \
    && cp -L "${JAVA_HOME}/lib/security/cacerts" /opt/java-runtime/lib/security/cacerts

FROM alpine:3.24 AS runtime-base
RUN apk add --no-cache libstdc++

FROM scratch
ENV JAVA_HOME=/opt/java
ENV PATH="/opt/java/bin:${PATH}"
ENV TZ=UTC
ENV JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=/app"
WORKDIR /app
COPY --from=runtime-base /lib /lib
COPY --from=runtime-base /usr/lib/libstdc++.so.6* /usr/lib/
COPY --from=runtime-base /usr/lib/libgcc_s.so.1 /usr/lib/
COPY --from=build /opt/java-runtime /opt/java
COPY --from=build /workspace/build/libs/*.jar /app/app.jar
EXPOSE 8080
USER 0:0
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
