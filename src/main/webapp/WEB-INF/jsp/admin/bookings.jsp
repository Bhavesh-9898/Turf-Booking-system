<%@ include file="../includes/header.jsp" %>

<div class="d-flex justify-content-between align-items-center flex-wrap mb-4">
    <div>
        <h2 class="mb-0">All Reservations</h2>
        <p class="text-muted mb-0">Every booking across all venues.</p>
    </div>
    <a href="<c:url value='/admin/venues'/>" class="btn btn-outline-secondary">Back to Venues</a>
</div>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>#</th>
                <th>Venue</th>
                <th>Customer</th>
                <th>Date</th>
                <th>Time</th>
                <th>Price</th>
                <th>Status</th>
                <th class="text-end">Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="b" items="${bookings}">
                <tr>
                    <td class="text-muted">${b.id()}</td>
                    <td>
                        <div class="fw-semibold"><c:out value="${b.venueName()}"/></div>
                        <div class="small text-muted"><c:out value="${b.venueCity()}"/></div>
                    </td>
                    <td><c:out value="${b.userName()}"/></td>
                    <td><c:out value="${b.slotDate()}"/></td>
                    <td><c:out value="${b.startTime()}"/> - <c:out value="${b.endTime()}"/></td>
                    <td>Rs. <c:out value="${b.price()}"/></td>
                    <td>
                        <span class="badge ${b.status() == 'CONFIRMED' ? 'bg-success' : 'bg-secondary'}">
                            <c:out value="${b.status()}"/>
                        </span>
                    </td>
                    <td class="text-end">
                        <c:if test="${b.status() == 'CONFIRMED'}">
                            <form method="post"
                                  action="<c:url value='/admin/bookings/${b.id()}/cancel'/>"
                                  class="d-inline"
                                  onsubmit="return confirm('Cancel this booking?');">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                <button type="submit" class="btn btn-sm btn-outline-danger">Cancel</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty bookings}">
                <tr>
                    <td colspan="8" class="text-center py-4 text-muted">No reservations yet.</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
