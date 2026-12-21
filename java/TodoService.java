import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TodoService {
    private final TodoRepository todoRepository;

    public TodoService() throws IOException, SQLException {
        this.todoRepository = new TodoRepository();
    }

    public Todo addTodo(String title, Priority priority, LocalDate dueDate, String description) throws SQLException {
        String id = todoRepository.generateNextId();

        Todo todo = new Todo(id, title, priority, dueDate, description);

        todoRepository.save(todo);

        return todo;
    }

    public List<Todo> getAllTodos() throws SQLException {
        return todoRepository.findAll();
    }

    public Todo findTodoById(String id) throws SQLException {
        return todoRepository.findById(id);
    }


    public void updateTitle(String id, String title) throws SQLException {
        Todo todo = todoRepository.findById(id);
        todo.setTitle(title);
        todoRepository.update(todo);
    }

    public void updatePriority(String id, Priority priority) throws SQLException {
        Todo todo = todoRepository.findById(id);
        todo.setPriority(priority);
        todoRepository.update(todo);
    }

    public void updateDueDate(String id, LocalDate dueDate) throws SQLException {
        Todo todo = todoRepository.findById(id);
        todo.setDueDate(dueDate);
        todoRepository.update(todo);
    }

    public void updateDescription(String id, String description) throws SQLException {
        Todo todo = todoRepository.findById(id);
        todo.setDescription(description);
        todoRepository.update(todo);
    }

    public boolean toggleTodo(String id) throws SQLException {
        Todo todo = todoRepository.findById(id);

        if (todo == null) {
            return false;
        }

        todo.setCompleted(!todo.isCompleted());
        todoRepository.update(todo);

        return true;
    }

    public boolean deleteTodo(String id) throws SQLException {
        Todo todo = todoRepository.findById(id);

        if (todo == null) {
            return false;
        }

        todoRepository.delete(id);

        return true;
    }

    public boolean hideTodo(String id) throws SQLException {
        Todo todo = todoRepository.findById(id);

        if (todo == null) {
            return false;
        }

        todo.setHidden(true);
        todoRepository.update(todo);

        return true;
    }

    public boolean restoreTodo(String id) throws SQLException {
        Todo todo = todoRepository.findById(id);

        if (todo == null) {
            return false;
        }

        todo.setHidden(false);
        todoRepository.update(todo);

        return true;
    }

    public void resetAllTodos() throws SQLException {
        todoRepository.resetAll();
    }
}
