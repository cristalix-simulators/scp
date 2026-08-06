FROM gradle:9.6-jdk25-alpine AS build

WORKDIR /src

COPY . .

RUN --mount=type=secret,id=repo_user,env=C7X_USERNAME \
    --mount=type=secret,id=repo_password,env=C7X_PASSWORD \
    --mount=type=cache,target=/home/gradle/.gradle \
    export \
        SCP_HOST=dummy \
        C7X_SSH_USER=dummy \
        C7X_SSH_PASSPHRASE=dummy \
        C7X_SSH_IDENTITY=dummy \
        SCP_DEST=dummy \
    && gradle :queue-service:jar --no-daemon

FROM eclipse-temurin:25-jre-alpine AS runtime

RUN apk add --no-cache libgcc

WORKDIR /server
COPY docker/service/entrypoint.sh entrypoint.sh
COPY docker/plugin/jvm.options jvm.options
COPY --from=build /src/queue-service/build/libs/queue-service-*.jar service.jar

RUN chmod +x entrypoint.sh

ENTRYPOINT ["./entrypoint.sh"]
