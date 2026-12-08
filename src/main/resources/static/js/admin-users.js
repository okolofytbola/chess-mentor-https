(async function () {
    const root = document.getElementById('app');
    const ROLES = ['USER', 'TEACHER', 'ADMIN'];
    let me;
    try {
        me = await getMe();
    } catch (err) {
        return;
    }

    function roleBoxes(prefix, selectedRoles) {
        return ROLES.map(function (role) {
            const checked = selectedRoles.indexOf(role) !== -1 ? ' checked' : '';
            return '<label class="role-box"><input type="checkbox" class="' + prefix + '" value="' + role + '"' +
                checked + '> ' + role + '</label>';
        }).join(' ');
    }

    root.innerHTML =
        '<section class="section"><h2 class="title">Управление пользователями</h2>' +
        '<div id="pageError" class="form-error" hidden></div>' +
        '<form id="createForm" class="add-form">' +
        '<div class="field"><input type="text" id="c_username" placeholder="Логин"><div class="field-error" data-error="username"></div></div>' +
        '<div class="field"><input type="email" id="c_email" placeholder="Email"><div class="field-error" data-error="email"></div></div>' +
        '<div class="field"><input type="password" id="c_password" placeholder="Пароль"><div class="field-error" data-error="password"></div></div>' +
        '<div class="field roles-field">' + roleBoxes('c_role', ['USER']) + '<div class="field-error" data-error="roles"></div></div>' +
        '<button type="submit" class="btn regbtn">Добавить пользователя</button></form>' +
        '<form id="searchForm" class="search-bar"><label for="searchName">Логин:</label>' +
        '<input type="text" id="searchName"><button type="submit" class="btn altbtn">Найти</button>' +
        '<button type="button" class="btn altbtn" id="resetBtn">Сбросить</button></form>' +
        '<div class="table-wrap"><table class="data-table"><thead><tr><th>ID</th><th>Логин</th><th>Email</th><th>Дата регистрации</th>' +
        '<th>Рейтинг</th><th>Роли</th><th>Активен</th><th>Действия</th></tr></thead><tbody id="rows"></tbody></table></div></section>';

    const rows = document.getElementById('rows');
    let users = [];

    function render(list) {
        users = list;
        if (list.length === 0) {
            rows.innerHTML = '<tr><td colspan="8">Ничего не найдено</td></tr>';
            return;
        }
        rows.innerHTML = list.map(function (u) {
            return '<tr data-id="' + esc(u.id) + '"><td>' + esc(u.id) + '</td><td>' + esc(u.username) + '</td><td>' +
                esc(u.email) + '</td><td>' + esc(u.registrationDate) + '</td><td>' + esc(u.rating) + '</td>' +
                '<td class="roles-cell">' + roleBoxes('row_role', u.roles) + '</td><td>' + (u.active ? 'Да' : 'Нет') + '</td>' +
                '<td class="actions"><button class="btn altbtn" data-action="roles">Сохранить роли</button> ' +
                '<button class="btn altbtn" data-action="toggle">' + (u.active ? 'Заблокировать' : 'Разблокировать') + '</button> ' +
                '<button class="btn danger" data-action="delete">Удалить</button></td></tr>';
        }).join('');
    }

    async function load() {
        try {
            render(await api('GET', '/api/users'));
        } catch (err) {
            showPageError(err.message);
        }
    }

    rows.addEventListener('click', async function (event) {
        const button = event.target.closest('button[data-action]');
        if (!button) {
            return;
        }
        clearErrors(document);
        const tr = button.closest('tr');
        const id = Number(tr.dataset.id);
        const user = users.find(function (u) { return u.id === id; });
        try {
            if (button.dataset.action === 'roles') {
                const roles = Array.prototype.map.call(tr.querySelectorAll('.row_role:checked'), function (el) {
                    return el.value;
                });
                await api('PUT', '/api/users/' + id + '/roles', { roles: roles });
            } else if (button.dataset.action === 'toggle') {
                await api('PUT', '/api/users/' + id, {
                    username: user.username,
                    email: user.email,
                    rating: user.rating,
                    active: !user.active
                });
            } else if (window.confirm('Удалить пользователя ' + user.username + '?')) {
                await api('DELETE', '/api/users/' + id);
            } else {
                return;
            }
            await load();
        } catch (err) {
            showPageError(err.message);
            await load();
        }
    });

    document.getElementById('createForm').addEventListener('submit', async function (event) {
        event.preventDefault();
        clearErrors(document);
        const roles = Array.prototype.map.call(document.querySelectorAll('.c_role:checked'), function (el) {
            return el.value;
        });
        try {
            await api('POST', '/api/users', {
                username: document.getElementById('c_username').value.trim(),
                email: document.getElementById('c_email').value.trim(),
                password: document.getElementById('c_password').value,
                roles: roles
            });
            document.getElementById('createForm').reset();
            await load();
        } catch (err) {
            showErrors(document, err);
        }
    });

    document.getElementById('searchForm').addEventListener('submit', async function (event) {
        event.preventDefault();
        clearErrors(document);
        const name = document.getElementById('searchName').value.trim();
        try {
            render(await api('GET', name === '' ? '/api/users' : '/api/users?username=' + encodeURIComponent(name)));
        } catch (err) {
            showPageError(err.message);
        }
    });

    document.getElementById('resetBtn').addEventListener('click', function () {
        document.getElementById('searchName').value = '';
        load();
    });

    await load();
})();
