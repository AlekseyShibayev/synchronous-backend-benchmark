const errorBox = document.getElementById('error');
const topology = document.getElementById('request-flow');
const protocolLabel = document.getElementById('active-protocol-label');
const DEFAULT_PROTOCOL_LABEL = protocolLabel ? protocolLabel.textContent : 'REST / gRPC запрос';

function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = false;
}

function toggleBlock(contentId, button) {
    const content = document.getElementById(contentId);
    if (!content) {
        return;
    }
    const willExpand = content.hidden;
    content.hidden = !willExpand;
    button.textContent = willExpand ? 'Скрыть' : 'Развернуть';
    button.setAttribute('aria-expanded', String(willExpand));
}

function setButtonsDisabled(disabled) {
    document.querySelectorAll('button[data-protocol]').forEach((button) => {
        button.disabled = disabled;
    });
}

function setLinkActive(name, active) {
    const link = document.querySelector(`[data-link="${name}"]`);
    if (link) {
        link.classList.toggle('active', active);
    }
}

function setNodeBusy(name, busy) {
    document.querySelectorAll(`.flow-party[data-node="${name}"]`).forEach((node) => {
        node.classList.toggle('busy', busy);
    });
}

function setTopologyRunning(active, protocol, count, itemCount) {
    if (!topology) {
        return;
    }
    topology.classList.toggle('running', active);
    topology.classList.toggle('protocol-grpc', active && protocol === 'GRPC');
    ['front-backend1', 'backend1-backend2', 'backend1-db1', 'backend2-db2']
        .forEach((name) => setLinkActive(name, active));
    ['backend1', 'database1', 'backend2', 'database2']
        .forEach((name) => setNodeBusy(name, active));

    if (active) {
        const label = protocol === 'REST' ? 'REST' : 'gRPC';
        protocolLabel.textContent = `${label} · ${count} сообщ. × ${itemCount} элем.`;
    } else {
        protocolLabel.textContent = DEFAULT_PROTOCOL_LABEL;
    }
}

function escapeHtml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

function highlightJsonLine(line) {
    const tokenPattern = /("(?:\\.|[^"\\])*")(\s*:)?|(-?\b\d+(?:\.\d+)?(?:[eE][+-]?\d+)?\b)|\b(true|false|null)\b|([{}\[\],:])/g;
    let result = '';
    let lastIndex = 0;
    let match;
    while ((match = tokenPattern.exec(line)) !== null) {
        result += escapeHtml(line.slice(lastIndex, match.index));
        if (match[1] !== undefined) {
            if (match[2] !== undefined) {
                result += '<span class="tok-key">' + escapeHtml(match[1]) + '</span>'
                    + '<span class="tok-punct">' + escapeHtml(match[2]) + '</span>';
            } else {
                result += '<span class="tok-string">' + escapeHtml(match[1]) + '</span>';
            }
        } else if (match[3] !== undefined || match[4] !== undefined) {
            result += '<span class="tok-number">' + escapeHtml(match[3] ?? match[4]) + '</span>';
        } else if (match[5] !== undefined) {
            result += '<span class="tok-punct">' + escapeHtml(match[5]) + '</span>';
        }
        lastIndex = tokenPattern.lastIndex;
    }
    return result + escapeHtml(line.slice(lastIndex));
}

function highlightGrpcLine(line) {
    const tokenPattern = /("(?:\\.|[^"\\])*")|(\b[A-Za-z_][A-Za-z0-9_]*(?=\s*:))|([{}])/g;
    let result = '';
    let lastIndex = 0;
    let match;
    while ((match = tokenPattern.exec(line)) !== null) {
        result += escapeHtml(line.slice(lastIndex, match.index));
        if (match[1] !== undefined) {
            result += '<span class="tok-string">' + escapeHtml(match[1]) + '</span>';
        } else if (match[2] !== undefined) {
            result += '<span class="tok-key">' + escapeHtml(match[2]) + '</span>';
        } else {
            result += '<span class="tok-punct">' + escapeHtml(match[3]) + '</span>';
        }
        lastIndex = tokenPattern.lastIndex;
    }
    return result + escapeHtml(line.slice(lastIndex));
}

function ellipsisLine() {
    return {ellipsis: true};
}

function buildRestLines(restJson, itemCount) {
    let payload;
    try {
        payload = JSON.parse(restJson);
    } catch (ignored) {
        return restJson.split('\n');
    }
    const lines = ['{'];
    const entries = Object.entries(payload);
    entries.forEach(([key, value], index) => {
        const isLast = index === entries.length - 1;
        if (key === 'items' && Array.isArray(value)) {
            lines.push('  "items": [');
            if (value.length > 1) {
                const firstItemLines = JSON.stringify(value[0], null, 2)
                    .split('\n')
                    .map((line) => '    ' + line);
                firstItemLines[firstItemLines.length - 1] += ',';
                lines.push(...firstItemLines, ellipsisLine());
            } else if (value.length === 1) {
                lines.push(...JSON.stringify(value[0], null, 2).split('\n').map((line) => '    ' + line));
            }
            lines.push('  ]' + (isLast ? '' : ','));
        } else if (value && typeof value === 'object') {
            const nestedLines = JSON.stringify(value, null, 2).split('\n');
            lines.push('  ' + JSON.stringify(key) + ': ' + nestedLines[0]);
            nestedLines.slice(1).forEach((line, nestedIndex) => {
                const suffix = nestedIndex === nestedLines.length - 2 && !isLast ? ',' : '';
                lines.push('  ' + line + suffix);
            });
        } else {
            lines.push('  ' + JSON.stringify(key) + ': ' + JSON.stringify(value) + (isLast ? '' : ','));
        }
    });
    lines.push('}');
    return lines;
}

function buildGrpcLines(grpcText, itemCount) {
    const lines = grpcText.replace(/\n+$/, '').split('\n');
    if (itemCount <= 1) {
        return lines;
    }
    const start = lines.findIndex((line) => line.trim() === 'items {');
    if (start === -1) {
        return lines;
    }
    let depth = 0;
    let end = start;
    for (let index = start; index < lines.length; index++) {
        if (lines[index].includes('{')) {
            depth++;
        }
        if (lines[index].includes('}')) {
            depth--;
        }
        if (depth === 0) {
            end = index;
            break;
        }
    }
    return [...lines.slice(0, end + 1), ellipsisLine()];
}

function renderPreview(sourceBox, gutter, lines, highlighter) {
    gutter.textContent = lines.map((ignored, index) => index + 1).join('\n');
    sourceBox.innerHTML = lines.map((line) => {
        if (line && typeof line === 'object' && line.ellipsis) {
            return '<span class="code-ellipsis">... <span class="code-ellipsis-note">N-1 элементов</span></span>';
        }
        return highlighter(line);
    }).join('\n');
}

function showPreviewMessage(sourceBox, gutter, message) {
    gutter.textContent = '';
    sourceBox.textContent = message;
}

async function loadPreview() {
    const restBox = document.getElementById('preview-rest-json');
    const grpcBox = document.getElementById('preview-grpc-text');
    const restGutter = document.getElementById('preview-rest-gutter');
    const grpcGutter = document.getElementById('preview-grpc-gutter');
    if (!restBox || !grpcBox) {
        return;
    }
    showPreviewMessage(restBox, restGutter, 'Загрузка примера…');
    showPreviewMessage(grpcBox, grpcGutter, 'Загрузка примера…');
    const itemInput = document.getElementById('item-count');
    const rawItemValue = itemInput ? itemInput.value.trim() : '';
    let previewUrl = '/api/payload-preview';
    let requestedItemCount = null;
    if (rawItemValue !== '') {
        const itemCount = Number(rawItemValue);
        if (Number.isInteger(itemCount) && itemCount >= 1 && itemCount <= 1000) {
            previewUrl += '?itemCount=' + encodeURIComponent(itemCount);
            requestedItemCount = itemCount;
        }
    }
    try {
        const response = await fetch(previewUrl, {headers: {'Accept': 'application/json'}});
        if (!response.ok) {
            throw new Error('HTTP ' + response.status);
        }
        const data = await response.json();
        const itemCount = requestedItemCount ?? data.itemCount;
        renderPreview(restBox, restGutter, buildRestLines(data.restJson, itemCount), highlightJsonLine);
        renderPreview(grpcBox, grpcGutter, buildGrpcLines(data.grpcText, itemCount), highlightGrpcLine);
    } catch (error) {
        const message = 'Не удалось загрузить пример: ' + error.message;
        showPreviewMessage(restBox, restGutter, message);
        showPreviewMessage(grpcBox, grpcGutter, message);
    }
}

async function runBenchmark(protocol) {
    const input = document.getElementById('count');
    const rawValue = input.value.trim();
    const itemInput = document.getElementById('item-count');
    const rawItemValue = itemInput.value.trim();
    errorBox.hidden = true;

    let count = null;
    if (rawValue !== '') {
        count = Number(rawValue);
        if (!Number.isInteger(count)) {
            showError('Количество сообщений должно быть целым числом от 1 до 10000');
            return;
        }
    }

    let itemCount = null;
    if (rawItemValue !== '') {
        itemCount = Number(rawItemValue);
        if (!Number.isInteger(itemCount)) {
            showError('Количество элементов в сообщении должно быть целым числом от 1 до 1000');
            return;
        }
    }

    setButtonsDisabled(true);
    setTopologyRunning(true, protocol, count === null ? '?' : count, itemCount === null ? '?' : itemCount);
    let succeeded = false;
    try {
        const response = await fetch('/api/benchmark-runs', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({protocol: protocol, count: count, itemCount: itemCount})
        });
        if (!response.ok) {
            let message = 'Ошибка выполнения запроса';
            try {
                const body = await response.json();
                if (body && body.message) {
                    message = body.message;
                }
            } catch (ignored) {
                // Ответ без JSON — показываем общий текст ошибки.
            }
            showError(message);
            return;
        }
        succeeded = true;
        window.location.reload();
    } catch (error) {
        showError('Не удалось обратиться к backend1: ' + error.message);
    } finally {
        setButtonsDisabled(false);
        if (!succeeded) {
            setTopologyRunning(false);
        }
    }
}

document.addEventListener('DOMContentLoaded', () => {
    loadPreview();
});
