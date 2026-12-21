// ========== 요소 ==========

const todoList = document.getElementById("todo-list");
const totalCount = document.getElementById("total-count");
const completedCount = document.getElementById("completed-count");
const emptyState = document.getElementById("empty-state");
const emptyTitle = document.getElementById("empty-title");
const emptyMessage = document.getElementById("empty-message");
const emptyAddButton = document.getElementById("empty-add-button");
const addTodoButton = document.getElementById("add-todo-button");
const todoForm = document.getElementById("todo-form");
const searchButton = document.getElementById("search-button");
const searchForm = document.getElementById("search-form");
const searchInput = document.getElementById("search-input");
const searchPriority = document.getElementById("search-priority");
const filterButtons = document.querySelectorAll(".filter-button");
const settingsButton = document.getElementById("settings-button");
const settingsMenu = document.getElementById("settings-menu");
const defaultPrioritySelect = document.getElementById("default-priority");
const resetButton = document.getElementById("reset-button");
const hiddenButton = document.getElementById("hidden-button");
const greetingTitle = document.getElementById("greeting-title");
const greetingMessage = document.getElementById("greeting-message");
const todoTitleInput = document.getElementById("todo-title");
const todoDueDateInput = document.getElementById("todo-due-date");
const todoPriorityInput = document.getElementById("todo-priority");
const todoDescriptionInput = document.getElementById("todo-description");
const submitTodoButton = document.getElementById("submit-todo-button");
const savedPriority = localStorage.getItem("daymate-default-priority");

// ========== 달력 설정 ==========

const todoDatePicker = flatpickr(todoDueDateInput, {
  locale: flatpickr.l10ns.ko,
  dateFormat: "Y-m-d",
  disableMobile: true,
  allowInput: false,
});

// ========== 데이터 ==========

let todos = [];

// ========== 상태 ==========

let currentFilter = "all";
let searchKeyword = "";
let priorityFilter = "ALL";
let defaultPriority = ["HIGH", "MEDIUM", "LOW"].includes(savedPriority)
  ? savedPriority
  : "LOW";
let editingTodoId = null;
let isSubmitting = false;
let todosLoaded = false;

const busyTodoIds = new Set();

// ========== 날짜 및 데이터 함수 ==========

function calendarFormat(dateString) {
  const textdate = dateString.split("T");
  const dateParts = textdate[0].split("-");
  const month = Number(dateParts[1]);
  const day = Number(dateParts[2]);

  return `${month}월 ${day}일`;
}

function dateToDayNumber(dateString) {
  const parts = dateString.split("T")[0].split("-");
  const year = Number(parts[0]);
  const month = Number(parts[1]);
  const day = Number(parts[2]);

  return Date.UTC(year, month - 1, day) / 86400000;
}

function getTodayString() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");

  return `${now.getFullYear()}-${month}-${day}`;
}

function getDayDiff(dueString, baseString) {
  return dateToDayNumber(dueString) - dateToDayNumber(baseString);
}

function isValidDateString(value) {
  if (typeof value !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return false;
  }

  const date = new Date(`${value}T00:00:00Z`);

  return (
    !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value
  );
}

function isValidTodo(todo) {
  return (
    todo !== null &&
    typeof todo === "object" &&
    !Array.isArray(todo) &&
    typeof todo.id === "string" &&
    todo.id.trim() !== "" &&
    typeof todo.title === "string" &&
    todo.title.trim() !== "" &&
    typeof todo.completed === "boolean" &&
    typeof todo.hidden === "boolean" &&
    ["HIGH", "MEDIUM", "LOW"].includes(todo.priority) &&
    typeof todo.createdAt === "string" &&
    !Number.isNaN(Date.parse(todo.createdAt)) &&
    (todo.dueDate === null || isValidDateString(todo.dueDate)) &&
    (todo.description === null || typeof todo.description === "string")
  );
}

function isValidTodoList(todoList) {
  if (!Array.isArray(todoList) || !todoList.every(isValidTodo)) {
    return false;
  }

  const ids = new Set(todoList.map((todo) => todo.id));

  return ids.size === todoList.length;
}

// ========== API 공통 함수 ==========

async function fetchTodosFromServer() {
  const response = await fetch("/api/todos");

  if (!response.ok) {
    throw new Error("할 일 목록을 불러오지 못했습니다.");
  }

  const loadedTodos = await response.json();

  if (!isValidTodoList(loadedTodos)) {
    throw new Error("할 일 데이터 형식이 올바르지 않습니다.");
  }

  return loadedTodos;
}

async function refreshTodos() {
  todosLoaded = false;

  const loadedTodos = await fetchTodosFromServer();

  todos = loadedTodos;
  todosLoaded = true;

  renderAll();

  return loadedTodos;
}

// ========== 마감일 함수 ==========

function getDueState(diff) {
  if (diff < 0) {
    return "overdue";
  } else if (diff === 0) {
    return "today";
  } else if (diff === 1) {
    return "tomorrow";
  } else {
    return null;
  }
}

function getDueLabel(diff) {
  if (diff < 0) {
    return `${Math.abs(diff)}일 지남`;
  } else if (diff === 0) {
    return "오늘";
  } else if (diff === 1) {
    return "내일";
  } else {
    return null;
  }
}

// ========== 할 일 생성 및 렌더링 ==========

function createTodoItem(todo) {
  const li = document.createElement("li");

  li.className = "todo-item";
  li.dataset.id = todo.id;
  li.dataset.priority = todo.priority;

  li.innerHTML = `
    <input type="checkbox" class="todo-checkbox">
    <label class="todo-title"></label>
    <span class="todo-due-date"></span>
    <span class="todo-priority-badge"></span>
    <div class="todo-detail">
      <p></p>
      <small class="todo-created-at"></small>
      <button type="button" class="edit-button">✏️ 수정</button>
      <button type="button" class="delete-button">🗑️ 삭제</button>
      <button type="button" class="hide-button">숨기기</button>
    </div>
  `;

  const checkbox = li.querySelector(".todo-checkbox");
  const titleElement = li.querySelector(".todo-title");
  const dueElement = li.querySelector(".todo-due-date");
  const priorityElement = li.querySelector(".todo-priority-badge");

  checkbox.id = `todo-check-${todo.id}`;
  checkbox.checked = todo.completed;

  titleElement.htmlFor = checkbox.id;
  titleElement.textContent = todo.title;

  priorityElement.textContent = todo.priority;

  if (todo.dueDate) {
    const timeElement = document.createElement("time");

    timeElement.className = "todo-due-date";
    timeElement.dateTime = todo.dueDate;
    timeElement.title = calendarFormat(todo.dueDate);

    timeElement.textContent = `📅 ${calendarFormat(todo.dueDate)}`;

    if (!todo.completed) {
      const diff = getDayDiff(todo.dueDate, getTodayString());
      const dueState = getDueState(diff);

      if (dueState !== null) {
        timeElement.dataset.dueState = dueState;
        timeElement.textContent = `📅 ${getDueLabel(diff)}`;
      }
    }

    dueElement.replaceWith(timeElement);
  } else {
    dueElement.textContent = "📅 마감일 없음";
  }

  li.querySelector(".todo-detail p").textContent = todo.description || "";

  li.querySelector(".todo-created-at").textContent =
    `생성일: ${calendarFormat(todo.createdAt)}`;

  return li;
}

function renderTodos() {
  todoList.innerHTML = "";

  getVisibleTodos().forEach((todo) => {
    todoList.append(createTodoItem(todo));
  });
}

function getVisibleTodos() {
  const visibleTodos = todos.filter((todo) => {
    return (
      !todo.hidden &&
      (currentFilter === "all" ||
        todo.completed === (currentFilter === "completed")) &&
      (searchKeyword.toLowerCase() === "" ||
        todo.title.toLowerCase().includes(searchKeyword.toLowerCase())) &&
      (priorityFilter === "ALL" || todo.priority === priorityFilter)
    );
  });

  visibleTodos.sort((a, b) => Number(a.completed) - Number(b.completed));

  return visibleTodos;
}

// ========== 요약 정보 ==========

function updateSummary() {
  totalCount.textContent = todos.length;

  completedCount.textContent = todos.filter((todo) => todo.completed).length;
}

// ========== 인사말 ==========

function getGreetingTitle(hour) {
  if (hour < 5) {
    return "아직 주무시지 않으세요?";
  } else if (hour < 12) {
    return "좋은 아침입니다!";
  } else if (hour < 18) {
    return "좋은 오후입니다!";
  } else {
    return "좋은 저녁입니다!";
  }
}

function getGreetingMessage(dayIndex, remainingCount, visibleCount) {
  const dayNames = ["일", "월", "화", "수", "목", "금", "토"];
  const dayName = dayNames[dayIndex];

  if (visibleCount === 0) {
    return "할 일이 없습니다. 새로운 할 일을 추가해 볼까요?";
  } else if (remainingCount === 0) {
    return `${dayName}요일, 모든 할 일을 완료했습니다!`;
  } else {
    return `${dayName}요일이에요. 남은 할 일이 ${remainingCount}개 있어요.`;
  }
}

function updateGreeting() {
  const now = new Date();

  const visibleTodos = todos.filter((todo) => !todo.hidden);

  const remainingCount = visibleTodos.filter((todo) => !todo.completed).length;

  greetingTitle.textContent = getGreetingTitle(now.getHours());

  greetingMessage.textContent = getGreetingMessage(
    now.getDay(),
    remainingCount,
    visibleTodos.length,
  );
}

// ========== 등록 및 수정 폼 ==========

function openTodoForm() {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  editingTodoId = null;

  todoForm.reset();
  todoDatePicker.clear();

  todoPriorityInput.value = defaultPriority;
  submitTodoButton.textContent = "✔️ 추가";
  settingsMenu.hidden = true;

  todoForm.hidden = false;
  todoTitleInput.focus();
}

function openEditTodoForm(todo) {
  if (isSubmitting || !todosLoaded || busyTodoIds.has(todo.id)) {
    return;
  }

  editingTodoId = todo.id;

  todoTitleInput.value = todo.title;

  if (todo.dueDate) {
    todoDatePicker.setDate(todo.dueDate, false, "Y-m-d");
  } else {
    todoDatePicker.clear();
  }

  todoPriorityInput.value = todo.priority;
  todoDescriptionInput.value = todo.description || "";

  submitTodoButton.textContent = "✔️ 수정";
  settingsMenu.hidden = true;

  todoForm.hidden = false;
  todoForm.scrollIntoView({
    behavior: "smooth",
    block: "nearest",
  });

  todoTitleInput.focus();
}

function closeTodoForm() {
  todoForm.hidden = true;

  editingTodoId = null;
  todoForm.reset();
  todoDatePicker.clear();

  todoPriorityInput.value = defaultPriority;
  submitTodoButton.textContent = "✔️ 추가";
}

function finishAddTodo(newId) {
  closeTodoForm();

  searchKeyword = "";
  searchInput.value = "";

  currentFilter = "all";
  priorityFilter = "ALL";
  searchPriority.value = "ALL";

  searchForm.hidden = true;

  renderAll();

  const newLi = Array.from(todoList.children).find(
    (item) => item.dataset.id === newId,
  );

  if (newLi) {
    newLi.classList.add("is-new");

    setTimeout(() => {
      newLi.classList.remove("is-new");
    }, 1600);

    newLi.scrollIntoView({
      behavior: "smooth",
      block: "nearest",
    });
  }

  addTodoButton.focus();
}

// ========== 검색 폼 ==========

function openSearchForm() {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  searchForm.hidden = false;
  searchInput.focus();
}

function closeSearchForm() {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  searchForm.hidden = true;
  searchKeyword = "";
  searchInput.value = "";

  renderAll();
}

// ========== 화면 갱신 함수 ==========

function updateFilterButtons() {
  filterButtons.forEach((button) => {
    const isActive = button.dataset.filter === currentFilter;

    button.classList.toggle("is-active", isActive);
    button.setAttribute("aria-pressed", String(isActive));
  });
}

function updateEmptyState() {
  const shownCount = getVisibleTodos().length;

  const unhiddenCount = todos.filter((todo) => !todo.hidden).length;

  if (shownCount > 0) {
    emptyState.hidden = true;
    return;
  }

  emptyState.hidden = false;

  if (todos.length === 0) {
    emptyTitle.textContent = "할 일이 없습니다.";
    emptyMessage.textContent = "새로운 할 일을 추가해 보세요.";
    emptyAddButton.hidden = false;
  } else if (unhiddenCount === 0) {
    emptyTitle.textContent = "숨김 처리된 항목만 존재합니다.";
    emptyMessage.textContent = "숨김 처리된 항목은 목록에 표시되지 않습니다.";

    emptyAddButton.hidden = true;
  } else {
    emptyTitle.textContent = "검색 결과가 없습니다.";
    emptyMessage.textContent = "검색어나 필터를 변경해 보세요.";

    emptyAddButton.hidden = true;
  }
}

function updateHiddenButton() {
  const hasHidden = todos.some((todo) => todo.hidden);

  hiddenButton.hidden = !hasHidden;
  hiddenButton.innerHTML = '<i data-lucide="eye-off"></i>';
  hiddenButton.setAttribute("aria-label", "숨김 처리된 할 일 복원");
}

function renderAll() {
  renderTodos();
  updateSummary();
  updateGreeting();
  updateFilterButtons();
  updateEmptyState();
  updateHiddenButton();

  if (window.lucide) {
    window.lucide.createIcons();
  }
}

// ========== 초기 데이터 조회 ==========

async function loadTodos() {
  todosLoaded = false;

  try {
    await refreshTodos();
  } catch (error) {
    console.error("할 일 목록 조회 실패:", error);

    todos = [];
    todosLoaded = false;

    emptyState.hidden = false;
    emptyTitle.textContent = "목록을 불러오지 못했습니다.";
    emptyMessage.textContent =
      "서버 연결을 확인한 뒤 페이지를 새로고침해 주세요.";

    emptyAddButton.hidden = true;

    totalCount.textContent = "—";
    completedCount.textContent = "—";

    hiddenButton.hidden = true;

    greetingMessage.textContent = "할 일 목록을 불러온 후 이용할 수 있습니다.";
  }
}

// ========== 검색 및 설정 이벤트 ==========

settingsButton.addEventListener("click", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  settingsMenu.hidden = !settingsMenu.hidden;
});

document.addEventListener("click", (event) => {
  if (isSubmitting) {
    return;
  }

  const settingsWrap = settingsButton.closest(".settings-wrap");

  if (!settingsWrap.contains(event.target)) {
    settingsMenu.hidden = true;
  }
});

defaultPrioritySelect.addEventListener("change", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  const selectedPriority = defaultPrioritySelect.value;

  if (!["HIGH", "MEDIUM", "LOW"].includes(selectedPriority)) {
    defaultPrioritySelect.value = defaultPriority;
    return;
  }

  defaultPriority = selectedPriority;

  localStorage.setItem("daymate-default-priority", defaultPriority);
});

resetButton.addEventListener("click", async () => {
  if (isSubmitting || !todosLoaded || busyTodoIds.size > 0) {
    return;
  }

  const confirmed = window.confirm(
    "모든 할 일 데이터가 삭제됩니다.\n이 작업은 되돌릴 수 없습니다.\n정말 초기화하시겠습니까?",
  );

  if (!confirmed) {
    return;
  }

  isSubmitting = true;
  resetButton.disabled = true;

  try {
    const response = await fetch("/api/todos", {
      method: "DELETE",
    });

    if (!response.ok) {
      const errorData = await response.json().catch(() => null);

      throw new Error(
        errorData?.message || "전체 데이터를 초기화하지 못했습니다.",
      );
    }

    // 할 일 데이터 초기화
    todos = [];

    // 등록 및 검색 상태 초기화
    closeTodoForm();

    searchKeyword = "";
    searchInput.value = "";
    searchForm.hidden = true;

    currentFilter = "all";
    priorityFilter = "ALL";
    searchPriority.value = "ALL";

    // 설정 메뉴 닫기
    settingsMenu.hidden = true;

    // 화면 갱신
    renderAll();

    alert("모든 할 일 데이터가 초기화되었습니다.");
  } catch (error) {
    console.error("전체 데이터 초기화 실패:", error);

    try {
      await refreshTodos();

      alert(
        "초기화 요청 처리 중 문제가 발생했습니다. 최신 목록을 다시 불러왔습니다.",
      );
    } catch (reloadError) {
      console.error("목록 재조회 실패:", reloadError);

      todosLoaded = false;

      alert("초기화 결과를 확인하지 못했습니다. 페이지를 새로고침해 주세요.");
    }
  } finally {
    isSubmitting = false;
    resetButton.disabled = false;
  }
});

// ========== 완료 상태 변경 ==========

todoList.addEventListener("change", async (event) => {
  const checkbox = event.target;

  if (!checkbox.matches("input[type='checkbox']")) {
    return;
  }

  const li = checkbox.closest("li");

  if (!li) {
    return;
  }

  const id = li.dataset.id;
  const todo = todos.find((item) => item.id === id);

  if (!todo) {
    return;
  }

  if (
    !todosLoaded ||
    isSubmitting ||
    editingTodoId === id ||
    busyTodoIds.has(id)
  ) {
    checkbox.checked = todo.completed;
    return;
  }

  const previousCompleted = todo.completed;
  const requestedCompleted = checkbox.checked;

  busyTodoIds.add(id);
  checkbox.disabled = true;

  try {
    const response = await fetch(`/api/todos/${id}/toggle`, {
      method: "PATCH",
    });

    if (!response.ok) {
      const errorData = await response.json().catch(() => null);

      throw new Error(errorData?.message || "완료 상태를 변경하지 못했습니다.");
    }

    const updatedTodo = await response.json();

    if (
      !isValidTodo(updatedTodo) ||
      updatedTodo.id !== id ||
      updatedTodo.completed !== requestedCompleted
    ) {
      throw new Error("완료 상태 변경 응답이 올바르지 않습니다.");
    }

    const index = todos.findIndex((item) => item.id === id);

    if (index === -1) {
      throw new Error("변경할 할 일을 찾을 수 없습니다.");
    }

    todos[index] = updatedTodo;

    renderAll();
  } catch (error) {
    console.error("완료 상태 변경 실패:", error);

    try {
      await refreshTodos();

      alert(
        "완료 상태 변경 요청 처리 중 문제가 발생해 최신 목록을 다시 불러왔습니다.",
      );
    } catch (reloadError) {
      console.error("목록 재조회 실패:", reloadError);

      checkbox.checked = previousCompleted;

      alert("완료 상태를 확인하지 못했습니다. 페이지를 새로고침해 주세요.");
    }
  } finally {
    busyTodoIds.delete(id);
    checkbox.disabled = false;
  }
});

// ========== 등록 버튼 이벤트 ==========

emptyAddButton.addEventListener("click", openTodoForm);

addTodoButton.addEventListener("click", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  if (!todoForm.hidden && editingTodoId !== null) {
    const ok = window.confirm(
      "수정 중인 내용이 사라집니다. 새 할 일을 등록하시겠습니까?",
    );

    if (!ok) {
      return;
    }

    closeTodoForm();
    openTodoForm();

    return;
  }

  if (!todoForm.hidden) {
    closeTodoForm();
  } else {
    openTodoForm();
  }
});

// ========== 등록 및 수정 API ==========

todoForm.addEventListener("submit", async (event) => {
  event.preventDefault();

  if (isSubmitting || !todosLoaded) {
    return;
  }

  const title = todoTitleInput.value.trim();

  if (title === "") {
    todoTitleInput.focus();
    return;
  }

  const todoData = {
    title: title,
    priority: todoPriorityInput.value,
    dueDate: todoDueDateInput.value || null,
    description: todoDescriptionInput.value.trim() || null,
  };

  const targetTodoId = editingTodoId;
  const isEditing = targetTodoId !== null;

  const url = isEditing ? `/api/todos/${targetTodoId}` : "/api/todos";
  const method = isEditing ? "PATCH" : "POST";

  const formControls = todoForm.querySelectorAll(
    "input, select, textarea, button",
  );

  isSubmitting = true;

  formControls.forEach((control) => {
    control.disabled = true;
  });

  let savedOnServer = false;

  try {
    const response = await fetch(url, {
      method: method,
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(todoData),
    });

    const responseData = await response.json().catch(() => null);

    if (!response.ok) {
      throw new Error(
        responseData?.message ||
          (isEditing
            ? "할 일을 수정하지 못했습니다."
            : "할 일을 등록하지 못했습니다."),
      );
    }

    savedOnServer = true;

    const savedTodo = responseData;

    if (!isValidTodo(savedTodo)) {
      throw new Error("서버 응답 형식이 올바르지 않습니다.");
    }

    if (isEditing) {
      if (savedTodo.id !== targetTodoId) {
        throw new Error("수정 결과의 ID가 일치하지 않습니다.");
      }

      const index = todos.findIndex((todo) => todo.id === targetTodoId);

      if (index === -1) {
        throw new Error("수정할 항목을 찾을 수 없습니다.");
      }

      todos[index] = savedTodo;

      closeTodoForm();

      searchKeyword = "";
      searchInput.value = "";

      currentFilter = "all";
      priorityFilter = "ALL";
      searchPriority.value = "ALL";

      searchForm.hidden = true;

      renderAll();
    } else {
      if (todos.some((todo) => todo.id === savedTodo.id)) {
        throw new Error("이미 존재하는 할 일 ID입니다.");
      }

      todos.push(savedTodo);

      finishAddTodo(savedTodo.id);
    }
  } catch (error) {
    console.error(isEditing ? "할 일 수정 실패:" : "할 일 등록 실패:", error);

    if (savedOnServer) {
      try {
        await refreshTodos();

        closeTodoForm();

        alert(
          "저장은 완료됐지만 응답 처리에 문제가 발생해 목록을 다시 불러왔습니다.",
        );
      } catch (reloadError) {
        console.error("목록 재조회 실패:", reloadError);

        todosLoaded = false;

        alert(
          "저장은 완료됐지만 최신 목록을 불러오지 못했습니다. 페이지를 새로고침해 주세요.",
        );
      }

      return;
    }

    alert(error.message);
  } finally {
    isSubmitting = false;

    formControls.forEach((control) => {
      control.disabled = false;
    });
  }
});

// ========== 검색 이벤트 ==========

searchButton.addEventListener("click", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  if (searchForm.hidden) {
    openSearchForm();
  } else {
    closeSearchForm();
  }
});

searchInput.addEventListener("input", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  searchKeyword = searchInput.value.trim();

  renderAll();
});

searchForm.addEventListener("submit", (event) => {
  event.preventDefault();
});

filterButtons.forEach((button) => {
  button.addEventListener("click", () => {
    if (isSubmitting || !todosLoaded) {
      return;
    }

    const selected = button.dataset.filter;

    currentFilter = currentFilter === selected ? "all" : selected;

    renderAll();
  });
});

searchPriority.addEventListener("change", () => {
  if (isSubmitting || !todosLoaded) {
    return;
  }

  priorityFilter = searchPriority.value;

  renderAll();
});

// ========== 숨김 목록 복원 ==========

hiddenButton.addEventListener("click", async () => {
  if (!todosLoaded || isSubmitting || busyTodoIds.size > 0) {
    return;
  }

  const hiddenTodos = todos.filter((todo) => todo.hidden);

  if (hiddenTodos.length === 0) {
    return;
  }

  const confirmed = window.confirm(
    `숨김 처리된 할 일 ${hiddenTodos.length}개를 모두 목록에 다시 표시할까요?`,
  );

  if (!confirmed) {
    return;
  }

  hiddenTodos.forEach((todo) => {
    busyTodoIds.add(todo.id);
  });

  hiddenButton.disabled = true;

  try {
    for (const todo of hiddenTodos) {
      const response = await fetch(`/api/todos/${todo.id}/restore`, {
        method: "PATCH",
      });

      if (!response.ok) {
        const errorData = await response.json().catch(() => null);

        throw new Error(
          errorData?.message || `${todo.title} 복원에 실패했습니다.`,
        );
      }

      const restoredTodo = await response.json();

      if (
        !isValidTodo(restoredTodo) ||
        restoredTodo.id !== todo.id ||
        restoredTodo.hidden !== false
      ) {
        throw new Error(`${todo.title}의 복원 응답이 올바르지 않습니다.`);
      }

      const index = todos.findIndex((item) => item.id === todo.id);

      if (index === -1) {
        throw new Error(`${todo.title}을 목록에서 찾을 수 없습니다.`);
      }

      todos[index] = restoredTodo;
    }

    renderAll();
  } catch (error) {
    console.error("숨김 할 일 복원 실패:", error);

    try {
      await refreshTodos();

      alert("복원 요청 처리 중 문제가 발생해 최신 목록을 다시 불러왔습니다.");
    } catch (reloadError) {
      console.error("할 일 목록 재조회 실패:", reloadError);

      alert("복원 결과를 확인하지 못했습니다. 페이지를 새로고침해 주세요.");
    }
  } finally {
    hiddenTodos.forEach((todo) => {
      busyTodoIds.delete(todo.id);
    });

    hiddenButton.disabled = false;
  }
});

// ========== 수정·숨김·삭제 이벤트 ==========

todoList.addEventListener("click", async (event) => {
  if (!todosLoaded || isSubmitting) {
    return;
  }

  const button = event.target.closest("button");

  if (!button) {
    return;
  }

  const li = button.closest("li");

  if (!li) {
    return;
  }

  const todo = todos.find((item) => item.id === li.dataset.id);

  if (!todo) {
    return;
  }

  // 수정
  if (button.classList.contains("edit-button")) {
    if (busyTodoIds.has(todo.id) || editingTodoId === todo.id) {
      return;
    }

    if (editingTodoId !== null) {
      const confirmed = window.confirm(
        "수정 중인 내용이 사라집니다. 다른 할 일을 수정하시겠습니까?",
      );

      if (!confirmed) {
        return;
      }
    }

    openEditTodoForm(todo);
    return;
  }

  // 숨김
  if (button.classList.contains("hide-button")) {
    if (editingTodoId === todo.id || busyTodoIds.has(todo.id)) {
      return;
    }

    const action = "hide";
    const expectedHidden = true;

    busyTodoIds.add(todo.id);
    button.disabled = true;

    try {
      const response = await fetch(`/api/todos/${todo.id}/${action}`, {
        method: "PATCH",
      });

      if (!response.ok) {
        const errorData = await response.json().catch(() => null);

        throw new Error(errorData?.message || "할 일을 숨기지 못했습니다.");
      }

      const updatedTodo = await response.json();

      if (
        !isValidTodo(updatedTodo) ||
        updatedTodo.id !== todo.id ||
        updatedTodo.hidden !== expectedHidden
      ) {
        throw new Error("숨김 상태 변경 응답이 올바르지 않습니다.");
      }

      const index = todos.findIndex((item) => item.id === todo.id);

      if (index === -1) {
        throw new Error("변경할 할 일을 찾을 수 없습니다.");
      }

      todos[index] = updatedTodo;

      renderAll();
    } catch (error) {
      console.error("숨김 상태 변경 실패:", error);

      try {
        await refreshTodos();

        alert("숨김 요청 처리 중 문제가 발생해 최신 목록을 다시 불러왔습니다.");
      } catch (reloadError) {
        console.error("목록 재조회 실패:", reloadError);

        alert("숨김 결과를 확인하지 못했습니다. 페이지를 새로고침해 주세요.");
      }
    } finally {
      busyTodoIds.delete(todo.id);
      button.disabled = false;
    }

    return;
  }

  // 삭제
  if (button.classList.contains("delete-button")) {
    if (editingTodoId === todo.id || busyTodoIds.has(todo.id)) {
      return;
    }

    const confirmed = window.confirm("정말 삭제하시겠습니까?");

    if (!confirmed) {
      return;
    }

    busyTodoIds.add(todo.id);
    button.disabled = true;

    try {
      const response = await fetch(`/api/todos/${todo.id}`, {
        method: "DELETE",
      });

      if (!response.ok) {
        const errorData = await response.json().catch(() => null);

        throw new Error(errorData?.message || "할 일을 삭제하지 못했습니다.");
      }

      todos = todos.filter((item) => item.id !== todo.id);

      renderAll();
    } catch (error) {
      console.error("할 일 삭제 실패:", error);

      try {
        await refreshTodos();

        alert("삭제 요청 처리 중 문제가 발생해 최신 목록을 다시 불러왔습니다.");
      } catch (reloadError) {
        console.error("목록 재조회 실패:", reloadError);

        alert("삭제 결과를 확인하지 못했습니다. 페이지를 새로고침해 주세요.");
      }
    } finally {
      busyTodoIds.delete(todo.id);
      button.disabled = false;
    }
  }
});

// ========== 초기 렌더링 ==========

todoForm.hidden = true;
searchForm.hidden = true;
settingsMenu.hidden = true;
hiddenButton.hidden = true;

defaultPrioritySelect.value = defaultPriority;

todos = [];
todosLoaded = false;

emptyState.hidden = false;
emptyTitle.textContent = "할 일을 불러오는 중입니다.";
emptyMessage.textContent = "잠시만 기다려 주세요.";
emptyAddButton.hidden = true;

totalCount.textContent = "—";
completedCount.textContent = "—";

greetingMessage.textContent = "할 일 목록을 불러온 후 이용할 수 있습니다.";

loadTodos();
