import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TodoServiceTest {
    @Test
    void testAddTodo() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo("java", Priority.valueOf("HIGH"), LocalDate.parse("2026-12-31"), "");
        assertNotNull(todo);
        assertEquals("java", todo.getTitle());
        assertEquals(1, todoService.getTotalCount());
    }

    @Test
    void testGetAllTodos() {
        // Mission 02
        TodoService todoService = new TodoService();

        Todo todo1 = todoService.addTodo("Study Java", Priority.HIGH, LocalDate.parse("2026-12-25"), "Java practice");
        Todo todo2 = todoService.addTodo("Study HTML", Priority.MEDIUM, LocalDate.parse("2026-12-26"), "HTML practice");
        Todo todo3 = todoService.addTodo("Study CSS", Priority.LOW, LocalDate.parse("2026-12-27"), "CSS practice");

        List<Todo> todos = todoService.getAllTodos();

        assertEquals(3, todos.size());
        assertTrue(todos.contains(todo1));
        assertTrue(todos.contains(todo2));
        assertTrue(todos.contains(todo3));
        assertFalse(todos.isEmpty());
    }

    @Test
    void testFindTodoById() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        Todo foundTodo = todoService.findTodoById(todo.getId());

        assertSame(todo, foundTodo);
        assertNull(todoService.findTodoById("invalid-id"));
        assertNull(todoService.findTodoById(null));
    }

    @Test
    void testUpdateTitle() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        boolean result = todoService.updateTitle(todo.getId(), "Study Spring");

        assertTrue(result);
        assertEquals("Study Spring", todo.getTitle());
        assertFalse(todoService.updateTitle("invalid-id", "Study Python"));
    }

    @Test
    void testUpdatePriority() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.LOW,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        boolean result = todoService.updatePriority(todo.getId(), Priority.HIGH);

        assertTrue(result);
        assertEquals(Priority.HIGH, todo.getPriority());
        assertFalse(todoService.updatePriority("invalid-id", Priority.MEDIUM));
    }

    @Test
    void testUpdateDueDate() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        LocalDate newDueDate = LocalDate.parse("2026-12-31");

        boolean result = todoService.updateDueDate(todo.getId(), newDueDate);

        assertTrue(result);
        assertEquals(newDueDate, todo.getDueDate());

        assertFalse(todoService.updateDueDate("invalid-id", newDueDate));

        boolean clearResult = todoService.updateDueDate(todo.getId(), null);

        assertTrue(clearResult);
        assertNull(todo.getDueDate());
    }

    @Test
    void testUpdateDescription() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        String newDescription = "Spring Boot practice";

        boolean result = todoService.updateDescription(todo.getId(), newDescription);

        assertTrue(result);
        assertEquals(newDescription, todo.getDescription());

        assertFalse(todoService.updateDescription("invalid-id", newDescription));

        boolean clearResult = todoService.updateDescription(todo.getId(), null);

        assertTrue(clearResult);
        assertNull(todo.getDescription());
    }

    @Test
    void testToggleTodo() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        assertFalse(todo.isCompleted());

        boolean firstResult = todoService.toggleTodo(todo.getId());

        assertTrue(firstResult);
        assertTrue(todo.isCompleted());

        boolean secondResult = todoService.toggleTodo(todo.getId());

        assertTrue(secondResult);
        assertFalse(todo.isCompleted());

        assertFalse(todoService.toggleTodo("invalid-id"));
    }

    @Test
    void testDeleteTodo() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        boolean result = todoService.deleteTodo(todo.getId());

        assertTrue(result);
        assertEquals(0, todoService.getTotalCount());
        assertNull(todoService.findTodoById(todo.getId()));

        assertFalse(todoService.deleteTodo(todo.getId()));
        assertFalse(todoService.deleteTodo("invalid-id"));
    }

    @Test
    void testHideAndRestoreTodo() {
        TodoService todoService = new TodoService();

        Todo todo = todoService.addTodo(
                "Study Java",
                Priority.HIGH,
                LocalDate.parse("2026-12-25"),
                "Java practice"
        );

        assertFalse(todo.isHidden());

        boolean hideResult = todoService.hideTodo(todo.getId());

        assertTrue(hideResult);
        assertTrue(todo.isHidden());

        boolean restoreResult = todoService.restoreTodo(todo.getId());

        assertTrue(restoreResult);
        assertFalse(todo.isHidden());

        assertFalse(todoService.hideTodo("invalid-id"));
        assertFalse(todoService.restoreTodo("invalid-id"));
    }

    @Test
    void testTodoCounts() {
        TodoService todoService = new TodoService();

        Todo todo1 = todoService.addTodo(
                "Study Java", Priority.HIGH,
                LocalDate.parse("2026-12-25"), "Java practice"
        );

        Todo todo2 = todoService.addTodo(
                "Study HTML", Priority.MEDIUM,
                LocalDate.parse("2026-12-26"), "HTML practice"
        );

        Todo todo3 = todoService.addTodo(
                "Study CSS", Priority.LOW,
                LocalDate.parse("2026-12-27"), "CSS practice"
        );

        todoService.toggleTodo(todo1.getId());
        todoService.toggleTodo(todo2.getId());

        assertEquals(2, todoService.getCompletedCount());
        assertEquals(1, todoService.getInProgressCount());
        assertEquals(3, todoService.getTotalCount());
    }

    @Test
    void testTodoConstructorException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Todo(null, Priority.HIGH, null, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Todo("", Priority.HIGH, null, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Todo("   ", Priority.HIGH, null, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Todo("Study Java", null, null, null)
        );
    }

    @Test
    void testSetTitleException() {
        Todo todo = new Todo(
                "Study Java",
                Priority.HIGH,
                null,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setTitle(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setTitle("")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setTitle("   ")
        );
    }

    @Test
    void testSetPriorityException() {
        Todo todo = new Todo(
                "Study Java",
                Priority.HIGH,
                null,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setPriority(null)
        );
    }

    @Test
    void testDataUnchangedAfterException() {
        Todo todo = new Todo(
                "Study Java",
                Priority.HIGH,
                null,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setTitle("")
        );

        assertEquals("Study Java", todo.getTitle());

        assertThrows(
                IllegalArgumentException.class,
                () -> todo.setPriority(null)
        );

        assertEquals(Priority.HIGH, todo.getPriority());
    }

}