function esc(value) {
    if (value === null || value === undefined) {
        return '';
    }
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function ApiError(status, data) {
    this.status = status;
    this.data = data;
    this.message = errorMessage(status, data);
}

function errorMessage(status, data) {
    if (data && data.error) {
        return data.error;
    }
    if (data && typeof data === 'object') {
        const values = Object.values(data);
        if (values.length > 0) {
            return values.join('; ');
        }
    }
    if (status === 403) {
        return 'Недостаточно прав для этого действия';
    }
    if (status === 404) {
        return 'Запись не найдена';
    }
    return 'Ошибка запроса (' + status + ')';
}

async function api(method, url, body) {
    const options = {
        method: method,
        credentials: 'same-origin',
        headers: { 'Accept': 'application/json' }
    };
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    if (response.status === 401) {
        window.location.href = '/login';
        throw new ApiError(401, { error: 'Требуется авторизация' });
    }
    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch (e) {
            data = null;
        }
    }
    if (!response.ok) {
        throw new ApiError(response.status, data);
    }
    return data;
}

let mePromise = null;

function getMe() {
    if (mePromise === null) {
        mePromise = api('GET', '/api/me');
    }
    return mePromise;
}

function isEditor(me) {
    return me.roles.includes('ADMIN') || me.roles.includes('TEACHER');
}

function fieldErrorsOf(err) {
    if (err && err.status === 400 && err.data && typeof err.data === 'object' && !err.data.error) {
        return err.data;
    }
    return {};
}

function clearErrors(scope) {
    scope.querySelectorAll('.field-error').forEach(function (el) {
        el.textContent = '';
    });
    const box = scope.querySelector('#pageError') || document.getElementById('pageError');
    if (box) {
        box.hidden = true;
        box.textContent = '';
    }
}

function showPageError(message) {
    const box = document.getElementById('pageError');
    if (box) {
        box.textContent = message;
        box.hidden = false;
    } else {
        alert(message);
    }
}

function showErrors(scope, err) {
    const fields = fieldErrorsOf(err);
    const rest = [];
    Object.keys(fields).forEach(function (key) {
        const target = scope.querySelector('[data-error="' + key + '"]');
        if (target) {
            target.textContent = fields[key];
        } else {
            rest.push(fields[key]);
        }
    });
    if (Object.keys(fields).length === 0) {
        showPageError(err.message || 'Ошибка запроса');
    } else if (rest.length > 0) {
        showPageError(rest.join('; '));
    }
}
