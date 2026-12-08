import { Chess } from './chess.js';
import { renderBoard as drawBoard } from './board.js';

const POINTS = { 'Легкая': 10, 'Средняя': 20, 'Сложная': 30 };

let me = null;
let lessons = [];
let allExercises = [];
let solved = new Set();
let rating = 0;
let movesCache = null;

let list = [];
let exercise = null;
let game = null;
let flipped = false;
let selected = null;
let targets = [];
let finished = false;
let busy = false;
let lastArrow = null;

function plain(move) {
    return move.replace(/[+#!?\s]/g, '');
}

function currentList() {
    const value = document.getElementById('lessonFilter').value;
    const items = value === '' ? allExercises : allExercises.filter(function (e) {
        return String(e.lesson.id) === value;
    });
    return items.slice().sort(function (a, b) { return a.id - b.id; });
}

function renderStats() {
    document.getElementById('stats').innerHTML =
        '<div class="stat"><span>' + esc(me.username) + '</span>игрок</div>' +
        '<div class="stat"><span>' + esc(rating) + '</span>рейтинг</div>' +
        '<div class="stat"><span>' + solved.size + ' / ' + allExercises.length + '</span>задач решено</div>';
}

function renderGrid() {
    const grid = document.getElementById('taskGrid');
    if (list.length === 0) {
        grid.innerHTML = '<p class="empty">В этом уроке пока нет задач</p>';
        return;
    }
    grid.innerHTML = list.map(function (e, index) {
        let cls = 'task-chip';
        if (solved.has(e.id)) {
            cls += ' solved';
        }
        if (exercise && exercise.id === e.id) {
            cls += ' current';
        }
        return '<button class="' + cls + '" data-id="' + esc(e.id) + '" title="' + esc(e.exerciseName) + '">' +
            (index + 1) + '</button>';
    }).join('');
}

function renderBoard() {
    drawBoard(document.getElementById('board'), game, {
        flipped: flipped,
        selected: selected,
        targets: targets,
        arrows: lastArrow ? [lastArrow] : []
    });
}

function showResult(text, good) {
    const box = document.getElementById('result');
    box.textContent = text;
    box.className = 'result ' + (good ? 'ok' : 'bad');
    box.hidden = false;
}

function showNote(text) {
    const box = document.getElementById('note');
    box.textContent = text;
    box.hidden = text === '';
}

async function explanationFor(san) {
    try {
        if (movesCache === null) {
            movesCache = await api('GET', '/api/moves');
        }
    } catch (err) {
        return '';
    }
    const found = movesCache.find(function (m) {
        return m.position.id === exercise.position.id && plain(m.moveNotation) === plain(san);
    });
    return found ? found.explanation : '';
}

function nextTask() {
    if (list.length === 0) {
        return null;
    }
    const start = list.findIndex(function (e) { return exercise && e.id === exercise.id; });
    for (let step = 1; step <= list.length; step++) {
        const candidate = list[(start + step + list.length) % list.length];
        if (!solved.has(candidate.id) && (!exercise || candidate.id !== exercise.id)) {
            return candidate;
        }
    }
    return list[(start + 1) % list.length];
}

function showNext() {
    const box = document.getElementById('nextBox');
    const pending = list.filter(function (e) { return !solved.has(e.id); });
    if (pending.length === 0) {
        box.innerHTML = '<p class="meta">Все задачи в этом наборе решены. Выберите другой урок или повторите любую задачу.</p>';
        return;
    }
    box.innerHTML = '<button class="btn regbtn altbtn" id="nextBtn">Следующая задача →</button>';
    document.getElementById('nextBtn').addEventListener('click', function () {
        loadTask(nextTask());
    });
}

async function submitMove(san) {
    try {
        const result = await api('POST', '/api/practice/exercises/' + exercise.id + '/check', { move: san });
        showResult(result.message, result.correct);
        if (result.correct) {
            solved.add(exercise.id);
            rating = result.rating;
            renderStats();
            renderGrid();
        }
        const text = await explanationFor(san);
        showNote(text);
        return result.correct;
    } catch (err) {
        showResult(err.message, false);
        return false;
    }
}

async function tryMove(from, to) {
    let move = null;
    try {
        move = game.move({ from: from, to: to, promotion: 'q' });
    } catch (e) {
        move = null;
    }
    selected = null;
    targets = [];
    if (!move) {
        renderBoard();
        return;
    }
    busy = true;
    renderBoard();
    const correct = await submitMove(move.san);
    if (correct) {
        finished = true;
        lastArrow = [move.from, move.to];
        renderBoard();
        showNext();
        busy = false;
    } else {
        setTimeout(function () {
            game.undo();
            renderBoard();
            busy = false;
        }, 1000);
    }
}

function onSquareClick(square) {
    if (busy || finished) {
        return;
    }
    if (selected !== null && targets.indexOf(square) !== -1) {
        tryMove(selected, square);
        return;
    }
    const piece = game.get(square);
    if (piece && piece.color === game.turn()) {
        selected = square;
        targets = game.moves({ square: square, verbose: true }).map(function (m) { return m.to; });
    } else {
        selected = null;
        targets = [];
    }
    renderBoard();
}

function resetBoard() {
    game = new Chess(exercise.position.fenNotation);
    selected = null;
    targets = [];
    finished = false;
    busy = false;
    lastArrow = null;
    document.getElementById('result').hidden = true;
    document.getElementById('note').hidden = true;
    document.getElementById('nextBox').innerHTML = '';
    renderBoard();
}

function loadTask(next) {
    if (!next) {
        document.getElementById('trainer').innerHTML = '<p class="empty">Задач пока нет</p>';
        return;
    }
    exercise = next;
    try {
        game = new Chess(exercise.position.fenNotation);
    } catch (e) {
        showPageError('У этой задачи некорректная позиция (FEN): ' + exercise.position.fenNotation);
        return;
    }
    flipped = game.turn() === 'b';
    selected = null;
    targets = [];
    finished = false;
    busy = false;
    lastArrow = null;
    const side = game.turn() === 'w' ? 'белых' : 'чёрных';
    const index = list.findIndex(function (e) { return e.id === exercise.id; }) + 1;
    document.getElementById('trainer').innerHTML =
        '<div><div id="board" class="board"></div>' +
        '<p class="meta board-caption">Ход ' + side + '. Выберите фигуру, затем клетку.</p></div>' +
        '<div class="task-side">' +
        '<span class="badge">' + esc(exercise.lesson.lessonName) + '</span>' +
        '<h2 class="task-title">Задача ' + index + ' из ' + list.length + ': ' + esc(exercise.exerciseName) + '</h2>' +
        '<p class="lesson-desc">' + esc(exercise.description) + '</p>' +
        '<p class="meta">Сложность: ' + esc(exercise.difficultyLevel) + ' · +' +
        (POINTS[exercise.difficultyLevel] || 10) + ' к рейтингу за первое решение' +
        (solved.has(exercise.id) ? ' (уже решена)' : '') + '</p>' +
        '<div id="result" class="result" hidden></div><div id="note" class="note" hidden></div>' +
        '<div id="nextBox"></div>' +
        '<div class="task-buttons">' +
        '<button class="btn altbtn" id="hintBtn">Подсказка</button>' +
        '<button class="btn altbtn" id="resetBtn">Сначала</button>' +
        '<button class="btn altbtn" id="skipBtn">Пропустить</button>' +
        '<a class="btn altbtn" href="/theory/' + esc(exercise.lesson.id) + '">Теория урока</a></div>' +
        '<div id="hint" class="hint" hidden></div>';
    if (exercise.solutionNotation) {
        document.getElementById('hint').insertAdjacentHTML('beforebegin',
            '<p class="meta teacher">Решение (видно преподавателю): ' + esc(exercise.solutionNotation) + '</p>');
    }

    document.getElementById('board').addEventListener('click', function (event) {
        const cell = event.target.closest('.sq');
        if (cell) {
            onSquareClick(cell.dataset.sq);
        }
    });
    document.getElementById('resetBtn').addEventListener('click', resetBoard);
    document.getElementById('skipBtn').addEventListener('click', function () {
        loadTask(nextTask());
    });
    document.getElementById('hintBtn').addEventListener('click', function () {
        const box = document.getElementById('hint');
        box.textContent = 'Подсказка: ' + exercise.position.positionDescription + '.';
        box.hidden = false;
    });
    renderBoard();
    renderGrid();
    window.history.replaceState(null, '', '/?task=' + exercise.id);
}

async function start() {
    try {
        const results = await Promise.all([
            api('GET', '/api/me'),
            api('GET', '/api/lessons'),
            api('GET', '/api/exercises'),
            api('GET', '/api/practice/progress')
        ]);
        me = results[0];
        lessons = results[1];
        allExercises = results[2];
        solved = new Set(results[3].solved);
        rating = results[3].rating;
    } catch (err) {
        showPageError(err.message);
        return;
    }

    const params = new URLSearchParams(window.location.search);
    const wantedTask = Number(params.get('task'));
    const wantedLesson = params.get('lesson') || '';

    const select = document.getElementById('lessonFilter');
    select.innerHTML = '<option value="">Все уроки</option>' + lessons.map(function (l) {
        const count = allExercises.filter(function (e) { return e.lesson.id === l.id; }).length;
        return '<option value="' + esc(l.id) + '">' + esc(l.lessonName) + ' (' + count + ')</option>';
    }).join('');

    let taskToOpen = allExercises.find(function (e) { return e.id === wantedTask; });
    if (taskToOpen) {
        select.value = '';
    } else if (wantedLesson !== '') {
        select.value = wantedLesson;
    }

    list = currentList();
    renderStats();
    if (!taskToOpen) {
        taskToOpen = list.find(function (e) { return !solved.has(e.id); }) || list[0];
    }

    document.getElementById('taskGrid').addEventListener('click', function (event) {
        const chip = event.target.closest('.task-chip');
        if (chip) {
            const found = allExercises.find(function (e) { return e.id === Number(chip.dataset.id); });
            loadTask(found);
            window.scrollTo({ top: 0, behavior: 'smooth' });
        }
    });
    select.addEventListener('change', function () {
        list = currentList();
        const first = list.find(function (e) { return !solved.has(e.id); }) || list[0];
        loadTask(first);
    });

    if (taskToOpen) {
        loadTask(taskToOpen);
    } else {
        renderGrid();
        document.getElementById('trainer').innerHTML = '<p class="empty">Задач пока нет</p>';
    }
}

start();
