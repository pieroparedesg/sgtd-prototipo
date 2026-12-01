# Imagen para desplegar el prototipo (por ejemplo, en Render).
# Etapa 1: compila el proyecto con Maven y Java 21.
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Etapa 2: solo el JRE y el .jar compilado.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Perfil de demostración con H2 en memoria; se puede cambiar desde las variables de entorno del servicio
ENV SPRING_PROFILES_ACTIVE=demo
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
