# 1. Compilation, tests sans base et creation du WAR
FROM maven:3.9-eclipse-temurin-17 AS construction
WORKDIR /projet
COPY pom.xml .
COPY EcoleModel/pom.xml EcoleModel/
COPY EcoleInterface/pom.xml EcoleInterface/
COPY EcoleModel/src EcoleModel/src
COPY EcoleModel/test EcoleModel/test
COPY EcoleInterface/src EcoleInterface/src
COPY EcoleInterface/test EcoleInterface/test
COPY EcoleInterface/WebContent EcoleInterface/WebContent
RUN mvn -B -q verify -DexcludedGroups=base

# 2. Image de production : Tomcat et le WAR, sans outil de compilation
FROM tomcat:9.0-jre17-temurin
RUN groupadd --system ecole && useradd --system --gid ecole ecole \
	&& chown -R ecole:ecole /usr/local/tomcat
COPY --from=construction --chown=ecole:ecole /projet/EcoleInterface/target/EcoleInterface.war /usr/local/tomcat/webapps/
USER ecole
ENV ECOLE_PROFIL=prod
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=30s \
	CMD curl -fsS http://localhost:8080/EcoleInterface/Connexion > /dev/null || exit 1
