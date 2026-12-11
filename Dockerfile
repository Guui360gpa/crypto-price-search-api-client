# API Spring Boot (Java 21)

# Etapa 1: build com Maven
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Dependencias primeiro: mudam pouco, entao ficam em cache entre builds
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src src
# Os testes rodam fora da imagem (./mvnw test); aqui so empacota
RUN ./mvnw -q -B package -DskipTests && cp target/cryptopricesearch-*.jar app.jar

# Etapa 2: so o JRE e o jar
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/app.jar app.jar
USER app

EXPOSE 8080
# Respeita o limite de memoria do conteiner
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
