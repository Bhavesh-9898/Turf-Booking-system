<%@ include file="../includes/header.jsp" %>

<div class="d-flex justify-content-between align-items-center flex-wrap mb-4">
    <div>
        <h2 class="mb-0">Manage Time Slots</h2>
        <p class="text-muted mb-0">Create, edit and delete hourly slots for any venue.</p>
    </div>
    <a href="<c:url value='/admin/venues'/>" class="btn btn-outline-secondary">Back to Venues</a>
</div>

<c:choose>
    <c:when test="${empty venues}">
        <div class="alert alert-warning">
            No venues exist yet. <a href="<c:url value='/admin/venues/new'/>">Create a venue first</a>.
        </div>
    </c:when>
    <c:otherwise>
        <form method="get" action="<c:url value='/admin/slots'/>" class="card card-body shadow-sm mb-4">
            <div class="row g-2 align-items-end">
                <div class="col-md-5">
                    <label class="form-label small mb-1">Venue</label>
                    <select name="venueId" class="form-select">
                        <c:forEach var="v" items="${venues}">
                            <option value="${v.id()}" ${v.id() == selectedVenueId ? 'selected' : ''}>
                                <c:out value="${v.name()}"/> (<c:out value="${v.city()}"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label small mb-1">Date</label>
                    <input type="date" name="date" class="form-control" value="${selectedDate}" required>
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-outline-primary w-100">Load Slots</button>
                </div>
            </div>
        </form>

        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card shadow-sm mb-4">
                    <div class="card-header bg-white fw-bold">Add Single Slot</div>
                    <div class="card-body">
                        <form:form modelAttribute="slotForm" method="post"
                                   action="${pageContext.request.contextPath}/admin/slots">
                            <input type="hidden" name="venueId" value="${selectedVenueId}"/>
                            <input type="hidden" name="slotDate" value="${selectedDate}"/>
                            <form:errors path="slotDate" cssClass="text-danger small d-block"/>
                            <div class="row g-2">
                                <div class="col-6">
                                    <label class="form-label small mb-1" for="startHour">Start Hour</label>
                                    <input type="number" id="startHour" name="startHour" min="0" max="23"
                                           value="${slotForm.startHour}" class="form-control" required>
                                    <form:errors path="startHour" cssClass="text-danger small d-block"/>
                                </div>
                                <div class="col-6">
                                    <label class="form-label small mb-1" for="endHour">End Hour</label>
                                    <input type="number" id="endHour" name="endHour" min="1" max="24"
                                           value="${slotForm.endHour}" class="form-control" required>
                                    <form:errors path="endHour" cssClass="text-danger small d-block"/>
                                </div>
                                <div class="col-12">
                                    <label class="form-label small mb-1" for="price">Price (Rs.)</label>
                                    <input type="number" step="0.01" min="0.01" id="price" name="price"
                                           value="${slotForm.price}" class="form-control" required>
                                    <form:errors path="price" cssClass="text-danger small d-block"/>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary w-100 mt-3">Create Slot</button>
                        </form:form>
                    </div>
                </div>

                <div class="card shadow-sm">
                    <div class="card-header bg-white fw-bold">Generate Hourly Slots</div>
                    <div class="card-body">
                        <form method="post" action="<c:url value='/admin/slots/generate'/>"
                              class="row g-2 align-items-end">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <input type="hidden" name="venueId" value="${selectedVenueId}"/>
                            <input type="hidden" name="slotDate" value="${selectedDate}"/>
                            <div class="col-6">
                                <label class="form-label small mb-1">From (hour)</label>
                                <input type="number" name="startHour" min="0" max="23" value="9"
                                       class="form-control" required>
                            </div>
                            <div class="col-6">
                                <label class="form-label small mb-1">To (hour)</label>
                                <input type="number" name="endHour" min="1" max="24" value="21"
                                       class="form-control" required>
                            </div>
                            <div class="col-12 mt-3">
                                <button type="submit" class="btn btn-success w-100">Generate</button>
                            </div>
                        </form>
                        <p class="small text-muted mb-0 mt-2">
                            Existing start times are skipped, so this is safe to re-run.
                        </p>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
                <div class="card shadow-sm">
                    <div class="card-header bg-white fw-bold">
                        Slots for <c:out value="${selectedVenueName}"/> on <c:out value="${selectedDate}"/>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                            <tr>
                                <th>#</th>
                                <th>Time</th>
                                <th>Price</th>
                                <th>Status</th>
                                <th class="text-end">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="s" items="${slots}">
                                <tr>
                                    <td class="text-muted">${s.id()}</td>
                                    <td><c:out value="${s.startTime()}"/> - <c:out value="${s.endTime()}"/></td>
                                    <td>Rs. <c:out value="${s.price()}"/></td>
                                    <td>
                                        <span class="badge ${s.available() ? 'bg-success' : 'bg-secondary'}">
                                            ${s.available() ? 'Available' : 'Booked'}
                                        </span>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <a href="<c:url value='/admin/slots/${s.id()}/edit'/>"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <form method="post"
                                              action="<c:url value='/admin/slots/${s.id()}/delete'/>"
                                              class="d-inline"
                                              onsubmit="return confirm('Delete this slot?');">
                                            <input type="hidden" name="${_csrf.parameterName}"
                                                   value="${_csrf.token}"/>
                                            <button type="submit" class="btn btn-sm btn-outline-danger">
                                                Delete
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty slots}">
                                <tr>
                                    <td colspan="5" class="text-center py-4 text-muted">
                                        No slots for this date. Create one or generate hourly slots.
                                    </td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="../includes/footer.jsp" %>
