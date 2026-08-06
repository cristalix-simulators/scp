ARG MODULE
ARG REPO_ID=c7x-repo

FROM maven:3.9-eclipse-temurin-25-alpine AS dependencies-pull
ARG REPO_ID
WORKDIR /dependencies
COPY docker/plugin/runtime-dependencies.pom pom.xml
RUN --mount=type=secret,id=repo_user,env=C7X_USERNAME \
    --mount=type=secret,id=repo_password,env=C7X_PASSWORD \
    mkdir -p /root/.m2 \
    && echo \
        "<settings>\
          <servers>\
              <server>\
                  <id>${REPO_ID}</id>\
                  <username>${C7X_USERNAME}</username>\
                  <password>${C7X_PASSWORD}</password>\
              </server>\
          </servers>\
       </settings>" > /root/.m2/settings.xml \
    && mvn dependency:resolve --no-transfer-progress
RUN mvn dependency:copy-dependencies -DoutputDirectory=libs -DstripVersion=true --no-transfer-progress

#FROM gradle:9-jdk25 AS build
#ARG MODULE
#RUN apt-get update && \
#    apt-get install -y openjdk-8-jdk
#WORKDIR /plugin
#COPY gradle/ gradle/
#COPY settings.gradle.kts build.gradle.kts gradle.properties deployment.gradle ./
#COPY commons/ commons/
#COPY ${MODULE}/ ${MODULE}/
#RUN --mount=type=secret,id=repo_user,env=C7X_USERNAME \
#    --mount=type=secret,id=repo_password,env=C7X_PASSWORD \
#    gradle :${MODULE}:build --parallel

FROM eclipse-temurin:25-jre-alpine AS runtime

ARG MODULE

RUN apk add --no-cache libgcc

WORKDIR /server
COPY docker/plugin/entrypoint.sh entrypoint.sh
COPY docker/plugin/jvm.options jvm.options
COPY ${MODULE}/server-config/ ./
COPY --from=dependencies-pull /dependencies/libs/diamondpaper-*.jar paper.jar
COPY --from=dependencies-pull /dependencies/libs/bukkit-api-*.jar ./plugins/CoreAPI.jar
#COPY --from=build /plugin/${MODULE}/build/libs/*.jar ./plugins/app-plugin.jar

RUN chmod +x entrypoint.sh

ENTRYPOINT ["./entrypoint.sh"]
