<%@ include file="includes/header.jsp" %>

<h2 class="mb-4">Owner Dashboard</h2>

<div class="row g-4 mb-4">
    <div class="col-lg-4">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white fw-bold">Quick Actions</div>
            <div class="card-body d-flex flex-column gap-2">
                <a href="<c:url value='/owner/venues/new'/>" class="btn btn-primary">+ Add New Venue</a>
                <a href="<c:url value='/'/>" class="btn btn-outline-secondary">Browse Public Site</a>
                <hr class="my-1">
                <p class="small text-muted mb-0">
                    Venues you create are bookable once you generate hourly slots for a date.
                    Use <strong>Edit</strong> / <strong>Delete</strong> on any venue below to manage it.
                </p>
            </div>
        </div>
    </div>

    <div class="col-lg-8">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white fw-bold">My Venues &amp; Slot Generator</div>
            <div class="card-body">
                <c:forEach var="v" items="${venues}">
                    <div class="border rounded p-3 mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-2 flex-wrap gap-2">
                            <div>
                                <h6 class="mb-0"><c:out value="${v.name()}"/></h6>
                                <small class="text-muted"><c:out value="${v.typeLabel()}"/> &bull; <c:out value="${v.city()}"/> &bull; Rs. <c:out value="${v.hourlyRate()}"/>/hr</small>
                            </div>
                            <div class="d-flex gap-1">
                                <a href="<c:url value='/venues/${v.id()}'/>" class="btn btn-sm btn-outline-secondary">View</a>
                                <a href="<c:url value='/owner/venues/${v.id()}/edit'/>"
                                   class="btn btn-sm btn-outline-primary">Edit</a>
                                <form method="post"
                                      action="<c:url value='/owner/venues/${v.id()}/delete'/>"
                                      class="d-inline"
                                      onsubmit="return confirm('Delete this venue permanently?');">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                                </form>
                            </div>
                        </div>
                        <form method="post" action="<c:url value='/owner/venues/${v.id()}/slots'/>" class="row g-2 align-items-end">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <div class="col-sm-4">
                                <label class="form-label small mb-1">Date</label>
                                <input type="date" name="slotDate" value="${today}" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-sm-3">
                                <label class="form-label small mb-1">Start Hour</label>
                                <input type="number" name="startHour" min="0" max="23" value="9" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-sm-3">
                                <label class="form-label small mb-1">End Hour</label>
                                <input type="number" name="endHour" min="1" max="24" value="21" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-sm-2">
                                <button type="submit" class="btn btn-success btn-sm w-100">Add Slots</button>
                            </div>
                        </form>
                    </div>
                </c:forEach>
                <c:if test="${empty venues}">
                    <p class="text-muted mb-0">No venues created yet. Use the <strong>+ Add New Venue</strong> button to add your first venue.</p>
                </c:if>
            </div>
        </div>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-header bg-white fw-bold">Recent Reservations for My Venues</div>
    <div class="table-responsive">
        <table class="table table-sm table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>Venue</th>
                    <th>Customer</th>
                    <th>Date &amp; Time</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="b" items="${ownerBookings}">
                    <tr>
                        <td><c:out value="${b.venueName()}"/></td>
                        <td><c:out value="${b.userName()}"/></td>
                        <td><c:out value="${b.slotDate()}"/> (<c:out value="${b.startTime()}"/> - <c:out value="${b.endTime()}"/>)</td>
                        <td>
                            <span class="badge ${b.status() == 'CONFIRMED' ? 'bg-success' : 'bg-secondary'}">
                                <c:out value="${b.status()}"/>
                            </span>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ownerBookings}">
                    <tr><td colspan="4" class="text-center py-3 text-muted">No reservations yet.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
