# Azure DevOps MCP Server

This is a Model Context Protocol (MCP) server implementation that provides a RESTful API for managing Azure DevOps User Stories. It offers a comprehensive set of endpoints for CRUD operations, querying, and managing user stories in your Azure DevOps projects.

## Features

- Complete CRUD operations for User Stories
- Query user stories by various criteria (iteration, state, assignee, tags)
- Create user stories from templates
- Reorder user stories in the backlog
- Built with Spring Boot and WebFlux for reactive, non-blocking I/O
- Comprehensive input validation and error handling
- Docker support for easy deployment

## Prerequisites

- Java 21 or higher
- Maven 3.6 or higher
- Docker (optional, for containerized deployment)
- Azure DevOps organization and project
- Personal Access Token (PAT) with appropriate permissions (Work Items Read & Write)

## Configuration

### Application Properties

Create or update `application.properties` with your Azure DevOps details:

```properties
# Azure DevOps Configuration
azure.devops.organization=your-organization
azure.devops.project=your-project
azure.devops.pat=your-personal-access-token

# Server Configuration
server.port=8080

# MCP Server Configuration
spring.ai.mcp.server.enabled=true
spring.ai.mcp.server.name=azure-devops-mcp
spring.ai.mcp.server.capabilities.tool=true

# Logging
logging.level.com.mymcp.azdevopsmcp=DEBUG
```

## API Documentation

### Base URL
All API endpoints are prefixed with `/api/user-stories`

### Endpoints

#### 1. Get User Stories by Iteration
```
GET /api/user-stories/iteration/{iterationId}
```
**Parameters:**
- `iterationId` (path, required): The ID or path of the iteration

**Example Response:**
```json
[
  {
    "id": 12345,
    "title": "As a user, I want to log in",
    "state": "New",
    "iterationPath": "MyProject\Iteration 1",
    "description": "User should be able to log in with email and password"
  }
]
```

#### 2. Get User Story by ID
```
GET /api/user-stories/{userStoryId}
```
**Parameters:**
- `userStoryId` (path, required): The ID of the user story

#### 3. Create a New User Story
```
POST /api/user-stories
```
**Request Body:**
```json
{
  "title": "As a user, I want to reset my password",
  "description": "User should be able to request a password reset",
  "state": "New",
  "iterationPath": "MyProject\Iteration 1"
}
```

#### 4. Create User Story from Template
```
POST /api/user-stories/from-template?templateId={templateId}
```
**Parameters:**
- `templateId` (query, required): The ID of the template to use

**Request Body:**
```json
{
  "title": "As a user, I want to update my profile",
  "description": "User should be able to update their profile information"
}
```

#### 5. Update User Story
```
PUT /api/user-stories/{userStoryId}
```
**Parameters:**
- `userStoryId` (path, required): The ID of the user story to update

**Request Body:**
```json
{
  "System.State": "In Progress",
  "System.AssignedTo": "user@example.com"
}
```

#### 6. Reorder User Stories
```
POST /api/user-stories/reorder
```
**Request Body:**
```json
["12345", "67890", "54321"]
```

#### 7. Get User Stories by State
```
GET /api/user-stories/state/{state}
```
**Parameters:**
- `state` (path, required): The state to filter by (e.g., "New", "In Progress", "Done")

#### 8. Get User Stories by Assignee
```
GET /api/user-stories/assigned-to/{assignee}
```
**Parameters:**
- `assignee` (path, required): The email or display name of the assignee

#### 9. Get User Stories by Tag
```
GET /api/user-stories/tagged/{tag}
```
**Parameters:**
- `tag` (path, required): The tag to filter by

## Error Handling

The API returns appropriate HTTP status codes and error messages in the response body:

- `400 Bad Request`: Invalid input parameters
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server-side error

Example error response:
```json
{
  "timestamp": "2023-01-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "User story title cannot be empty"
}
```

## Building and Running

### Build the Application
```bash
mvn clean package
```

### Run the Application
```bash
java -jar target/azdevopsmcp-0.0.1-SNAPSHOT.jar
```

### Docker Deployment

1. Build the Docker image:
```bash
docker build -t azure-devops-mcp .
```

2. Run the container:
```bash
docker run -p 8080:8080 -e AZURE_DEVOPS_ORGANIZATION=your-org -e AZURE_DEVOPS_PROJECT=your-project -e AZURE_DEVOPS_PAT=your-pat azure-devops-mcp
```

## Development

### Code Style
This project follows the Google Java Style Guide with the following modifications:
- 4 spaces for indentation
- 120 character line length
- K&R style braces

### Testing
Run the test suite with:
```bash
mvn test
```

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## MCP Client Configuration

To connect to this MCP server from your MCP client, configure the following:

1. Server URL: `http://localhost:8080` (or your deployed server URL)
2. API Endpoint: `/api/prompt`
3. Method: POST
4. Request Format:
```json
{
    "prompt": "your natural language query"
}
```

### Example Client Code (Python)

```python
import requests

def query_mcp_server(prompt):
    url = "http://localhost:8080/api/prompt"
    headers = {
        "Content-Type": "application/json"
    }
    data = {
        "prompt": prompt
    }
    
    response = requests.post(url, json=data, headers=headers)
    return response.json()

# Example usage
result = query_mcp_server("Show me the user stories for the next iteration")
print(result)
```

### Example Prompts

1. Get next iteration user stories:
```
Show me the user stories for the next iteration
```

2. Filter by state:
```
Show me active user stories in the next iteration
```

## Response Format

The server returns responses in the following format:

```json
{
    "body": {
        "content": "Here are the user stories for the next iteration:\n\nID: 1\nTitle: Story Title\nState: Active\nIteration: Sprint 1\nDescription: Story description..."
    }
}
```

## Development

### Running Tests

```bash
mvn test
```

### Building the Project

```bash
mvn clean package
```

## Docker Support

The project includes Docker support with the following files:
- `Dockerfile`: For building the application container
- `docker-compose.yml`: For orchestrating the container

## Error Handling

The server handles various error cases:
- Invalid/empty prompts
- Azure DevOps API errors
- Authentication failures

Error responses will be returned in the same format as successful responses, with appropriate error messages in the content field.

## Contributing

Feel free to open issues or submit pull requests for any improvements.

## License

This project is licensed under the MIT License - see the LICENSE file for details.
