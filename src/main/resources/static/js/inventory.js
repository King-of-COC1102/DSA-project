const out = document.getElementById('output');

async function callApi(url, method = 'GET', body = null) {
    try {
        const options = { method, headers: { 'Content-Type': 'application/json' } };
        if (body) options.body = JSON.stringify(body);
        const res = await fetch(url, options);
        if (res.status === 204) {
            out.textContent = '204 No Content (Hiện không có mặt hàng nào bị thiếu!)';
            return;
        }
        const text = await res.text();
        try {
            out.textContent = `HTTP ${res.status}\n` + JSON.stringify(JSON.parse(text), null, 2);
        } catch {
            out.textContent = `HTTP ${res.status}\n` + text;
        }
    } catch (err) {
        out.textContent = 'Lỗi kết nối: ' + err;
    }
}

function getTopShortage() {
    callApi('/api/inventory/shortages/top');
}

function addItem() {
    callApi('/api/inventory/items', 'POST', {
        id: document.getElementById('addId').value,
        name: document.getElementById('addName').value,
        unit: document.getElementById('addUnit').value,
        quantity: Number(document.getElementById('addQty').value),
        minThreshold: Number(document.getElementById('addMin').value)
    });
}

function recordMovement() {
    callApi('/api/inventory/movements', 'POST', {
        movementId: document.getElementById('movId').value,
        itemId: document.getElementById('movItemId').value,
        delta: Number(document.getElementById('movDelta').value),
        reason: document.getElementById('movReason').value,
        actorId: document.getElementById('movActor').value
    });
}

function createCount() {
    callApi('/api/inventory/counts', 'POST', {
        taskId: document.getElementById('cntTaskId').value,
        itemId: document.getElementById('cntItemId').value,
        employeeId: document.getElementById('cntEmpId').value
    });
}

function submitCount() {
    const taskId = document.getElementById('subTaskId').value;
    callApi(`/api/inventory/counts/${encodeURIComponent(taskId)}/submit`, 'POST', {
        employeeId: document.getElementById('subEmpId').value,
        countedQuantity: Number(document.getElementById('subQty').value)
    });
}

function approveCount() {
    const taskId = document.getElementById('appTaskId').value;
    callApi(`/api/inventory/counts/${encodeURIComponent(taskId)}/approve`, 'POST');
}
function saveSnapshot() {
    callApi('/api/inventory/save', 'POST');
}