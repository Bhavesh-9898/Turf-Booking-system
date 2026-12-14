<%@ include file="includes/header.jsp" %>

<div class="mb-3">
    <a href="<c:url value='/'/>" class="btn btn-link ps-0">&larr; Back to Venues</a>
</div>

<div class="card shadow-sm mb-4">
    <div class="card-body">
        <div class="d-flex justify-content-between align-items-center flex-wrap">
            <div>
                <span class="badge ${venue.type() == 'TURF' ? 'bg-success' : 'bg-info text-dark'} mb-2">
                    <c:out value="${venue.typeLabel()}"/>
                </span>
                <h2 class="mb-1"><c:out value="${venue.name()}"/></h2>
                <p class="text-muted mb-1"><c:out value="${venue.address()}"/>, <c:out value="${venue.city()}"/></p>
                <p class="mb-0"><c:out value="${venue.description()}"/></p>
            </div>
            <div class="text-md-end mt-3 mt-md-0">
                <h4 class="text-primary mb-0">Rs. <c:out value="${venue.hourlyRate()}"/> / hr</h4>
                <small class="text-muted">Hosted by <c:out value="${venue.ownerName()}"/></small>
            </div>
        </div>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <div class="d-flex justify-content-between align-items-center flex-wrap mb-4">
            <h4 class="mb-2 mb-md-0">Hourly Slots for <c:out value="${selectedDate}"/></h4>
            <form method="get" action="<c:url value='/venues/${venue.id()}'/>" class="d-flex gap-2">
                <input type="date" name="date" class="form-control" value="${selectedDate}" required>
                <button type="submit" class="btn btn-outline-secondary">Load Date</button>
            </form>
        </div>

        <div class="row row-cols-2 row-cols-md-4 row-cols-lg-6 g-3">
            <c:forEach var="slot" items="${slots}">
                <div class="col">
                    <div class="card slot-card h-100 ${slot.available() ? 'border-success' : 'border-secondary bg-light'}">
                        <div class="card-body text-center p-3">
                            <div class="fw-bold mb-1">
                                <c:out value="${slot.startTime()}"/> - <c:out value="${slot.endTime()}"/>
                            </div>
                            <div class="small text-muted mb-2">Rs. <c:out value="${slot.price()}"/></div>
                            <c:choose>
                                <c:when test="${slot.available()}">
                                    <sec:authorize access="isAuthenticated()">
                                        <form method="post" action="<c:url value='/bookings/book'/>">
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            <input type="hidden" name="slotId" value="${slot.id()}"/>
                                            <input type="hidden" name="venueId" value="${venue.id()}"/>
                                            <input type="hidden" name="date" value="${selectedDate}"/>
                                            <button type="submit" class="btn btn-success btn-sm w-100">Book</button>
                                        </form>
                                    </sec:authorize>
                                    <sec:authorize access="!isAuthenticated()">
                                        <a href="<c:url value='/login'/>" class="btn btn-outline-success btn-sm w-100">Login to Book</a>
                                    </sec:authorize>
                                </c:when>
                                <c:otherwise>
                                    <button class="btn btn-secondary btn-sm w-100" disabled>Booked</button>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty slots}">
                <div class="col-12">
                    <div class="alert alert-warning mb-0">No slots listed for this date.</div>
                </div>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
