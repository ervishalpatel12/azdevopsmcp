FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copy the JAR file
COPY target/*.jar app.jar

# Environment variables for Azure DevOps configuration
ENV AZURE_DEVOPS_ORGANIZATION=your-organization \
    AZURE_DEVOPS_PROJECT=your-project \
    AZURE_DEVOPS_PAT=your-pat

# Expose port 8080
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
