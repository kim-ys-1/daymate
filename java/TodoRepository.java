import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TodoRepository {
    private static final String DB_PATH = "data/todos.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;
    private static final String CREATE_TABLE_SQL = """
    CREATE TABLE IF NOT EXISTS todos (
        id TEXT PRIMARY KEY,
        title TEXT NOT NULL,
        completed INTEGER NOT NULL,
        created_at TEXT NOT NULL,
        due_date TEXT,
        priority TEXT NOT NULL,
        description TEXT,
        hidden INTEGER NOT NULL
    );
    """;
    private static final String CREATE_SEQUENCE_TABLE_SQL = """
    CREATE TABLE IF NOT EXISTS todo_sequence (
        id INTEGER PRIMARY KEY CHECK (id = 1),
        last_number INTEGER NOT NULL
    );
    """;
    private static final String INITIALIZE_SEQUENCE_SQL = """
    INSERT OR IGNORE INTO todo_sequence (id, last_number)
    SELECT 1, COALESCE(MAX(CAST(SUBSTR(id, 2) AS INTEGER)), 0)
    FROM todos;
    """;
    private static final String SELECT_SEQUENCE_SQL = """
    SELECT last_number
    FROM todo_sequence
    WHERE id = 1;
    """;

    private static final String UPDATE_SEQUENCE_SQL = """
    UPDATE todo_sequence
    SET last_number = last_number + 1
    WHERE id = 1
    RETURNING last_number;
    """;
    private static final String INSERT_TODO_SQL = """
    INSERT INTO todos (
        id, title, completed, created_at,
        due_date, priority, description, hidden
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?);
    """;
    private static final String SELECT_TODO_BY_ID_SQL = """
    SELECT *
    FROM todos
    WHERE id = ?;
    """;
    private static final String SELECT_ALL_TODOS_SQL = """
    SELECT *
    FROM todos
    ORDER BY created_at ASC;
    """;
    private static final String UPDATE_TODO_SQL = """
    UPDATE todos
    SET
        title = ?,
        completed = ?,
        due_date = ?,
        priority = ?,
        description = ?,
        hidden = ?
    WHERE id = ?;
    """;
    private static final String DELETE_TODO_SQL = """
    DELETE FROM todos
    WHERE id = ?;
    """;
    private static final String RESET_ALL_TODOS_SQL = """
    DELETE FROM todos;
    """;

    private static final String RESET_SEQUENCE_SQL = """
    UPDATE todo_sequence
    SET last_number = 0
    WHERE id = 1;
    """;

    public TodoRepository() throws IOException, SQLException {
        initializeDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public String generateNextId() throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_SEQUENCE_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (!resultSet.next()) {
                throw new SQLException("ID 시퀀스를 찾을 수 없습니다.");
            }

            int nextNumber = resultSet.getInt("last_number");

            return String.format("e%03d", nextNumber);
        }
    }

    private void initializeDatabase() throws IOException, SQLException {
        Path path = Path.of(DB_PATH);
        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (Connection connection = getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(CREATE_TABLE_SQL);
                statement.executeUpdate(CREATE_SEQUENCE_TABLE_SQL);
                statement.executeUpdate(INITIALIZE_SEQUENCE_SQL);
            }
        }
    }

    public void save(Todo todo) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_TODO_SQL)) {
            statement.setString(1, todo.getId());
            statement.setString(2, todo.getTitle());
            statement.setInt(3, todo.isCompleted() ? 1 : 0);
            statement.setString(4, todo.getCreatedAt().toString());
            statement.setString(5,
                    todo.getDueDate() == null ? null : todo.getDueDate().toString());
            statement.setString(6, todo.getPriority().name());
            statement.setString(7, todo.getDescription());
            statement.setInt(8, todo.isHidden() ? 1 : 0);
            statement.executeUpdate();
        }
    }

    public Todo findById(String id) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_TODO_BY_ID_SQL)) {
            statement.setString(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                String todoId = resultSet.getString("id");
                String title = resultSet.getString("title");
                boolean completed = resultSet.getInt("completed") == 1;

                LocalDateTime createdAt = LocalDateTime.parse(
                        resultSet.getString("created_at")
                );
                String dueDateValue = resultSet.getString("due_date");

                LocalDate dueDate = dueDateValue == null
                        ? null
                        : LocalDate.parse(dueDateValue);

                Priority priority = Priority.valueOf(
                        resultSet.getString("priority")
                );
                String description = resultSet.getString("description");

                boolean hidden = resultSet.getInt("hidden") == 1;
                return new Todo(
                        todoId,
                        title,
                        completed,
                        createdAt,
                        dueDate,
                        priority,
                        description,
                        hidden
                );
            }
        }
    }

    public List<Todo> findAll() throws SQLException {
        List<Todo> todos = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_TODOS_SQL)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String todoId = resultSet.getString("id");
                    String title = resultSet.getString("title");
                    boolean completed = resultSet.getInt("completed") == 1;

                    LocalDateTime createdAt = LocalDateTime.parse(
                            resultSet.getString("created_at")
                    );
                    String dueDateValue = resultSet.getString("due_date");

                    LocalDate dueDate = dueDateValue == null
                            ? null
                            : LocalDate.parse(dueDateValue);

                    Priority priority = Priority.valueOf(
                            resultSet.getString("priority")
                    );
                    String description = resultSet.getString("description");

                    boolean hidden = resultSet.getInt("hidden") == 1;
                    todos.add(new Todo(
                            todoId,
                            title,
                            completed,
                            createdAt,
                            dueDate,
                            priority,
                            description,
                            hidden
                    ));
                }
            }
        }
        return todos;
    }

    public void update(Todo todo) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_TODO_SQL)) {

            statement.setString(1, todo.getTitle());
            statement.setInt(2, todo.isCompleted() ? 1 : 0);
            statement.setString(3,
                    todo.getDueDate() == null ? null : todo.getDueDate().toString());
            statement.setString(4, todo.getPriority().name());
            statement.setString(5, todo.getDescription());
            statement.setInt(6, todo.isHidden() ? 1 : 0);
            statement.setString(7, todo.getId());

            statement.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_TODO_SQL)) {

            statement.setString(1, id);

            statement.executeUpdate();
        }
    }

    public void resetAll() throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(RESET_ALL_TODOS_SQL);
                    statement.executeUpdate(RESET_SEQUENCE_SQL);
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}