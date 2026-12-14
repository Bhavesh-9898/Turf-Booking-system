<%@ include file="includes/header.jsp" %>

<h2 class="mb-4">My Bookings</h2>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>Venue</th>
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
                        <td>
                            <a href="<c:url value='/venues/${b.venueId()}'/>" class="fw-semibold text-decoration-none">
                                <c:out value="${b.venueName()}"/>
                            </a>
                            <div class="small text-muted"><c:out value="${b.venueCity()}"/></div>
                        </td>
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
                                <form method="post" action="<c:url value='/bookings/${b.id()}/cancel'/>"
                                      onsubmit="return confirm('Cancel this booking?');">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    <button type="submit" class="btn btn-outline-danger btn-sm">Cancel</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty bookings}">
                    <tr>
                        <td colspan="6" class="text-center py-4 text-muted">
                            You have no bookings yet. <a href="<c:url value='/'/>">Browse venues</a>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
