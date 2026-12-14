<%@ include file="../includes/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-6">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h3 class="mb-1">Edit Time Slot</h3>
                <p class="text-muted">Venue: <c:out value="${slotVenueName}"/></p>

                <form:form modelAttribute="slotForm" method="post"
                           action="${pageContext.request.contextPath}${formAction}">
                    <input type="hidden" name="venueId" value="${slotForm.venueId}"/>

                    <div class="mb-3">
                        <label class="form-label" for="slotDate">Date</label>
                        <input type="date" id="slotDate" name="slotDate" class="form-control"
                               value="${slotForm.slotDate}" required>
                        <form:errors path="slotDate" cssClass="text-danger small d-block"/>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-4">
                            <label class="form-label" for="startHour">Start Hour</label>
                            <input type="number" id="startHour" name="startHour" min="0" max="23"
                                   class="form-control" value="${slotForm.startHour}" required>
                            <form:errors path="startHour" cssClass="text-danger small d-block"/>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label" for="endHour">End Hour</label>
                            <input type="number" id="endHour" name="endHour" min="1" max="24"
                                   class="form-control" value="${slotForm.endHour}" required>
                            <form:errors path="endHour" cssClass="text-danger small d-block"/>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label" for="price">Price (Rs.)</label>
                            <input type="number" step="0.01" min="0.01" id="price" name="price"
                                   class="form-control" value="${slotForm.price}" required>
                            <form:errors path="price" cssClass="text-danger small d-block"/>
                        </div>
                    </div>

                    <div class="d-flex gap-2 mt-4">
                        <button type="submit" class="btn btn-primary">Save Slot</button>
                        <a href="${pageContext.request.contextPath}${cancelUrl}"
                           class="btn btn-outline-secondary">Cancel</a>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
