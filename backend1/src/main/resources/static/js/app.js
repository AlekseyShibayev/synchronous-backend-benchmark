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

async function loadPreview() {
    const restBox = document.getElementById('preview-rest-json');
    const grpcBox = document.getElementById('preview-grpc-text');
    const restSize = document.getElementById('preview-rest-size');
    const grpcSize = document.getElementById('preview-grpc-size');
    const grpcMethod = document.getElementById('preview-grpc-method');
    if (!restBox || !grpcBox) {
        return;
    }
    restBox.textContent = 'Загрузка примера…';
    grpcBox.textContent = 'Загрузка примера…';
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
        restBox.textContent = data.restJson;
        grpcBox.textContent = data.grpcText;
        restSize.textContent = data.restBytes + ' байт';
        grpcSize.textContent = data.grpcBytes + ' байт';
        grpcMethod.textContent = data.grpcMethod;
    } catch (error) {
        const message = 'Не удалось загрузить пример: ' + error.message;
        restBox.textContent = message;
        grpcBox.textContent = message;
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
