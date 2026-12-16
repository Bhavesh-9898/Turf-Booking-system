<%@ include file="includes/header.jsp" %>

<div class="d-flex justify-content-between align-items-center flex-wrap mb-4">
    <h2 class="mb-0">Notifications</h2>
    <c:if test="${unreadCount > 0}">
        <form method="post" action="<c:url value='/notifications/read-all'/>" class="d-inline">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button type="submit" class="btn btn-outline-secondary btn-sm">Mark all as read</button>
        </form>
    </c:if>
</div>

<c:if test="${empty notifications}">
    <div class="alert alert-info">No notifications yet.</div>
</c:if>

<c:if test="${not empty notifications}">
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Message</th>
                        <th class="text-center">Status</th>
                        <th class="text-center">Time</th>
                        <th class="text-end">Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="n" items="${notifications}">
                        <tr class="${n.read ? 'table-light' : 'fw-bold'}">
                            <td>
                                <c:out value="${n.message}"/>
                                <c:if test="${n.relatedBookingId != null}">
                                    <br>
                                    <small class="text-muted">
                                        <a href="<c:url value='/bookings/my'/>">View related booking</a>
                                    </small>
                                </c:if>
                            </td>
                            <td class="text-center">
                                <span class="badge ${n.read ? 'bg-secondary' : 'bg-primary'}">
                                    ${n.read ? 'Read' : 'Unread'}
                                </span>
                            </td>
                            <td class="text-center small text-muted">
                                <c:out value="${n.createdAt}"/>
                            </td>
                            <td class="text-end">
                                <c:if test="${!n.read}">
                                    <form method="post" action="<c:url value='/notifications/${n.id}/read'/>">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        <button type="submit" class="btn btn-sm btn-outline-primary">Mark as read</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<%@ include file="includes/footer.jsp" %>