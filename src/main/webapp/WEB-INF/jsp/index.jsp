<%@ include file="includes/header.jsp" %>

<div class="p-4 p-md-5 mb-4 rounded bg-white shadow-sm border">
    <h1 class="display-6 fw-bold">Book Sports Turfs &amp; Co-Working Desks</h1>
    <p class="lead text-muted mb-4">Reserve hourly slots with instant confirmation and guaranteed no double-booking.</p>

    <form method="get" action="<c:url value='/'/>" class="row g-3">
        <div class="col-md-4">
            <label class="form-label">Venue Type</label>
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
            <label class="form-label">City</label>
            <input type="text" name="city" class="form-control" placeholder="e.g. Pune, Bengaluru"
                   value="<c:out value='${selectedCity}'/>">
        </div>
        <div class="col-md-3 d-flex align-items-end">
            <button type="submit" class="btn btn-primary w-100">Search Venues</button>
        </div>
    </form>
</div>

<div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
    <c:forEach var="v" items="${venues}">
        <div class="col">
            <div class="card h-100 shadow-sm">
                <div class="card-body d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <span class="badge ${v.type() == 'TURF' ? 'bg-success' : 'bg-info text-dark'}">
                            <c:out value="${v.typeLabel()}"/>
                        </span>
                        <span class="fw-bold text-primary">Rs. <c:out value="${v.hourlyRate()}"/>/hr</span>
                    </div>
                    <h5 class="card-title"><c:out value="${v.name()}"/></h5>
                    <p class="text-muted small mb-2">
                        <c:out value="${v.address()}"/>, <c:out value="${v.city()}"/>
                    </p>
                    <p class="card-text flex-grow-1"><c:out value="${v.description()}"/></p>
                    <a href="<c:url value='/venues/${v.id()}'/>" class="btn btn-outline-primary mt-2">
                        View Hourly Slots
                    </a>
                </div>
            </div>
        </div>
    </c:forEach>
    <c:if test="${empty venues}">
        <div class="col-12">
            <div class="alert alert-info">No venues found matching your criteria.</div>
        </div>
    </c:if>
</div>

<%@ include file="includes/footer.jsp" %>
