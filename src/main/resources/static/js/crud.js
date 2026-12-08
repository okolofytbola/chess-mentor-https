async function initCrud(config) {
    const root = document.getElementById('app');
    let me;
    try {
        me = await getMe();
    } catch (err) {
        return;
    }
    const editor = isEditor(me);
    const sources = {};
    for (const field of config.fields) {
        if (field.source) {
            try {
                sources[field.name] = await api('GET', field.source.url);
            } catch (err) {
                sources[field.name] = [];
            }
        }
    }

    let current = [];
    let editingId = null;

    function fieldHtml(field) {
        let control;
        const id = 'f_' + field.name;
        if (field.type === 'select') {
            let items = '<option value="">' + esc(field.emptyLabel || '— выберите —') + '</option>';
            if (field.source) {
                sources[field.name].forEach(function (item) {
                    items += '<option value="' + esc(item.id) + '">' + esc(field.source.text(item)) + '</option>';
                });
            } else {
                field.choices.forEach(function (choice) {
                    items += '<option value="' + esc(choice) + '">' + esc(choice) + '</option>';
                });
            }
            control = '<select id="' + id + '">' + items + '</select>';
        } else if (field.type === 'textarea') {
            control = '<textarea id="' + id + '" rows="' + (field.wide ? 8 : 2) + '" placeholder="' + esc(field.label) + '"></textarea>';
        } else {
            const step = field.step ? ' step="' + field.step + '"' : '';
            control = '<input id="' + id + '" type="' + field.type + '"' + step +
                ' placeholder="' + esc(field.label) + '">';
        }
        return '<div class="field' + (field.wide ? ' wide' : '') + '"><label for="' + id + '">' + esc(field.label) + '</label>' + control +
            '<div class="field-error" data-error="' + field.name + '"></div></div>';
    }

    const formHtml = editor
        ? '<form id="entityForm" class="add-form">' +
          config.fields.map(fieldHtml).join('') +
          '<div class="form-actions"><button type="submit" class="btn regbtn" id="submitBtn">Добавить</button>' +
          '<button type="button" class="btn altbtn" id="cancelBtn" hidden>Отмена</button></div></form>'
        : '';

    root.innerHTML =
        '<section class="section"><h2 class="title">' + esc(config.title) + '</h2>' +
        '<div id="pageError" class="form-error" hidden></div>' + formHtml +
        '<form id="searchForm" class="search-bar">' +
        '<label for="searchId">ID:</label><input type="number" id="searchId" min="1">' +
        '<label for="searchName">' + esc(config.searchLabel) + ':</label><input type="text" id="searchName">' +
        '<button type="submit" class="btn altbtn">Найти</button>' +
        '<button type="button" class="btn altbtn" id="resetBtn">Сбросить</button></form>' +
        '<div class="table-wrap"><table class="data-table"><thead><tr>' +
        config.columns.map(function (c) { return '<th>' + esc(c.label) + '</th>'; }).join('') +
        '<th>Действия</th></tr></thead><tbody id="rows"></tbody></table></div></section>';

    const rows = document.getElementById('rows');

    function render(items) {
        current = items;
        if (items.length === 0) {
            rows.innerHTML = '<tr><td colspan="' + (config.columns.length + 1) + '">Ничего не найдено</td></tr>';
            return;
        }
        rows.innerHTML = items.map(function (item) {
            let actions = '';
            if (config.links) {
                config.links(item).forEach(function (link) {
                    actions += '<a class="btn altbtn" href="' + esc(link.href) + '">' + esc(link.text) + '</a> ';
                });
            }
            if (editor) {
                actions += '<button class="btn altbtn" data-action="edit" data-id="' + esc(item.id) + '">Изменить</button> ' +
                    '<button class="btn danger" data-action="delete" data-id="' + esc(item.id) + '">Удалить</button>';
            }
            return '<tr>' + config.columns.map(function (c) {
                return '<td>' + esc(c.value(item)) + '</td>';
            }).join('') + '<td class="actions">' + actions + '</td></tr>';
        }).join('');
    }

    async function loadAll() {
        try {
            render(await api('GET', config.endpoint));
        } catch (err) {
            showPageError(err.message);
        }
    }

    function resetForm() {
        editingId = null;
        const form = document.getElementById('entityForm');
        if (!form) {
            return;
        }
        form.reset();
        config.fields.forEach(function (field) {
            if (field.defaultValue) {
                document.getElementById('f_' + field.name).value = field.defaultValue();
            }
        });
        document.getElementById('submitBtn').textContent = 'Добавить';
        document.getElementById('cancelBtn').hidden = true;
        clearErrors(document);
    }

    function fillForm(item) {
        editingId = item.id;
        config.fields.forEach(function (field) {
            const value = field.get ? field.get(item) : item[field.name];
            document.getElementById('f_' + field.name).value =
                value === null || value === undefined ? '' : value;
        });
        document.getElementById('submitBtn').textContent = 'Сохранить';
        document.getElementById('cancelBtn').hidden = false;
        clearErrors(document);
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    function readForm() {
        const body = {};
        config.fields.forEach(function (field) {
            const raw = document.getElementById('f_' + field.name).value;
            if (field.type === 'number' || field.numeric) {
                body[field.name] = raw === '' ? null : Number(raw);
            } else {
                body[field.name] = raw.trim();
            }
        });
        return body;
    }

    if (editor) {
        resetForm();
        document.getElementById('entityForm').addEventListener('submit', async function (event) {
            event.preventDefault();
            clearErrors(document);
            const body = readForm();
            try {
                if (editingId === null) {
                    await api('POST', config.endpoint, body);
                } else {
                    await api('PUT', config.endpoint + '/' + editingId, body);
                }
                resetForm();
                await loadAll();
            } catch (err) {
                showErrors(document, err);
            }
        });
        document.getElementById('cancelBtn').addEventListener('click', resetForm);
    }

    rows.addEventListener('click', async function (event) {
        const button = event.target.closest('button[data-action]');
        if (!button) {
            return;
        }
        const id = Number(button.dataset.id);
        if (button.dataset.action === 'edit') {
            const item = current.find(function (x) { return x.id === id; });
            if (item) {
                fillForm(item);
            }
        } else if (window.confirm('Удалить запись с ID ' + id + '?')) {
            clearErrors(document);
            try {
                await api('DELETE', config.endpoint + '/' + id);
                if (editingId === id) {
                    resetForm();
                }
                await loadAll();
            } catch (err) {
                showPageError(err.message);
            }
        }
    });

    document.getElementById('searchForm').addEventListener('submit', async function (event) {
        event.preventDefault();
        clearErrors(document);
        const id = document.getElementById('searchId').value;
        const name = document.getElementById('searchName').value.trim();
        try {
            if (id !== '') {
                try {
                    render([await api('GET', config.endpoint + '/' + id)]);
                } catch (err) {
                    if (err.status === 404) {
                        render([]);
                    } else {
                        throw err;
                    }
                }
            } else if (name !== '') {
                render(await api('GET', config.endpoint + '?' + config.searchParam + '=' + encodeURIComponent(name)));
            } else {
                await loadAll();
            }
        } catch (err) {
            showPageError(err.message);
        }
    });

    document.getElementById('resetBtn').addEventListener('click', function () {
        document.getElementById('searchId').value = '';
        document.getElementById('searchName').value = '';
        clearErrors(document);
        loadAll();
    });

    await loadAll();
}
