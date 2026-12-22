(function () {
    const state = {
        user: null,
        products: [],
        batches: [],
        inspections: [],
        complaints: [],
        auditLogs: []
    };

    const modals = {
        product: new bootstrap.Modal(document.getElementById('productModal')),
        batch: new bootstrap.Modal(document.getElementById('batchModal')),
        inspection: new bootstrap.Modal(document.getElementById('inspectionModal')),
        complaint: new bootstrap.Modal(document.getElementById('complaintModal')),
        user: new bootstrap.Modal(document.getElementById('userModal'))
    };

    const sectionTitles = {
        overview: 'Overview',
        products: 'Products',
        batches: 'Batches',
        inspections: 'Quality Inspections',
        expiry: 'Expiry Monitor',
        complaints: 'Complaints',
        reports: 'Reports',
        audit: 'Audit Trail',
        users: 'Users'
    };

    document.addEventListener('DOMContentLoaded', init);

    async function init() {
        try {
            const me = await api('/api/auth/me');
            state.user = me;
            await loadAllData();
            applyUserHeader();
            bindEvents();
            switchSection('overview');
        } catch (err) {
            window.location.href = '/login.html';
        }
    }

    function applyUserHeader() {
        document.getElementById('currentUserName').textContent = state.user.fullName;
        const isAdmin = state.user.role === 'ADMIN';
        const isInspector = state.user.role === 'INSPECTOR';

        document.getElementById('currentUserRole').textContent = isAdmin ? 'Administrator' : 'Quality Inspector';
        document.querySelectorAll('.admin-only').forEach(el => el.classList.toggle('d-none', !isAdmin));
        document.querySelectorAll('.inspector-only').forEach(el => el.classList.toggle('d-none', !isInspector));
        document.getElementById('navUsers').classList.toggle('d-none', !isAdmin);
    }

    function bindEvents() {
        document.querySelectorAll('#sidebarNav .nav-link').forEach(link => {
            link.addEventListener('click', () => switchSection(link.dataset.section));
        });

        document.getElementById('overviewViewBatchesBtn').addEventListener('click', () => switchSection('batches'));
        document.getElementById('overviewViewAuditBtn').addEventListener('click', () => switchSection('audit'));

        document.getElementById('logoutBtn').addEventListener('click', async () => {
            await fetch('/api/auth/logout', { method: 'POST' });
            window.location.href = '/login.html';
        });

        // Products
        document.getElementById('productSearchBtn').addEventListener('click', loadProducts);
        document.getElementById('productSearchInput').addEventListener('keyup', (e) => {
            if (e.key === 'Enter') loadProducts();
        });
        document.getElementById('addProductBtn').addEventListener('click', () => openProductModal());
        document.getElementById('productForm').addEventListener('submit', saveProduct);

        // Batches
        document.getElementById('batchStatusFilter').addEventListener('change', loadBatches);
        document.getElementById('addBatchBtn').addEventListener('click', openBatchModal);
        document.getElementById('batchForm').addEventListener('submit', saveBatch);

        // Inspections
        document.getElementById('openInspectionModalBtn').addEventListener('click', openInspectionModal);
        document.getElementById('inspectionResult').addEventListener('change', (e) => {
            if (e.target.value === 'PASSED') {
                document.getElementById('potencyPass').checked = true;
                document.getElementById('packagingPass').checked = true;
                document.getElementById('visualPass').checked = true;
            }
        });
        document.getElementById('inspectionForm').addEventListener('submit', submitInspection);

        // Complaints
        document.getElementById('addComplaintBtn').addEventListener('click', openComplaintModal);
        document.getElementById('complaintForm').addEventListener('submit', saveComplaint);

        // Users
        document.getElementById('addUserBtn').addEventListener('click', () => {
            document.getElementById('userForm').reset();
            modals.user.show();
        });
        document.getElementById('userForm').addEventListener('submit', saveUser);
    }

    async function switchSection(section) {
        document.querySelectorAll('#sidebarNav .nav-link').forEach(link => {
            link.classList.toggle('active', link.dataset.section === section);
        });
        document.querySelectorAll('.app-section').forEach(sec => {
            sec.classList.toggle('d-none', sec.id !== 'section-' + section);
        });
        document.getElementById('pageTitle').textContent = sectionTitles[section] || 'PharmaTrack';

        if (section === 'overview' || section === 'reports') {
            await loadReports();
        }
        if (section === 'expiry') {
            await loadExpiry();
        }
        if (section === 'users' && state.user.role === 'ADMIN') {
            await loadUsers();
        }
    }

    async function loadAllData() {
        await Promise.all([
            loadProducts(),
            loadBatches(),
            loadInspections(),
            loadComplaints(),
            loadAuditLogs(),
            loadReports(),
            loadExpiry()
        ]);
    }

    async function loadProducts() {
        const q = document.getElementById('productSearchInput').value.trim();
        const url = q ? '/api/products?search=' + encodeURIComponent(q) : '/api/products';
        state.products = await api(url);
        renderProducts();
    }

    function renderProducts() {
        const isAdmin = state.user.role === 'ADMIN';
        const tbody = document.querySelector('#productsTable tbody');
        tbody.innerHTML = state.products.length === 0
            ? '<tr><td colspan="7" class="text-center text-muted py-4">No medicines found.</td></tr>'
            : state.products.map(p => `
                <tr data-product-code="${esc(p.productCode)}">
                    <td class="fw-semibold">${esc(p.productCode)}</td>
                    <td>${esc(p.name)}</td>
                    <td>${esc(p.category)}</td>
                    <td>${esc(p.dosageForm)} · ${esc(p.strength)}</td>
                    <td>${esc(p.manufacturer)}</td>
                    <td>${esc(p.storageCondition)}</td>
                    ${isAdmin ? `
                    <td class="text-end">
                        <button class="btn btn-outline-secondary btn-sm me-1" onclick="window._editProduct(${p.id})">Edit</button>
                        <button class="btn btn-outline-danger btn-sm" onclick="window._deleteProduct(${p.id})">Delete</button>
                    </td>` : ''}
                </tr>
            `).join('');
    }

    function openProductModal(product) {
        document.getElementById('productForm').reset();
        document.getElementById('productId').value = product ? product.id : '';
        document.getElementById('productModalTitle').textContent = product ? 'Edit Medicine' : 'Add Medicine';
        if (product) {
            document.getElementById('productCode').value = product.productCode;
            document.getElementById('productName').value = product.name;
            document.getElementById('productCategory').value = product.category;
            document.getElementById('productDosageForm').value = product.dosageForm;
            document.getElementById('productStrength').value = product.strength;
            document.getElementById('productManufacturer').value = product.manufacturer;
            document.getElementById('productStorageCondition').value = product.storageCondition;
        }
        modals.product.show();
    }

    async function saveProduct(e) {
        e.preventDefault();
        const id = document.getElementById('productId').value;
        const payload = {
            productCode: document.getElementById('productCode').value.trim(),
            name: document.getElementById('productName').value.trim(),
            category: document.getElementById('productCategory').value.trim(),
            dosageForm: document.getElementById('productDosageForm').value.trim(),
            strength: document.getElementById('productStrength').value.trim(),
            manufacturer: document.getElementById('productManufacturer').value.trim(),
            storageCondition: document.getElementById('productStorageCondition').value.trim()
        };
        try {
            if (id) {
                await api('/api/products/' + id, { method: 'PUT', body: JSON.stringify(payload) });
                showAlert('Medicine updated successfully.', 'success');
            } else {
                await api('/api/products', { method: 'POST', body: JSON.stringify(payload) });
                showAlert('Medicine added successfully.', 'success');
            }
            modals.product.hide();
            await loadProducts();
            await loadReports();
            await loadAuditLogs();
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    }

    window._editProduct = function (id) {
        const product = state.products.find(p => p.id === id);
        if (product) openProductModal(product);
    };

    window._deleteProduct = async function (id) {
        try {
            await api('/api/products/' + id, { method: 'DELETE' });
            showAlert('Medicine deleted.', 'success');
            await loadProducts();
            await loadReports();
            await loadAuditLogs();
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    };

    async function loadBatches() {
        const filter = document.getElementById('batchStatusFilter').value;
        const url = filter ? '/api/batches?status=' + encodeURIComponent(filter) : '/api/batches';
        state.batches = await api(url);
        renderBatches();
    }

    function renderBatches() {
        const tbody = document.querySelector('#batchesTable tbody');
        tbody.innerHTML = state.batches.length === 0
            ? '<tr><td colspan="9" class="text-center text-muted py-4">No batches found.</td></tr>'
            : state.batches.map(b => {
                const canShowRelease = b.distributionStatus !== 'RELEASED';
                return `
                <tr data-batch-number="${esc(b.batchNumber)}">
                    <td class="fw-semibold">${esc(b.batchNumber)}</td>
                    <td>${esc(b.product.name)} <span class="text-muted small">(${esc(b.product.productCode)})</span></td>
                    <td>${b.quantity.toLocaleString()}</td>
                    <td>${esc(b.manufacturingDate)}</td>
                    <td>${esc(b.expiryDate)}</td>
                    <td>${esc(b.facility)}</td>
                    <td>${statusPill(b.status)}</td>
                    <td>${statusPill(b.distributionStatus)}</td>
                    <td class="text-end">
                        ${canShowRelease
                            ? `<button class="btn btn-outline-primary btn-sm release-batch-btn" onclick="window._releaseBatch(${b.id})">Release</button>`
                            : '<span class="text-muted small">Dispatched</span>'}
                    </td>
                </tr>`;
            }).join('');

        const overviewTbody = document.querySelector('#overviewBatchesTable tbody');
        overviewTbody.innerHTML = state.batches.slice(0, 5).map(b => `
            <tr>
                <td class="fw-semibold">${esc(b.batchNumber)}</td>
                <td>${esc(b.product.name)}</td>
                <td>${esc(b.expiryDate)}</td>
                <td>${statusPill(b.status)}</td>
                <td>${statusPill(b.distributionStatus)}</td>
            </tr>
        `).join('');
    }

    function openBatchModal() {
        document.getElementById('batchForm').reset();
        const select = document.getElementById('batchProductId');
        select.innerHTML = state.products.map(p =>
            `<option value="${p.id}">${esc(p.productCode)} - ${esc(p.name)} (${esc(p.strength)})</option>`
        ).join('');

        const today = new Date();
        const nextYear = new Date(today);
        nextYear.setFullYear(today.getFullYear() + 1);
        document.getElementById('batchManufacturingDate').value = today.toISOString().slice(0, 10);
        document.getElementById('batchExpiryDate').value = nextYear.toISOString().slice(0, 10);
        modals.batch.show();
    }

    async function saveBatch(e) {
        e.preventDefault();
        const payload = {
            batchNumber: document.getElementById('batchNumber').value.trim(),
            productId: Number(document.getElementById('batchProductId').value),
            quantity: Number(document.getElementById('batchQuantity').value),
            manufacturingDate: document.getElementById('batchManufacturingDate').value,
            expiryDate: document.getElementById('batchExpiryDate').value,
            facility: document.getElementById('batchFacility').value.trim()
        };
        try {
            await api('/api/batches', { method: 'POST', body: JSON.stringify(payload) });
            modals.batch.hide();
            showAlert('Manufacturing batch registered.', 'success');
            await loadBatches();
            await loadReports();
            await loadAuditLogs();
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    }

    window._releaseBatch = async function (batchId) {
        try {
            const updated = await api('/api/batches/' + batchId + '/distribute', { method: 'POST' });
            showAlert('Batch ' + updated.batchNumber + ' released for distribution.', 'success');
            await loadBatches();
            await loadReports();
            await loadAuditLogs();
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    };

    async function loadInspections() {
        state.inspections = await api('/api/inspections');
        const tbody = document.querySelector('#inspectionsTable tbody');
        tbody.innerHTML = state.inspections.length === 0
            ? '<tr><td colspan="7" class="text-center text-muted py-4">No quality inspections recorded.</td></tr>'
            : state.inspections.map(i => `
                <tr>
                    <td class="fw-semibold">${esc(i.batch.batchNumber)}</td>
                    <td>${esc(i.batch.product.name)}</td>
                    <td>${esc(i.inspectorName)}</td>
                    <td>${statusPill(i.result)}</td>
                    <td class="small">
                        Potency: ${i.potencyPass ? 'OK' : 'Fail'} ·
                        Packaging: ${i.packagingPass ? 'OK' : 'Fail'} ·
                        Visual: ${i.visualPass ? 'OK' : 'Fail'}
                    </td>
                    <td>${esc(i.remarks || '-')}</td>
                    <td class="small text-muted">${formatDateTime(i.inspectedAt)}</td>
                </tr>
            `).join('');
    }

    function openInspectionModal() {
        const select = document.getElementById('inspectionBatchId');
        const eligible = state.batches.filter(b => b.distributionStatus !== 'RELEASED');
        select.innerHTML = eligible.map(b =>
            `<option value="${b.id}">${esc(b.batchNumber)} - ${esc(b.product.name)} [${formatLabel(b.status)}]</option>`
        ).join('');
        document.getElementById('inspectionRemarks').value = '';
        document.getElementById('inspectionResult').value = 'PASSED';
        document.getElementById('potencyPass').checked = true;
        document.getElementById('packagingPass').checked = true;
        document.getElementById('visualPass').checked = true;
        modals.inspection.show();
    }

    async function submitInspection(e) {
        e.preventDefault();
        const payload = {
            batchId: Number(document.getElementById('inspectionBatchId').value),
            result: document.getElementById('inspectionResult').value,
            potencyPass: document.getElementById('potencyPass').checked,
            packagingPass: document.getElementById('packagingPass').checked,
            visualPass: document.getElementById('visualPass').checked,
            remarks: document.getElementById('inspectionRemarks').value.trim()
        };
        try {
            const saved = await api('/api/inspections', { method: 'POST', body: JSON.stringify(payload) });
            modals.inspection.hide();
            showAlert('Inspection recorded for batch ' + saved.batch.batchNumber + ' (' + saved.result + ').', 'success');
            await Promise.all([loadInspections(), loadBatches(), loadReports(), loadAuditLogs(), loadExpiry()]);
        } catch (err) {
            modals.inspection.hide();
            showAlert(err.message, 'danger');
        }
    }

    async function loadExpiry() {
        const data = await api('/api/expiry?days=30');
        renderExpiryTable('#expiredBatchesTable tbody', data.expiredBatches);
        renderExpiryTable('#expiringSoonTable tbody', data.expiringSoonBatches);
    }

    function renderExpiryTable(selector, rows) {
        const tbody = document.querySelector(selector);
        tbody.innerHTML = rows.length === 0
            ? '<tr><td colspan="6" class="text-center text-muted py-3">No batches in this category.</td></tr>'
            : rows.map(b => `
                <tr>
                    <td class="fw-semibold">${esc(b.batchNumber)}</td>
                    <td>${esc(b.product.name)}</td>
                    <td>${esc(b.expiryDate)}</td>
                    <td>${statusPill(b.status)}</td>
                    <td>${statusPill(b.distributionStatus)}</td>
                    <td class="text-end">
                        ${b.distributionStatus !== 'BLOCKED'
                            ? `<button class="btn btn-outline-danger btn-sm" onclick="window._quarantineBatch(${b.id})">Quarantine</button>`
                            : '<span class="text-muted small">Blocked</span>'}
                    </td>
                </tr>
            `).join('');
    }

    window._quarantineBatch = async function (batchId) {
        try {
            const updated = await api('/api/expiry/' + batchId + '/quarantine', { method: 'POST' });
            showAlert('Batch ' + updated.batchNumber + ' quarantined and blocked from distribution.', 'warning');
            await Promise.all([loadExpiry(), loadBatches(), loadReports(), loadAuditLogs()]);
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    };

    async function loadComplaints() {
        state.complaints = await api('/api/complaints');
        const tbody = document.querySelector('#complaintsTable tbody');
        tbody.innerHTML = state.complaints.length === 0
            ? '<tr><td colspan="7" class="text-center text-muted py-4">No complaints logged.</td></tr>'
            : state.complaints.map(c => `
                <tr>
                    <td class="fw-semibold">${esc(c.complaintCode)}</td>
                    <td>${esc(c.product.name)}${c.batch ? ' <span class="text-muted small">(' + esc(c.batch.batchNumber) + ')</span>' : ''}</td>
                    <td>${statusPill(c.severity)}</td>
                    <td>${esc(c.reportedBy)}</td>
                    <td class="small">${esc(c.description)}</td>
                    <td>${statusPill(c.status)}</td>
                    <td class="text-end">
                        ${c.status !== 'RESOLVED'
                            ? `<button class="btn btn-outline-success btn-sm" onclick="window._resolveComplaint(${c.id})">Mark Resolved</button>`
                            : '<span class="text-muted small">Closed</span>'}
                    </td>
                </tr>
            `).join('');
    }

    function openComplaintModal() {
        document.getElementById('complaintForm').reset();
        document.getElementById('complaintProductId').innerHTML = state.products.map(p =>
            `<option value="${p.id}">${esc(p.productCode)} - ${esc(p.name)}</option>`
        ).join('');
        document.getElementById('complaintBatchId').innerHTML = '<option value="">None</option>' +
            state.batches.map(b => `<option value="${b.id}">${esc(b.batchNumber)}</option>`).join('');
        document.getElementById('complaintReportedBy').value = state.user ? state.user.fullName : '';
        modals.complaint.show();
    }

    async function saveComplaint(e) {
        e.preventDefault();
        const batchVal = document.getElementById('complaintBatchId').value;
        const payload = {
            productId: Number(document.getElementById('complaintProductId').value),
            batchId: batchVal ? Number(batchVal) : null,
            severity: document.getElementById('complaintSeverity').value,
            reportedBy: document.getElementById('complaintReportedBy').value.trim(),
            description: document.getElementById('complaintDescription').value.trim()
        };
        try {
            await api('/api/complaints', { method: 'POST', body: JSON.stringify(payload) });
            modals.complaint.hide();
            showAlert('Complaint logged successfully.', 'success');
            await Promise.all([loadComplaints(), loadReports(), loadAuditLogs()]);
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    }

    window._resolveComplaint = async function (id) {
        try {
            await api('/api/complaints/' + id + '/status', {
                method: 'PUT',
                body: JSON.stringify({ status: 'RESOLVED', resolutionNotes: 'Reviewed and resolved by quality team' })
            });
            showAlert('Complaint marked as resolved.', 'success');
            await Promise.all([loadComplaints(), loadReports(), loadAuditLogs()]);
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    };

    async function loadReports() {
        const rep = await api('/api/reports/summary');
        document.getElementById('kpiProducts').textContent = rep.totalProducts;
        document.getElementById('kpiPending').textContent = rep.pendingBatches;
        document.getElementById('kpiPassRate').textContent = rep.inspectionPassRate + '%';
        document.getElementById('kpiExpired').textContent = rep.expiredBatches;

        document.getElementById('repTotalBatches').textContent = rep.totalBatches;
        document.getElementById('repApprovedBatches').textContent = rep.approvedBatches;
        document.getElementById('repRejectedBatches').textContent = rep.rejectedBatches;
        document.getElementById('repOpenComplaints').textContent = rep.openComplaints;

        document.querySelector('#reportInspectionSummaryTable tbody').innerHTML = `
            <tr><td>Total Inspections</td><td class="text-end fw-semibold">${rep.totalInspections}</td></tr>
            <tr><td>Passed Inspections</td><td class="text-end fw-semibold text-success">${rep.passedInspections}</td></tr>
            <tr><td>Failed Inspections</td><td class="text-end fw-semibold text-danger">${rep.failedInspections}</td></tr>
            <tr><td>Pass Rate</td><td class="text-end fw-semibold">${rep.inspectionPassRate}%</td></tr>
            <tr><td>Released for Distribution</td><td class="text-end fw-semibold">${rep.releasedBatches}</td></tr>
        `;

        const catEntries = Object.entries(rep.batchesByCategory || {});
        document.querySelector('#reportCategoryTable tbody').innerHTML = catEntries.length === 0
            ? '<tr><td class="text-muted">No category data</td></tr>'
            : catEntries.map(([cat, count]) =>
                `<tr><td>${esc(cat)}</td><td class="text-end fw-semibold">${count}</td></tr>`
            ).join('');
    }

    async function loadAuditLogs() {
        state.auditLogs = await api('/api/audit-logs');
        document.querySelector('#auditLogsTable tbody').innerHTML = state.auditLogs.map(a => `
            <tr>
                <td class="small text-muted">${formatDateTime(a.createdAt)}</td>
                <td class="fw-medium">${esc(a.actorUsername)}</td>
                <td><span class="badge bg-light text-dark border">${esc(a.actorRole)}</span></td>
                <td>${esc(a.entityType)} · <strong>${esc(a.entityRef)}</strong></td>
                <td>${esc(a.action)}</td>
                <td class="small">${a.previousValue ? esc(a.previousValue) + ' → ' : ''}${esc(a.newValue || '-')}</td>
                <td class="small text-muted">${esc(a.details || '')}</td>
            </tr>
        `).join('');

        document.querySelector('#overviewAuditTable tbody').innerHTML = state.auditLogs.slice(0, 5).map(a => `
            <tr>
                <td class="fw-medium">${esc(a.actorUsername)}</td>
                <td class="small">${esc(a.action)}</td>
                <td class="small text-muted">${esc(a.entityRef)}</td>
            </tr>
        `).join('');
    }

    async function loadUsers() {
        const users = await api('/api/users');
        document.querySelector('#usersTable tbody').innerHTML = users.map(u => `
            <tr>
                <td class="fw-semibold">${esc(u.username)}</td>
                <td>${esc(u.fullName)}</td>
                <td>${esc(u.email)}</td>
                <td>${esc(u.role)}</td>
                <td>${statusPill(u.active ? 'ACTIVE' : 'INACTIVE')}</td>
                <td class="text-end">
                    ${u.username !== state.user.username
                        ? `<button class="btn btn-outline-secondary btn-sm" onclick="window._toggleUser(${u.id})">${u.active ? 'Disable' : 'Enable'}</button>`
                        : '<span class="text-muted small">Current</span>'}
                </td>
            </tr>
        `).join('');
    }

    async function saveUser(e) {
        e.preventDefault();
        const payload = {
            username: document.getElementById('newUsername').value.trim(),
            password: document.getElementById('newPassword').value,
            fullName: document.getElementById('newFullName').value.trim(),
            email: document.getElementById('newEmail').value.trim(),
            role: document.getElementById('newRole').value
        };
        try {
            await api('/api/users', { method: 'POST', body: JSON.stringify(payload) });
            modals.user.hide();
            showAlert('User account created.', 'success');
            await Promise.all([loadUsers(), loadAuditLogs()]);
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    }

    window._toggleUser = async function (id) {
        try {
            await api('/api/users/' + id + '/toggle-active', { method: 'PUT' });
            showAlert('User status updated.', 'success');
            await Promise.all([loadUsers(), loadAuditLogs()]);
        } catch (err) {
            showAlert(err.message, 'danger');
        }
    };

    async function api(url, options = {}) {
        const res = await fetch(url, {
            headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
            ...options
        });
        if (res.status === 401) {
            window.location.href = '/login.html';
            throw new Error('Authentication required');
        }
        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            throw new Error(err.message || 'Operation failed');
        }
        return res.json();
    }

    function showAlert(message, type) {
        const el = document.getElementById('appAlert');
        el.className = 'alert alert-' + type + ' alert-dismissible fade show mb-3';
        el.innerHTML = `<span>${esc(message)}</span><button type="button" class="btn-close" data-bs-dismiss="alert"></button>`;
        el.classList.remove('d-none');
    }

    function statusPill(value) {
        const key = String(value || '').toLowerCase();
        const cls = key === 'pending_inspection' ? 'pending' : key;
        return `<span class="status-pill pill-${cls}">${esc(formatLabel(value))}</span>`;
    }

    function formatLabel(value) {
        if (!value) return '';
        return String(value).replace(/_/g, ' ').replace(/\b\w/g, c => c.toUpperCase()).replace(/\B\w+/g, s => s.toLowerCase());
    }

    function formatDateTime(dt) {
        if (!dt) return '-';
        return String(dt).replace('T', ' ').substring(0, 16);
    }

    function esc(str) {
        if (str === null || str === undefined) return '';
        return String(str)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
    }
})();
