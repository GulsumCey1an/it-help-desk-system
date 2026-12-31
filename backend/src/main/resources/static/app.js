'use strict';

// Browser client of the REST API (KAN-31). All data shown comes from /api/*.
const state = { users: [], me: null, tickets: [], selectedId: null };
const $ = (id) => document.getElementById(id);

const STATUS_LABEL = { OPEN: 'Open', ASSIGNED: 'Assigned', IN_PROGRESS: 'In progress',
    RESOLVED: 'Resolved', REOPENED: 'Reopened', CLOSED: 'Closed' };
const titleCase = (s) => s.charAt(0) + s.slice(1).toLowerCase();

async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json' };
    if (state.me) headers['X-User-Id'] = String(state.me.id);
    const response = await fetch(path, { ...options, headers });
    const body = response.status === 204 ? null : await response.json().catch(() => null);
    if (!response.ok) {
        const error = new Error(body && body.message ? body.message : `Request failed (${response.status})`);
        error.status = response.status;
        throw error;
    }
    return body;
}

function formatDate(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    return d.toLocaleString('en-GB', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
}

function badge(text, cls) {
    const span = document.createElement('span');
    span.className = `badge ${cls}`;
    span.textContent = text;
    return span;
}

function toast(message) {
    const el = $('toast');
    el.textContent = message;
    el.hidden = false;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => { el.hidden = true; }, 3200);
}

function showView(view) {
    $('viewTickets').hidden = view !== 'tickets';
    $('viewNew').hidden = view !== 'new';
    document.querySelectorAll('.nav-item').forEach((b) => b.classList.toggle('active', b.dataset.view === view));
    if (view === 'new') { $('fTitle').focus(); }
}

async function loadUsers() {
    state.users = await api('/api/users');
    const select = $('userSelect');
    select.innerHTML = '';
    for (const u of state.users) {
        const option = document.createElement('option');
        option.value = u.id;
        option.textContent = `${u.fullName} (${titleCase(u.role.replace('_', ' '))})`;
        select.appendChild(option);
    }
    const remembered = Number(sessionStorageGet('helpdesk.user'));
    const initial = state.users.find((u) => u.id === remembered) || state.users[0];
    select.value = initial.id;
    await switchUser(initial.id);
}

function sessionStorageGet(key) {
    try { return window.sessionStorage.getItem(key); } catch (e) { return null; }
}
function sessionStorageSet(key, value) {
    try { window.sessionStorage.setItem(key, value); } catch (e) { /* storage unavailable */ }
}

async function switchUser(id) {
    state.me = state.users.find((u) => u.id === Number(id));
    sessionStorageSet('helpdesk.user', String(state.me.id));
    $('roleBadge').textContent = titleCase(state.me.role.replace('_', ' '));
    const isRequester = state.me.role === 'END_USER';
    $('listTitle').textContent = state.me.role === 'SUPERVISOR' ? 'All tickets'
        : state.me.role === 'TECHNICIAN' ? 'Tickets assigned to me' : 'My tickets';
    $('listHint').textContent = isRequester ? 'Tickets you submitted, newest first.'
        : 'Tickets you are permitted to see, newest first.';
    $('escalateBtn').hidden = state.me.role !== 'SUPERVISOR';
    closeDrawer();
    await loadTickets();
}

/** CR-01 (KAN-34): supervisor runs the escalation check; the result is the alert to the IT manager. */
async function runEscalation() {
    try {
        const escalated = await api('/api/tickets/escalations', { method: 'POST' });
        toast(escalated.length === 0 ? 'No ticket needed escalation.'
            : `Escalated ${escalated.length} ticket(s): ${escalated.map((t) => t.id).join(', ')}`);
        await loadTickets();
    } catch (e) {
        toast(e.message);
    }
}

/** SR-14 (KAN-24): workload counts by status and priority and the number of overdue tickets, supervisors only. */
async function loadDashboard() {
    const isSupervisor = state.me.role === 'SUPERVISOR';
    $('dashboard').hidden = !isSupervisor;
    if (!isSupervisor) return;
    const [byStatus, byPriority, late] = await Promise.all([
        api('/api/tickets/counts-by-status'), api('/api/tickets/counts-by-priority'), api('/api/tickets/counts-overdue')]);
    const item = (key, label, cls, value) => {
        const box = document.createElement('div');
        box.className = 'count';
        const number = document.createElement('span');
        number.className = 'count-value';
        number.id = `count-${key}`;
        number.textContent = value;
        box.append(badge(label, cls), number);
        return box;
    };
    $('countsStatus').replaceChildren(
        ...Object.entries(byStatus).map(([s, n]) => item(s, STATUS_LABEL[s], `st-${s}`, n)),
        item('OVERDUE', 'Overdue', 'overdue', late.overdue));
    $('countsPriority').replaceChildren(
        ...Object.entries(byPriority).map(([p, n]) => item(p, titleCase(p), `pr-${p}`, n)));
}

async function loadTickets() {
    await loadDashboard();
    const params = new URLSearchParams();
    const status = $('filterStatus').value;
    const priority = $('filterPriority').value;
    if (status) params.set('status', status);
    if (priority) params.set('priority', priority);
    const query = params.toString();
    state.tickets = await api(query ? `/api/tickets?${query}` : '/api/tickets');
    const rows = $('ticketRows');
    rows.innerHTML = '';
    for (const t of state.tickets) {
        const tr = document.createElement('tr');
        tr.dataset.id = t.id;
        if (t.id === state.selectedId) tr.classList.add('selected');
        const cells = [
            [t.id, 'mono'], [t.title, 'title'], [titleCase(t.category), ''], [null, ''], [null, ''],
            [formatDate(t.slaDeadline), ''], [t.requester ? t.requester.fullName : '—', ''],
            [t.assignedTechnician ? t.assignedTechnician.fullName : 'Unassigned', t.assignedTechnician ? '' : 'muted'],
        ];
        cells.forEach(([text, cls], i) => {
            const td = document.createElement('td');
            if (cls) td.className = cls;
            if (i === 2 || i === 6) td.classList.add('opt');
            if (i === 3) td.appendChild(badge(titleCase(t.priority), `pr-${t.priority}`));
            else if (i === 4) td.appendChild(badge(STATUS_LABEL[t.status], `st-${t.status}`));
            else if (i === 5) {
                td.textContent = text;
                if (t.overdue) { td.append(' '); td.appendChild(badge('Overdue', 'overdue')); }
                if (t.escalationCount > 0) { td.append(' '); td.appendChild(badge('Escalated', 'escalated')); }
            }
            else td.textContent = text;
            tr.appendChild(td);
        });
        tr.addEventListener('click', () => openTicket(t.id));
        rows.appendChild(tr);
    }
    $('emptyState').hidden = state.tickets.length > 0;
}

async function openTicket(id) {
    const t = await api(`/api/tickets/${encodeURIComponent(id)}`);
    state.selectedId = t.id;
    document.querySelectorAll('#ticketRows tr').forEach((tr) => tr.classList.toggle('selected', tr.dataset.id === t.id));
    $('dId').textContent = t.id;
    $('dTitle').textContent = t.title;
    const badges = $('dBadges');
    badges.innerHTML = '';
    badges.appendChild(badge(STATUS_LABEL[t.status], `st-${t.status}`));
    badges.appendChild(badge(`${titleCase(t.priority)} priority`, `pr-${t.priority}`));
    $('dRequester').textContent = t.requester.fullName;
    $('dCategory').textContent = titleCase(t.category);
    $('dCreated').textContent = formatDate(t.createdAt);
    $('dDeadline').textContent = formatDate(t.slaDeadline);
    if (t.overdue) { $('dDeadline').append(' '); $('dDeadline').appendChild(badge('Overdue', 'overdue')); }
    if (t.escalationCount > 0) {
        $('dDeadline').append(' ');
        $('dDeadline').appendChild(badge(`Escalated ×${t.escalationCount}`, 'escalated'));
    }
    $('dTech').textContent = t.assignedTechnician ? t.assignedTechnician.fullName : 'Unassigned';
    $('dDescription').textContent = t.description;

    const canClassify = state.me.role === 'SUPERVISOR' && t.status !== 'CLOSED';
    $('classifyBox').hidden = !canClassify;
    $('classifyError').hidden = true;
    if (canClassify) { $('cCategory').value = t.category; $('cPriority').value = t.priority; }

    const isSupervisor = state.me.role === 'SUPERVISOR';
    const canAssign = isSupervisor && (t.status === 'OPEN' || t.status === 'REOPENED');
    const canReassign = isSupervisor && (t.status === 'ASSIGNED' || t.status === 'IN_PROGRESS');
    state.selectedTechnicianId = t.assignedTechnician ? t.assignedTechnician.id : null;
    $('assignBox').hidden = !(canAssign || canReassign);
    $('assignError').hidden = true;
    $('assignTitle').textContent = canReassign ? 'Reassign to another technician' : 'Assign to technician';
    $('assignBtn').textContent = canReassign ? 'Reassign' : 'Assign';
    if (canAssign || canReassign) {
        const select = $('techSelect');
        select.innerHTML = '';
        state.users.filter((u) => u.role === 'TECHNICIAN' && u.id !== state.selectedTechnicianId).forEach((u) => {
            const option = document.createElement('option');
            option.value = u.id;
            option.textContent = u.fullName;
            select.appendChild(option);
        });
    }

    showStatusActions(t);

    const audit = $('dAudit');
    audit.innerHTML = '';
    t.auditTrail.forEach((entry) => {
        const li = document.createElement('li');
        const what = document.createElement('div');
        what.textContent = entry.note;
        const when = document.createElement('div');
        when.className = 'when';
        const transition = entry.previousState ? `${STATUS_LABEL[entry.previousState]} → ${STATUS_LABEL[entry.newState]}` : STATUS_LABEL[entry.newState];
        when.textContent = `${formatDate(entry.timestamp)} · ${entry.performedBy.fullName} · ${transition}`;
        li.append(what, when);
        audit.appendChild(li);
    });
    $('drawer').hidden = false;
    document.body.classList.add('drawer-open');
}

function closeDrawer() {
    state.selectedId = null;
    $('drawer').hidden = true;
    document.body.classList.remove('drawer-open');
    document.querySelectorAll('#ticketRows tr').forEach((tr) => tr.classList.remove('selected'));
}

async function submitTicket(event) {
    event.preventDefault();
    const errorBox = $('formError');
    errorBox.hidden = true;
    const payload = {
        title: $('fTitle').value,
        description: $('fDescription').value,
        category: $('fCategory').value,
        priority: $('fPriority').value,
    };
    try {
        const created = await api('/api/tickets', { method: 'POST', body: JSON.stringify(payload) });
        $('ticketForm').reset();
        $('fPriority').value = 'MEDIUM';
        // Clear list filters so the newly submitted ticket is always visible (KAN-49)
        if ($('filterStatus')) $('filterStatus').value = '';
        if ($('filterPriority')) $('filterPriority').value = '';
        showView('tickets');
        await loadTickets();
        await openTicket(created.id);
        toast(`Ticket ${created.id} submitted`);
    } catch (e) {
        errorBox.textContent = e.message;
        errorBox.hidden = false;
    }
}

/** SR-08, SR-09: offer only the status actions the current user may take; the server checks them again. */
function showStatusActions(t) {
    const isAssignee = state.me.role === 'TECHNICIAN' && t.assignedTechnician && t.assignedTechnician.id === state.me.id;
    const isRequester = t.requester.id === state.me.id;
    const canStart = isAssignee && (t.status === 'ASSIGNED' || t.status === 'REOPENED');
    const canResolve = isAssignee && t.status === 'IN_PROGRESS';
    const canReopen = isRequester && t.status === 'RESOLVED';
    const canClose = (isRequester || state.me.role === 'SUPERVISOR') && t.status === 'RESOLVED';
    $('startBtn').hidden = !canStart;
    $('resolveBtn').hidden = !canResolve;
    $('resolutionField').hidden = !canResolve;
    $('resolutionNote').value = '';
    $('closeTicketBtn').hidden = !canClose;
    $('reopenBtn').hidden = !canReopen;
    $('statusError').hidden = true;
    $('statusBox').hidden = !(canStart || canResolve || canClose);
    $('resolutionInfo').hidden = !t.resolutionNote;
    $('dResolution').textContent = t.resolutionNote || '';
}

async function changeStatus(action, body) {
    const errorBox = $('statusError');
    errorBox.hidden = true;
    try {
        const updated = await api(`/api/tickets/${encodeURIComponent(state.selectedId)}/${action}`, {
            method: 'POST', body: body ? JSON.stringify(body) : undefined,
        });
        await loadTickets();
        await openTicket(updated.id);
        toast(`${updated.id} is now ${STATUS_LABEL[updated.status]}`);
    } catch (e) {
        errorBox.textContent = e.message;
        errorBox.hidden = false;
    }
}

async function assignSelected() {
    const errorBox = $('assignError');
    errorBox.hidden = true;
    try {
        const technicianId = Number($('techSelect').value);
        const updated = state.selectedTechnicianId
            ? await api(`/api/tickets/${encodeURIComponent(state.selectedId)}/reassignment`, {
                method: 'POST', body: JSON.stringify({ technicianId, expectedTechnicianId: state.selectedTechnicianId }),
            })
            : await api(`/api/tickets/${encodeURIComponent(state.selectedId)}/assignment`, {
                method: 'POST', body: JSON.stringify({ technicianId }),
            });
        await loadTickets();
        await openTicket(updated.id);
        toast(`${updated.id} assigned to ${updated.assignedTechnician.fullName}`);
    } catch (e) {
        errorBox.textContent = e.message;
        errorBox.hidden = false;
    }
}

async function classifySelected() {
    const errorBox = $('classifyError');
    errorBox.hidden = true;
    try {
        const updated = await api(`/api/tickets/${encodeURIComponent(state.selectedId)}/classification`, {
            method: 'PUT', body: JSON.stringify({ category: $('cCategory').value, priority: $('cPriority').value }),
        });
        await loadTickets();
        await openTicket(updated.id);
        toast(`${updated.id} reclassified: ${titleCase(updated.category)}, ${titleCase(updated.priority)}`);
    } catch (e) {
        errorBox.textContent = e.message;
        errorBox.hidden = false;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    $('userSelect').addEventListener('change', (e) => switchUser(e.target.value));
    document.querySelectorAll('.nav-item').forEach((b) => b.addEventListener('click', () => showView(b.dataset.view)));
    $('newFromList').addEventListener('click', () => showView('new'));
    $('escalateBtn').addEventListener('click', runEscalation);
    $('cancelNew').addEventListener('click', () => showView('tickets'));
    $('ticketForm').addEventListener('submit', submitTicket);
    $('closeDrawer').addEventListener('click', closeDrawer);
    $('assignBtn').addEventListener('click', assignSelected);
    $('classifyBtn').addEventListener('click', classifySelected);
    $('startBtn').addEventListener('click', () => changeStatus('start'));
    $('resolveBtn').addEventListener('click', () => changeStatus('resolve', { resolutionNote: $('resolutionNote').value }));
    $('reopenBtn').addEventListener('click', () => changeStatus('reopen'));
    $('closeTicketBtn').addEventListener('click', () => changeStatus('close'));
    loadUsers().catch((e) => toast(e.message));
    $('filterStatus').addEventListener('change', () => loadTickets().catch((e) => toast(e.message)));
    $('filterPriority').addEventListener('change', () => loadTickets().catch((e) => toast(e.message)));
    $('clearFiltersBtn').addEventListener('click', () => {
        $('filterStatus').value = '';
        $('filterPriority').value = '';
        loadTickets().catch((e) => toast(e.message));
    });
});
