import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

class TodoList {
    private final List<Todo> todoList = new ArrayList<>();

    public Todo add(String title, Priority priority, LocalDate dueDate, String description) {
        Todo todo = new Todo(title, priority, dueDate, description);
        todoList.add(todo);
        return todo;
    }

    public Todo findById(String id) {
        if (id == null) {
            return null;
        }

        for (Todo t : todoList) {
            if (id.equals(t.getId()))
                return t;
        }

        return null;
    }

    public List<Todo> getAll() {
        return new ArrayList<>(todoList);
    }

    public boolean updateTitle(String id, String newTitle) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setTitle(newTitle);
        return true;
    }

    public boolean updateCompleted(String id, boolean completed) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setCompleted(completed);
        return true;
    }

    public boolean updatePriority(String id, Priority priority) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setPriority(priority);
        return true;
    }

    public boolean updateDueDate(String id, LocalDate dueDate) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setDueDate(dueDate);
        return true;
    }

    public boolean updateDescription(String id, String description) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setDescription(description);
        return true;
    }

    public boolean updateHidden(String id, boolean hidden) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        t.setHidden(hidden);
        return true;
    }

    public boolean remove(String id) {
        Todo t = findById(id);
        if (t == null) {
            return false;
        }
        todoList.remove(t);
        return true;
    }

    public int size() {
        return todoList.size();
    }

    public boolean isEmpty() {
        return todoList.isEmpty();
    }

    public int getCompletedCount() {
        int completed = 0;
        for (Todo t : todoList) {
            if (t.isCompleted()) {
                ++completed;
            }
        }
        return completed;
    }

    public int getInProgressCount() {
        int inProgress = 0;
        for (Todo t : todoList) {
            if (!t.isCompleted()) {
                ++inProgress;
            }
        }
        return inProgress;
    }

    public int getTotalCount() {
        return size();
    }

}
