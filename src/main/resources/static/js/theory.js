(async function () {
    let lessons, exercises, progress, categories;
    try {
        const results = await Promise.all([
            api('GET', '/api/lessons'),
            api('GET', '/api/exercises'),
            api('GET', '/api/practice/progress'),
            api('GET', '/api/categories')
        ]);
        lessons = results[0];
        exercises = results[1];
        progress = results[2];
        categories = results[3];
    } catch (err) {
        showPageError(err.message);
        return;
    }

    const solved = new Set(progress.solved);
    const select = document.getElementById('categoryFilter');
    select.innerHTML = '<option value="">Все категории</option>' + categories.map(function (c) {
        return '<option value="' + esc(c.id) + '">' + esc(c.categoryName) + '</option>';
    }).join('');

    const container = document.getElementById('lessons');

    function render() {
        const categoryId = select.value;
        const text = document.getElementById('nameFilter').value.trim().toLowerCase();
        const shown = lessons.filter(function (lesson) {
            const byCategory = categoryId === '' || String(lesson.category.id) === categoryId;
            const byName = text === '' || lesson.lessonName.toLowerCase().includes(text);
            return byCategory && byName;
        });
        if (shown.length === 0) {
            container.innerHTML = '<p class="empty">Уроков не найдено</p>';
            return;
        }
        container.innerHTML = shown.map(function (lesson) {
            const tasks = exercises.filter(function (e) { return e.lesson.id === lesson.id; });
            const done = tasks.filter(function (e) { return solved.has(e.id); }).length;
            const percent = tasks.length === 0 ? 0 : Math.round(done * 100 / tasks.length);
            const picture = lesson.imageUrl
                ? '<img class="card-img" src="' + esc(lesson.imageUrl) + '" alt="">'
                : '';
            return '<a class="lesson-card" href="/theory/' + esc(lesson.id) + '">' + picture +
                '<span class="badge">' + esc(lesson.category.categoryName) + '</span>' +
                '<h3>' + esc(lesson.lessonName) + '</h3>' +
                '<p>' + esc(lesson.description) + '</p>' +
                '<div class="meta">' + esc(lesson.difficultyLevel) + ' · автор ' + esc(lesson.user.username) + '</div>' +
                '<div class="progress"><div style="width:' + percent + '%"></div></div>' +
                '<div class="meta">Задач решено: ' + done + ' из ' + tasks.length + '</div></a>';
        }).join('');
    }

    select.addEventListener('change', render);
    document.getElementById('nameFilter').addEventListener('input', render);
    render();
})();
