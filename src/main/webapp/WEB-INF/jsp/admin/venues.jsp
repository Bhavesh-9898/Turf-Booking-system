<%@ include file="../includes/header.jsp" %>

<div class="d-flex justify-content-between align-items-center flex-wrap mb-4">
    <div>
        <h2 class="mb-0">Manage Venues</h2>
        <p class="text-muted mb-0">Full CRUD for the main data set (admin only).</p>
    </div>
    <div class="d-flex gap-2">
        <a href="<c:url value='/admin/bookings'/>" class="btn btn-outline-secondary">All Bookings</a>
        <a href="<c:url value='/admin/venues/new'/>" class="btn btn-primary">+ Add Venue</a>
    </div>
</div>

<form method="get" action="<c:url value='/admin/venues'/>" class="card card-body shadow-sm mb-4">
    <div class="row g-2 align-items-end">
        <div class="col-md-4">
            <label class="form-label small mb-1">Venue Type</label>
            <select name="type" class="form-select">
                <option value="">All Types</option>
                <c:forEach var="t" items="${venueTypes}">
                    <option value="${t}" ${selectedType == t ? 'selected' : ''}>
                        <c:out value="${t.displayName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-5">
            <label class="form-label small mb-1">City</label>
            <input type="text" name="city" class="form-control"
                   placeholder="e.g. Pune" value="<c:out value='${selectedCity}'/>">
        </div>
        <div class="col-md-3">
            <button type="submit" class="btn btn-outline-primary w-100">Filter</button>
        </div>
    </div>
</form>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>#</th>
                <th>Venue</th>
                <th>Type</th>
                <th>City</th>
                <th>Rate</th>
                <th>Status</th>
                <th>Owner</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="v" items="${venues}">
                <tr>
                    <td class="text-muted">${v.id()}</td>
                    <td>
                        <div class="fw-semibold"><c:out value="${v.name()}"/></div>
                        <div class="small text-muted"><c:out value="${v.address()}"/></div>
                    </td>
                    <td><c:out value="${v.typeLabel()}"/></td>
                    <td><c:out value="${v.city()}"/></td>
                    <td>Rs. <c:out value="${v.hourlyRate()}"/></td>
                    <td>
                        <span class="badge ${v.active() ? 'bg-success' : 'bg-secondary'}">
                            ${v.active() ? 'Active' : 'Inactive'}
                        </span>
                    </td>
                    <td class="small"><c:out value="${v.ownerName()}"/></td>
                    <td class="text-end text-nowrap">
                        <a href="<c:url value='/venues/${v.id()}'/>"
                           class="btn btn-sm btn-outline-secondary">View</a>
                        <a href="<c:url value='/admin/slots?venueId=${v.id()}'/>"
                           class="btn btn-sm btn-outline-info">Slots</a>
                        <a href="<c:url value='/admin/venues/${v.id()}/edit'/>"
                           class="btn btn-sm btn-outline-primary">Edit</a>

                        <form method="post" action="<c:url value='/admin/venues/${v.id()}/toggle'/>"
                              class="d-inline">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-sm btn-outline-dark">
                                ${v.active() ? 'Deactivate' : 'Activate'}
                            </button>
                        </form>

                        <form method="post" action="<c:url value='/admin/venues/${v.id()}/delete'/>"
                              class="d-inline"
                              onsubmit="return confirm('Delete this venue permanently?');">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty venues}">
                <tr>
                    <td colspan="8" class="text-center py-4 text-muted">
                        No venues found. Use "+ Add Venue" to create one.
                    </td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
