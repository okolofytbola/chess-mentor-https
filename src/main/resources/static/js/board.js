const GLYPHS = { k: '\u265A', q: '\u265B', r: '\u265C', b: '\u265D', n: '\u265E', p: '\u265F\uFE0E' };
const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];

function center(square, flipped) {
    const file = FILES.indexOf(square[0]);
    const rank = Number(square[1]);
    const col = flipped ? 7 - file : file;
    const row = flipped ? rank - 1 : 8 - rank;
    return { x: col + 0.5, y: row + 0.5 };
}

function arrowSvg(from, to, flipped) {
    const a = center(from, flipped);
    const b = center(to, flipped);
    const dx = b.x - a.x;
    const dy = b.y - a.y;
    const length = Math.sqrt(dx * dx + dy * dy);
    if (length === 0) {
        return '';
    }
    const ux = dx / length;
    const uy = dy / length;
    const headLength = 0.42;
    const headWidth = 0.3;
    const tipX = b.x - ux * 0.12;
    const tipY = b.y - uy * 0.12;
    const baseX = tipX - ux * headLength;
    const baseY = tipY - uy * headLength;
    const startX = a.x + ux * 0.2;
    const startY = a.y + uy * 0.2;
    const points = tipX + ',' + tipY + ' ' +
        (baseX - uy * headWidth) + ',' + (baseY + ux * headWidth) + ' ' +
        (baseX + uy * headWidth) + ',' + (baseY - ux * headWidth);
    return '<line x1="' + startX + '" y1="' + startY + '" x2="' + baseX + '" y2="' + baseY +
        '" stroke="#2e7d32" stroke-width="0.17" stroke-linecap="round" opacity="0.85"/>' +
        '<polygon points="' + points + '" fill="#2e7d32" opacity="0.85"/>';
}

export function renderBoard(element, game, options) {
    const settings = options || {};
    const flipped = !!settings.flipped;
    const selected = settings.selected || null;
    const targets = settings.targets || [];
    const arrows = settings.arrows || [];
    const ranks = flipped ? [1, 2, 3, 4, 5, 6, 7, 8] : [8, 7, 6, 5, 4, 3, 2, 1];
    const files = flipped ? FILES.slice().reverse() : FILES;
    let html = '';
    ranks.forEach(function (rank) {
        files.forEach(function (file) {
            const square = file + rank;
            const dark = (FILES.indexOf(file) + rank) % 2 === 0;
            const piece = game.get(square);
            let classes = 'sq ' + (dark ? 'dark' : 'light');
            if (square === selected) {
                classes += ' selected';
            }
            if (targets.indexOf(square) !== -1) {
                classes += ' target';
            }
            let glyph = '';
            if (piece) {
                glyph = '<span class="piece ' + (piece.color === 'w' ? 'white' : 'black') + '">' +
                    GLYPHS[piece.type] + '</span>';
            }
            html += '<div class="' + classes + '" data-sq="' + square + '">' + glyph + '</div>';
        });
    });
    if (arrows.length > 0) {
        html += '<svg class="arrows" viewBox="0 0 8 8">' + arrows.map(function (arrow) {
            return arrowSvg(arrow[0], arrow[1], flipped);
        }).join('') + '</svg>';
    }
    element.innerHTML = html;
}
