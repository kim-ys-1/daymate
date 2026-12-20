// ========== 요소 ==========

const todoList = document.getElementById('todo-list');
const totalCount = document.getElementById('total-count');
const completedCount = document.getElementById('completed-count');
const emptyState = document.getElementById('empty-state');
const emptyTitle = document.getElementById('empty-title');
const emptyMessage = document.getElementById('empty-message');
const emptyAddButton = document.getElementById('empty-add-button');
const addTodoButton = document.getElementById('add-todo-button');
const todoForm = document.getElementById('todo-form');
const searchButton = document.getElementById('search-button');
const searchForm = document.getElementById('search-form');
const searchInput = document.getElementById('search-input');
const searchPriority = document.getElementById('search-priority');
const filterButtons = document.querySelectorAll('.filter-button');
const settingsButton = document.getElementById('settings-button');
const settingsMenu = document.getElementById('settings-menu');
const hiddenButton = document.getElementById('hidden-button');
const greetingTitle = document.getElementById('greeting-title');
const greetingMessage = document.getElementById('greeting-message');

// ========== 데이터 ==========

let todos = [
    { id: 'e001', title: 'Java Script', completed: false, createdAt: '2026-12-16T00:00:00', dueDate: '2026-12-20', priority: 'HIGH', description: 'Learn JavaScript basics and advanced concepts.', hidden: false },
    { id: 'e002', title: 'Java', completed: true, createdAt: '2026-11-04T22:32:00', dueDate: null, priority: 'MEDIUM', description: 'Learn Java for object-oriented programming.', hidden: false },
    { id: 'e003', title: 'Node.js', completed: false, createdAt: '2026-12-16T00:00:00', dueDate: '2026-12-21', priority: 'LOW', description: 'Learn Node.js for server-side development.', hidden: false },
    { id: 'e004', title: 'Express.js', completed: false, createdAt: '2026-12-16T00:00:00', dueDate: '2026-12-19', priority: 'MEDIUM', description: 'Learn Express.js for building web applications.', hidden: false },
    { id: 'e005', title: 'linux', completed: true, createdAt: '2026-11-23T11:12:00', dueDate: '2026-12-15', priority: 'HIGH', description: 'Learn Linux for system administration.', hidden: true },
];

// ========== 상태 ==========

let currentFilter = 'all';
let searchKeyword = '';
let priorityFilter = 'ALL';
let defaultPriority = 'LOW';

// ========== 함수 ==========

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

function getDueState(diff) {
   if (diff < 0) { return "overdue"; }
   else if (diff === 0) { return "today"; }
   else if (diff === 1) { return "tomorrow"; }
   else { return null; }
   // 나머지 경우를 이어서 쓰세요: 0 이면 "today", 1 이면 "tomorrow", 그 외는 null
}

function getDueLabel(diff) {
   // 지남: `${____}일 지남`, 오늘: "오늘", 내일: "내일"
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

function createTodoItem(todo) {
    const li = document.createElement('li');
    li.className = 'todo-item';
    li.dataset.id = todo.id;
    li.dataset.priority = todo.priority;
    let dueDateHtml;
    if (todo.dueDate) {
        dueDateHtml = `<time datetime="${todo.dueDate}" class="todo-due-date">📅 ${calendarFormat(todo.dueDate)}</time>`;
    } else {
        dueDateHtml = '<span class="todo-due-date">📅 마감일 없음</span>';
    }
    li.innerHTML = `
   <input type="checkbox" class="todo-checkbox" id="todo-check-${todo.id}" ${todo.completed ? "checked" : ""}>
   <label for="todo-check-${todo.id}" class="todo-title"></label>
   ${dueDateHtml}
   <span class="todo-priority-badge">${todo.priority}</span>
   <div class="todo-detail">
      <p></p>
      <small class="todo-created-at"></small>
      <button type="button" class="edit-button">✏️ 수정</button>
      <button type="button" class="delete-button">🗑️ 삭제</button>
      <button type="button" class="hide-button">🙈 숨김</button>
   </div>
`;
    li.querySelector(".todo-title").textContent = todo.title;
    if (todo.dueDate !== "" && todo.completed === false) {
        const diff = getDayDiff(todo.dueDate, getTodayString());
        if (getDueState(diff) !== null) {
            li.dataset.dueState = getDueState(diff);
            li.querySelector('.todo-due-date').textContent = `📅 ${getDueLabel(diff)}`;
        }
    }
    li.querySelector(".todo-detail p").textContent = todo.description || "";
    li.querySelector(".todo-created-at").textContent = `생성일: ${calendarFormat(todo.createdAt)}`;
    return li;
}

function renderTodos() {
   todoList.innerHTML = "";
   const visibleTodos = todos.filter((todo) => {
      return (
         (currentFilter === 'all' || todo.completed === (currentFilter === 'completed')) &&
         (searchKeyword === '' || todo.title.includes(searchKeyword)) &&
         (priorityFilter === 'ALL' || todo.priority === priorityFilter) &&
         !todo.hidden
      );
   });
   visibleTodos.forEach((todo) => {
      todoList.append(createTodoItem(todo));
   });
}

function updateSummary() {
   totalCount.textContent = todos.length;
   completedCount.textContent = todos.filter((todo) => todo.completed).length;
}

function getGreetingTitle(hour) {
   if (hour < 5) {
      return "아직 주무시지 않으세요?";     // 0~4시
   } else if (hour < 12) {
      return "좋은 아침입니다!";     // 5~11시
   } else if (hour < 18) {
      return "좋은 오후입니다!";     // 12~17시
   } else {
      return "좋은 저녁입니다!";     // 18~23시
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
   const visibleTodos = todos.filter((todo) => !todo.hidden);          // 숨기지 않은 항목
   const remainingCount = visibleTodos.filter((todo) => !todo.completed).length;   // 그중 미완료

   greetingTitle.textContent = getGreetingTitle(now.getHours());
   greetingMessage.textContent = getGreetingMessage(now.getDay(), remainingCount, visibleTodos.length);
}

// ========== 렌더링 ==========

function renderAll() {
   renderTodos();
   updateSummary();
   updateGreeting();
}

// ========== 초기 렌더링 ==========

renderAll();

