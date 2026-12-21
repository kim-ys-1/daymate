import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.http.NotFoundResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import io.javalin.http.staticfiles.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private final TodoService todoService;

    public Main() throws IOException, SQLException {
        this.todoService = new TodoService();
    }

    public static void main(String[] args) throws IOException, SQLException {
        Main main = new Main();
        main.startServer();
    }

    public void startServer() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.setDateFormat(new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"));

        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Javalin app = Javalin.create(config -> {
            io.javalin.json.JavalinJackson jsonMapper = new io.javalin.json.JavalinJackson(objectMapper, false);

            config.jsonMapper(jsonMapper);

            config.staticFiles.add("public", Location.EXTERNAL);

            configureRoutes(config);
            configureExceptionHandling(config);
        });

        app.start(8080);
    }

    public void configureRoutes(JavalinConfig config) {
        config.routes.get("/api/todos", ctx -> {
            ctx.json(todoService.getAllTodos());
        });

        config.routes.get("/api/todos/{id}", ctx -> {
            String id = ctx.pathParam("id");

            Todo todo = todoService.findTodoById(id);

            if (todo == null) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.json(todo);
        });

        config.routes.post("/api/todos", ctx -> {
            CreateTodoRequest request = ctx.bodyAsClass(CreateTodoRequest.class);
            if (request == null) {
                throw new IllegalArgumentException("요청 본문이 올바르지 않습니다.");
            }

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

                if (!request.get("title").isTextual()) {
                    throw new IllegalArgumentException("제목은 문자열이어야 합니다.");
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

                if (!request.get("priority").isTextual()) {
                    throw new IllegalArgumentException("우선순위는 문자열이어야 합니다.");
                }

                String priorityValue = request.get("priority").asText();
                priority = Priority.valueOf(priorityValue);
            }

            if (hasDueDate) {
                if (!request.get("dueDate").isNull() && !request.get("dueDate").isTextual()) {
                    throw new IllegalArgumentException("마감일은 문자열이어야 합니다.");
                }

                dueDate = request.get("dueDate").isNull() ? null : LocalDate.parse(request.get("dueDate").asText());
            }

            if (hasDescription) {
                if (!request.get("description").isNull() && !request.get("description").isTextual()) {
                    throw new IllegalArgumentException("설명은 문자열이어야 합니다.");
                }

                description = request.get("description").isNull() ? null : request.get("description").asText();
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

            ctx.json(todoService.findTodoById(id));
        });

        config.routes.patch("/api/todos/{id}/toggle", ctx -> {
            String id = ctx.pathParam("id");
            boolean toggle = todoService.toggleTodo(id);

            if (!toggle) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.json(todoService.findTodoById(id));
        });

        config.routes.patch("/api/todos/{id}/hide", ctx -> {
            String id = ctx.pathParam("id");

            boolean hide = todoService.hideTodo(id);

            if (!hide) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.json(todoService.findTodoById(id));
        });

        config.routes.patch("/api/todos/{id}/restore", ctx -> {
            String id = ctx.pathParam("id");

            boolean restore = todoService.restoreTodo(id);

            if (!restore) {
                throw new NotFoundResponse("해당 할 일을 찾을 수 없습니다.");
            }

            ctx.json(todoService.findTodoById(id));
        });

        config.routes.delete("/api/todos", ctx -> {
            todoService.resetAllTodos();
            ctx.status(204);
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

        config.routes.exception(InvalidFormatException.class, (e, ctx) -> {
            ctx.status(400);
            ctx.json(new ErrorResponse("입력값의 형식이 올바르지 않습니다."));
        });

        config.routes.exception(JsonProcessingException.class, (e, ctx) -> {
            ctx.status(400);
            ctx.json(new ErrorResponse("JSON 요청 형식이 올바르지 않습니다."));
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
            logger.error("서버 내부 오류가 발생했습니다.", e);

            ctx.status(500);
            ctx.json(new ErrorResponse("서버 내부 오류가 발생했습니다."));
        });


    }
}
