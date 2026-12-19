const errorBox = document.getElementById('error');
const topology = document.getElementById('request-flow');
const protocolLabel = document.getElementById('active-protocol-label');
const DEFAULT_PROTOCOL_LABEL = protocolLabel ? protocolLabel.innerHTML : 'REST / gRPC';
const COUNT_STORAGE_KEY = 'benchmark.count';
const ITEM_COUNT_STORAGE_KEY = 'benchmark.itemCount';

function saveFormValues() {
    try {
        const countInput = document.getElementById('count');
        const itemInput = document.getElementById('item-count');
        if (countInput) {
            sessionStorage.setItem(COUNT_STORAGE_KEY, countInput.value);
        }
        if (itemInput) {
            sessionStorage.setItem(ITEM_COUNT_STORAGE_KEY, itemInput.value);
        }
    } catch (ignored) {
        // Хранилище недоступно — после перезагрузки останутся значения по умолчанию.
    }
}

function restoreFormValues() {
    try {
        const countInput = document.getElementById('count');
        const itemInput = document.getElementById('item-count');
        const savedCount = sessionStorage.getItem(COUNT_STORAGE_KEY);
        const savedItemCount = sessionStorage.getItem(ITEM_COUNT_STORAGE_KEY);
        if (countInput && savedCount !== null) {
            countInput.value = savedCount;
        }
        if (itemInput && savedItemCount !== null) {
            itemInput.value = savedItemCount;
        }
    } catch (ignored) {
        // Хранилище недоступно — используем значения по умолчанию.
    }
}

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
        protocolLabel.innerHTML = DEFAULT_PROTOCOL_LABEL;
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

function formatLocalTime(iso) {
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) {
        return iso;
    }
    const pad = (value) => String(value).padStart(2, '0');
    return `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

function applyLocalTimes(root = document) {
    root.querySelectorAll('.run-time[data-utc]').forEach((cell) => {
        cell.textContent = formatLocalTime(cell.dataset.utc);
    });
}

function historyRowHtml(row) {
    return `<tr>
        <td class="run-time" data-utc="${escapeHtml(row.createdAt)}">${escapeHtml(formatLocalTime(row.createdAt))}</td>
        <td>${escapeHtml(row.requestCount)}</td>
        <td>${escapeHtml(row.itemCount)}</td>
        <td>${escapeHtml(row.durationMs)}</td>
        <td title="${escapeHtml(row.payloadBytes)} байт">${escapeHtml(row.payloadKb)}</td>
    </tr>`;
}

function initHistoryScroll() {
    document.querySelectorAll('.table-wrap[data-protocol]').forEach((wrap) => {
        let loading = false;
        const loadMore = async () => {
            if (loading || wrap.dataset.hasNext !== 'true') {
                return;
            }
            loading = true;
            try {
                const nextCreatedAt = wrap.dataset.nextCreatedAt || '';
                const nextId = wrap.dataset.nextId || '';
                const protocol = wrap.dataset.protocol;
                let url = `/api/history?protocol=${encodeURIComponent(protocol)}&size=10`;
                if (nextCreatedAt && nextId) {
                    url += `&cursorCreatedAt=${encodeURIComponent(nextCreatedAt)}&cursorId=${encodeURIComponent(nextId)}`;
                }
                const response = await fetch(url, {headers: {'Accept': 'application/json'}});
                if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                }
                const data = await response.json();
                const tbody = wrap.querySelector('tbody');
                const emptyRow = tbody.querySelector('.empty');
                if (emptyRow) {
                    emptyRow.remove();
                }
                tbody.insertAdjacentHTML('beforeend', data.rows.map(historyRowHtml).join(''));
                wrap.dataset.nextCreatedAt = data.nextCreatedAt || '';
                wrap.dataset.nextId = data.nextId != null ? String(data.nextId) : '';
                wrap.dataset.hasNext = String(Boolean(data.hasNext && data.nextCreatedAt && data.nextId != null));
            } catch (ignored) {
                // Временная ошибка: оставляем hasNext, чтобы повторить при следующей прокрутке.
            } finally {
                loading = false;
            }
        };
        wrap.addEventListener('scroll', () => {
            if (wrap.scrollTop + wrap.clientHeight >= wrap.scrollHeight - 16) {
                loadMore();
            }
        });
        if (wrap.dataset.hasNext === 'true' && wrap.scrollHeight <= wrap.clientHeight + 1) {
            loadMore();
        }
    });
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

function ellipsisLine() {
    return {ellipsis: true};
}

function buildRestLines(restJson) {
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
    const restGutter = document.getElementById('preview-rest-gutter');
    if (!restBox || !restGutter) {
        return;
    }
    showPreviewMessage(restBox, restGutter, 'Загрузка примера…');
    const itemInput = document.getElementById('item-count');
    const rawItemValue = itemInput ? itemInput.value.trim() : '';
    let previewUrl = '/api/payload-preview';
    if (rawItemValue !== '') {
        const itemCount = Number(rawItemValue);
        if (Number.isInteger(itemCount) && itemCount >= 1 && itemCount <= 1000) {
            previewUrl += '?itemCount=' + encodeURIComponent(itemCount);
        }
    }
    try {
        const response = await fetch(previewUrl, {headers: {'Accept': 'application/json'}});
        if (!response.ok) {
            throw new Error('HTTP ' + response.status);
        }
        const data = await response.json();
        renderPreview(restBox, restGutter, buildRestLines(data.restJson), highlightJsonLine);
    } catch (error) {
        const message = 'Не удалось загрузить пример: ' + error.message;
        showPreviewMessage(restBox, restGutter, message);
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
        if (!Number.isInteger(count) || count < 1 || count > 1000) {
            showError('Количество сообщений должно быть целым числом от 1 до 1000');
            return;
        }
    }

    let itemCount = null;
    if (rawItemValue !== '') {
        itemCount = Number(rawItemValue);
        if (!Number.isInteger(itemCount) || itemCount < 1 || itemCount > 1000) {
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
            showError('Ошибка выполнения запроса: HTTP ' + response.status);
            return;
        }
        succeeded = true;
        saveFormValues();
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
    restoreFormValues();
    loadPreview();
    applyLocalTimes();
    initHistoryScroll();
});
