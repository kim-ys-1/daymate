import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.http.NotFoundResponse;

import java.time.format.DateTimeParseException;
import java.time.LocalDate;

public class Main {
    private final TodoService todoService = new TodoService();
    private Javalin app;

    public static void main(String[] args) {
        Main main = new Main();
        main.startServer();
    }

    public void startServer() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.setDateFormat(new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"));

        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        app = Javalin.create(config -> {
            io.javalin.json.JavalinJackson jsonMapper = new io.javalin.json.JavalinJackson(objectMapper, false);

            config.jsonMapper(jsonMapper);

            configureRoutes(config);
            configureExceptionHandling(config);
        });

        app.start(8080);
    }

    public void configureRoutes(JavalinConfig config) {
        config.routes.get("/api/todos", ctx -> {
            ctx.json(todoService.getAllTodos());
        });

        config.routes.post("/api/todos", ctx -> {
            CreateTodoRequest request = ctx.bodyAsClass(CreateTodoRequest.class);

            LocalDate dueDate = request.dueDate() == null || request.dueDate().isBlank() ? null : LocalDate.parse(request.dueDate());

            Todo newTodo = todoService.addTodo(request.title(), request.priority(), dueDate, request.description());

            ctx.status(201);
            ctx.json(newTodo);
        });

        config.routes.patch("/api/todos/{id}", ctx -> {
            String id = ctx.pathParam("id");

            Todo existingTodo = todoService.findTodoById(id);

            if (existingTodo == null) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            JsonNode request = ctx.bodyAsClass(JsonNode.class);
            // 1. 입력값 검증 및 변환
            boolean hasTitle = request.has("title");
            boolean hasPriority = request.has("priority");
            boolean hasDueDate = request.has("dueDate");
            boolean hasDescription = request.has("description");

            String title = null;
            Priority priority = null;
            LocalDate dueDate = null;
            String description = null;

            if (hasTitle) {
                if (request.get("title").isNull()) {
                    throw new IllegalArgumentException("제목은 null일 수 없습니다.");
                }

                title = request.get("title").asText();

                if (title.trim().isEmpty()) {
                    throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
                }
            }
            if (hasPriority) {
                if (request.get("priority").isNull()) {
                    throw new IllegalArgumentException("우선순위는 null일 수 없습니다.");
                }

                String priorityValue = request.get("priority").asText();
                priority = Priority.valueOf(priorityValue);
            }
            if (hasDueDate) {
                dueDate = request.get("dueDate").isNull()
                        ? null
                        : LocalDate.parse(request.get("dueDate").asText());
            }
            if (hasDescription) {
                description = request.get("description").isNull()
                        ? null
                        : request.get("description").asText();
            }

            // 2. 실제 Todo 수정

            if (hasTitle) {
                todoService.updateTitle(id, title);
            }

            if (hasPriority) {
                todoService.updatePriority(id, priority);
            }

            if (hasDueDate) {
                todoService.updateDueDate(id, dueDate);
            }

            if (hasDescription) {
                todoService.updateDescription(id, description);
            }

            ctx.json(existingTodo);
        });

        config.routes.patch("/api/todos/{id}/toggle", ctx -> {
            String id = ctx.pathParam("id");
            boolean toggle = todoService.toggleTodo(id);

            if (!toggle) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.json(todoService.findTodoById(id));
        });

        config.routes.delete("/api/todos/{id}", ctx -> {
            String id = ctx.pathParam("id");
            boolean delete = todoService.deleteTodo(id);

            if (!delete) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.status(204);
        });
    }

    public void configureExceptionHandling(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (e, ctx) -> {
            ctx.status(400);
            ctx.json(new ErrorResponse(e.getMessage()));
        });

        config.routes.exception(DateTimeParseException.class, (e, ctx) -> {
            ctx.status(400);
            ctx.json(new ErrorResponse(e.getMessage()));
        });

        config.routes.exception(NotFoundResponse.class, (e, ctx) -> {
            ctx.status(404);
            ctx.json(new ErrorResponse(e.getMessage()));
        });

        config.routes.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();

            ctx.status(500);
            ctx.json(new ErrorResponse("서버 내부 오류가 발생했습니다."));
        });


    }
}
