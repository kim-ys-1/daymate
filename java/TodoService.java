import java.time.LocalDate;
import java.util.List;

public class TodoService {
    private final TodoList todoList = new TodoList();

    public Todo addTodo(String title, Priority priority, LocalDate dueDate, String description) {
        return todoList.add(title, priority, dueDate, description);
    }

    public List<Todo> getAllTodos() {
        return todoList.getAll();
    }

    public Todo findTodoById(String id) {
        return todoList.findById(id);
    }

    public boolean updateTitle(String id, String title) {
        return todoList.updateTitle(id, title);
    }

    public boolean updatePriority(String id, Priority priority) {
        return todoList.updatePriority(id, priority);
    }

    public boolean updateDueDate(String id, LocalDate dueDate) {
        return todoList.updateDueDate(id, dueDate);
    }

    public boolean updateDescription(String id, String description) {
        return todoList.updateDescription(id, description);
    }

    public boolean toggleTodo(String id) {
        Todo t = findTodoById(id);
        if (t == null) {
            return false;
        }
        return todoList.updateCompleted(id, !t.isCompleted());
    }

    public boolean deleteTodo(String id) {
        return todoList.remove(id);
    }

    public boolean hideTodo(String id) {
        return todoList.updateHidden(id, true);
    }

    public boolean restoreTodo(String id) {
        return todoList.updateHidden(id, false);
    }

    public int getCompletedCount() {
        return todoList.getCompletedCount();
    }

    public int getInProgressCount() {
        return todoList.getInProgressCount();
    }

    public int getTotalCount() {
        return todoList.getTotalCount();
    }
}
