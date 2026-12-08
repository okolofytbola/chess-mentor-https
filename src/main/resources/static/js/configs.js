function today() {
    return new Date().toISOString().slice(0, 10);
}

const CRUD_CONFIGS = {
    categories: {
        title: 'Категории',
        endpoint: '/api/categories',
        searchParam: 'name',
        searchLabel: 'Название',
        columns: [
            { label: 'ID', value: function (i) { return i.id; } },
            { label: 'Название', value: function (i) { return i.categoryName; } },
            { label: 'Описание', value: function (i) { return i.description; } }
        ],
        fields: [
            { name: 'categoryName', label: 'Название', type: 'text' },
            { name: 'description', label: 'Описание', type: 'text' }
        ]
    },

    lessons: {
        title: 'Уроки',
        endpoint: '/api/lessons',
        searchParam: 'name',
        searchLabel: 'Название',
        columns: [
            { label: 'ID', value: function (i) { return i.id; } },
            { label: 'Название', value: function (i) { return i.lessonName; } },
            { label: 'Описание', value: function (i) { return i.description; } },
            { label: 'Сложность', value: function (i) { return i.difficultyLevel; } },
            { label: 'Дата', value: function (i) { return i.createdDate; } },
            { label: 'Автор', value: function (i) { return i.user.username; } },
            { label: 'Категория', value: function (i) { return i.category.categoryName; } }
        ],
        links: function (i) { return [{ text: 'Теория', href: '/theory/' + i.id }]; },
        fields: [
            { name: 'lessonName', label: 'Название', type: 'text' },
            { name: 'description', label: 'Описание (коротко)', type: 'text' },
            { name: 'content', label: 'Текст лекции: абзацы через пустую строку; диаграмма: [board: FEN | e2e4 | подпись]; картинка: [img: /img/..svg | подпись]', type: 'textarea', wide: true },
            { name: 'imageUrl', label: 'Иллюстрация: /img/lessons/имя.svg или https://...', type: 'text' },
            { name: 'difficultyLevel', label: 'Сложность', type: 'select', choices: ['Легкий', 'Средний', 'Сложный'] },
            { name: 'createdDate', label: 'Дата создания', type: 'date', defaultValue: today },
            {
                name: 'userId', label: 'Автор', type: 'select', numeric: true,
                emptyLabel: '— я (текущий пользователь) —',
                source: { url: '/api/users/authors', text: function (u) { return u.username; } },
                get: function (i) { return i.user.id; }
            },
            {
                name: 'categoryId', label: 'Категория', type: 'select', numeric: true,
                source: { url: '/api/categories', text: function (c) { return c.categoryName; } },
                get: function (i) { return i.category.id; }
            }
        ]
    },

    positions: {
        title: 'Шахматные позиции',
        endpoint: '/api/chess-positions',
        searchParam: 'fen',
        searchLabel: 'FEN',
        columns: [
            { label: 'ID', value: function (i) { return i.id; } },
            { label: 'FEN', value: function (i) { return i.fenNotation; } },
            { label: 'Описание', value: function (i) { return i.positionDescription; } },
            { label: 'Номер хода', value: function (i) { return i.moveNumber; } },
            { label: 'Урок', value: function (i) { return i.lesson.lessonName; } }
        ],
        fields: [
            { name: 'fenNotation', label: 'FEN', type: 'text' },
            { name: 'positionDescription', label: 'Описание позиции', type: 'text' },
            { name: 'moveNumber', label: 'Номер хода', type: 'number' },
            {
                name: 'lessonId', label: 'Урок', type: 'select', numeric: true,
                source: { url: '/api/lessons', text: function (l) { return l.lessonName; } },
                get: function (i) { return i.lesson.id; }
            }
        ]
    },

    moves: {
        title: 'Ходы',
        endpoint: '/api/moves',
        searchParam: 'notation',
        searchLabel: 'Нотация',
        columns: [
            { label: 'ID', value: function (i) { return i.id; } },
            { label: 'Ход', value: function (i) { return i.moveNotation; } },
            { label: 'Порядок', value: function (i) { return i.moveOrder; } },
            { label: 'Лучший', value: function (i) { return i.isBestMove; } },
            { label: 'Пояснение', value: function (i) { return i.explanation; } },
            { label: 'Оценка', value: function (i) { return i.evaluation; } },
            { label: 'Позиция', value: function (i) { return i.position.positionDescription; } }
        ],
        fields: [
            { name: 'moveNotation', label: 'Ход (например, e4)', type: 'text' },
            { name: 'moveOrder', label: 'Порядок хода', type: 'number' },
            { name: 'isBestMove', label: 'Лучший ход', type: 'select', choices: ['Да', 'Нет'] },
            { name: 'explanation', label: 'Пояснение', type: 'text' },
            { name: 'evaluation', label: 'Оценка (от -10 до 10)', type: 'number', step: '0.01' },
            {
                name: 'positionId', label: 'Позиция', type: 'select', numeric: true,
                source: {
                    url: '/api/chess-positions',
                    text: function (p) { return p.positionDescription + ' — ' + p.lesson.lessonName; }
                },
                get: function (i) { return i.position.id; }
            }
        ]
    },

    exercises: {
        title: 'Упражнения',
        endpoint: '/api/exercises',
        searchParam: 'name',
        searchLabel: 'Название',
        columns: [
            { label: 'ID', value: function (i) { return i.id; } },
            { label: 'Название', value: function (i) { return i.exerciseName; } },
            { label: 'Описание', value: function (i) { return i.description; } },
            { label: 'Сложность', value: function (i) { return i.difficultyLevel; } },
            { label: 'Решение', value: function (i) { return i.solutionNotation || '—'; } },
            { label: 'Дата', value: function (i) { return i.createdDate; } },
            { label: 'Урок', value: function (i) { return i.lesson.lessonName; } },
            { label: 'Позиция', value: function (i) { return i.position.positionDescription; } }
        ],
        links: function (i) { return [{ text: 'Решать', href: '/?task=' + i.id }]; },
        fields: [
            { name: 'exerciseName', label: 'Название', type: 'text' },
            { name: 'description', label: 'Условие', type: 'text' },
            { name: 'difficultyLevel', label: 'Сложность', type: 'select', choices: ['Легкая', 'Средняя', 'Сложная'] },
            { name: 'solutionNotation', label: 'Решение (SAN, варианты через |)', type: 'text' },
            { name: 'createdDate', label: 'Дата создания', type: 'date', defaultValue: today },
            {
                name: 'lessonId', label: 'Урок', type: 'select', numeric: true,
                source: { url: '/api/lessons', text: function (l) { return l.lessonName; } },
                get: function (i) { return i.lesson.id; }
            },
            {
                name: 'positionId', label: 'Позиция', type: 'select', numeric: true,
                source: {
                    url: '/api/chess-positions',
                    text: function (p) { return p.positionDescription + ' — ' + p.lesson.lessonName; }
                },
                get: function (i) { return i.position.id; }
            }
        ]
    }
};
