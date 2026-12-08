import { Chess } from './chess.js';
import { renderBoard } from './board.js';

const POINTS = { 'Легкая': 10, 'Средняя': 20, 'Сложная': 30 };
const lessonId = Number(window.location.pathname.split('/')[2]);
let figureCounter = 0;

function boardFigure(fen, arrowsText, caption, firstMove) {
    let game;
    try {
        game = new Chess(fen);
    } catch (e) {
        return '<p class="form-error">Некорректная позиция (FEN): ' + esc(fen) + '</p>';
    }
    const id = 'fig' + (figureCounter++);
    const arrows = [];
    (arrowsText || '').split(/[\s,]+/).forEach(function (pair) {
        if (/^[a-h][1-8][a-h][1-8]$/.test(pair)) {
            arrows.push([pair.slice(0, 2), pair.slice(2, 4)]);
        }
    });
    if (firstMove) {
        try {
            const probe = new Chess(fen);
            const move = probe.move(firstMove);
            arrows.push([move.from, move.to]);
        } catch (e) {
            firstMove = null;
        }
    }
    setTimeout(function () {
        const element = document.getElementById(id);
        if (element) {
            renderBoard(element, game, { flipped: game.turn() === 'b', arrows: arrows });
        }
    }, 0);
    return '<figure class="lecture-board"><div class="board small" id="' + id + '"></div>' +
        (caption ? '<figcaption>' + esc(caption) + '</figcaption>' : '') + '</figure>';
}

function lectureHtml(content) {
    return content.split(/\n\s*\n/).map(function (block) {
        const text = block.trim();
        const match = /^\[(board|img):([\s\S]*)\]$/.exec(text);
        if (!match) {
            return '<p>' + esc(text).replace(/\n/g, '<br>') + '</p>';
        }
        const parts = match[2].split('|').map(function (x) { return x.trim(); });
        if (match[1] === 'board') {
            return boardFigure(parts[0], parts[1], parts[2], null);
        }
        return '<figure class="lecture-img"><img src="' + esc(parts[0]) + '" alt="">' +
            (parts[1] ? '<figcaption>' + esc(parts[1]) + '</figcaption>' : '') + '</figure>';
    }).join('');
}

function reviewHtml(review) {
    const first = review.solution.split('|')[0];
    const figure = boardFigure(review.fen, '', 'Решение: ' + review.solution.split('|').join(' или '), first);
    let notes = '';
    review.moves.slice().sort(function (a, b) { return a.order - b.order; }).forEach(function (m) {
        notes += '<li class="' + (m.best ? 'good' : 'bad') + '"><b>' + esc(m.notation) + '</b> — ' +
            esc(m.explanation) + '</li>';
    });
    return '<div class="review-body">' + figure + (notes ? '<ul class="review-notes">' + notes + '</ul>' : '') + '</div>';
}

async function start() {
    const root = document.getElementById('lesson');
    let me, lesson, exercises, progress;
    try {
        const results = await Promise.all([
            api('GET', '/api/me'),
            api('GET', '/api/lessons/' + lessonId),
            api('GET', '/api/exercises?lessonId=' + lessonId),
            api('GET', '/api/practice/progress')
        ]);
        me = results[0];
        lesson = results[1];
        exercises = results[2].sort(function (a, b) { return a.id - b.id; });
        progress = results[3];
    } catch (err) {
        showPageError(err.message);
        return;
    }

    const solved = new Set(progress.solved);
    const editor = isEditor(me);
    const done = exercises.filter(function (e) { return solved.has(e.id); }).length;

    let html = '<a href="/theory" class="back">← Вся теория</a>' +
        '<h2 class="title">' + esc(lesson.lessonName) + '</h2>' +
        '<div class="lesson-head"><span class="badge">' + esc(lesson.category.categoryName) + '</span> ' +
        '<span class="badge alt">' + esc(lesson.difficultyLevel) + '</span> ' +
        '<span class="meta">Автор: ' + esc(lesson.user.username) + '</span></div>' +
        '<div class="lecture-text">' + lectureHtml(lesson.content) + '</div>';

    html += '<h3 class="subtitle">Задачи урока (решено ' + done + ' из ' + exercises.length + ')</h3>';
    if (exercises.length === 0) {
        html += '<p class="empty">В этом уроке пока нет задач</p>';
    } else {
        html += '<p><a class="btn regbtn altbtn" href="/?lesson=' + esc(lesson.id) + '">Решать задачи урока</a></p>' +
            '<div class="task-list">' + exercises.map(function (e, index) {
            const isSolved = solved.has(e.id);
            const open = isSolved || editor;
            return '<div class="task-block"><div class="task-item' + (isSolved ? ' solved' : '') + '">' +
                '<div class="task-num">' + (isSolved ? '✓' : (index + 1)) + '</div>' +
                '<div class="task-body"><h4>' + esc(e.exerciseName) + '</h4><p>' + esc(e.description) + '</p>' +
                '<span class="meta">' + esc(e.difficultyLevel) + ' · +' + (POINTS[e.difficultyLevel] || 10) + ' к рейтингу</span></div>' +
                '<a class="btn regbtn altbtn" href="/?task=' + esc(e.id) + '">' + (isSolved ? 'Повторить' : 'Решать') + '</a></div>' +
                (open
                    ? '<details class="review"><summary>Разбор задачи</summary><div id="review' + esc(e.id) + '">Загрузка...</div></details>'
                    : '<p class="meta locked">Разбор с ходом и пояснениями откроется после решения задачи</p>') +
                '</div>';
        }).join('') + '</div>';
    }
    root.innerHTML = html;

    exercises.forEach(function (e) {
        if (!(solved.has(e.id) || editor)) {
            return;
        }
        api('GET', '/api/practice/exercises/' + e.id + '/review').then(function (review) {
            document.getElementById('review' + e.id).innerHTML = reviewHtml(review);
        }).catch(function (err) {
            document.getElementById('review' + e.id).textContent = err.message;
        });
    });
}

start();
