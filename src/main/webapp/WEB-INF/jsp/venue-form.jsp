<%@ include file="includes/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h3 class="mb-3"><c:out value="${formTitle}"/></h3>

                <form:form modelAttribute="venueForm" method="post"
                           action="${pageContext.request.contextPath}${formAction}">
                    <div class="row g-3">
                        <div class="col-md-8">
                            <label class="form-label" for="name">Venue Name</label>
                            <form:input path="name" id="name" cssClass="form-control"
                                        cssErrorClass="form-control is-invalid"/>
                            <form:errors path="name" cssClass="invalid-feedback d-block"/>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label" for="type">Type</label>
                            <form:select path="type" id="type" cssClass="form-select"
                                         cssErrorClass="form-select is-invalid">
                                <form:option value="" label="-- select --"/>
                                <c:forEach var="t" items="${venueTypes}">
                                    <form:option value="${t}" label="${t.displayName}"/>
                                </c:forEach>
                            </form:select>
                            <form:errors path="type" cssClass="invalid-feedback d-block"/>
                        </div>

                        <div class="col-md-7">
                            <label class="form-label" for="address">Address</label>
                            <form:input path="address" id="address" cssClass="form-control"
                                        cssErrorClass="form-control is-invalid"/>
                            <form:errors path="address" cssClass="invalid-feedback d-block"/>
                        </div>
                        <div class="col-md-5">
                            <label class="form-label" for="city">City</label>
                            <form:input path="city" id="city" cssClass="form-control"
                                        cssErrorClass="form-control is-invalid"/>
                            <form:errors path="city" cssClass="invalid-feedback d-block"/>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label" for="hourlyRate">Hourly Rate (Rs.)</label>
                            <form:input path="hourlyRate" id="hourlyRate" cssClass="form-control"
                                        cssErrorClass="form-control is-invalid" placeholder="1200.00"/>
                            <form:errors path="hourlyRate" cssClass="invalid-feedback d-block"/>
                        </div>
                        <div class="col-md-8">
                            <label class="form-label" for="description">Description</label>
                            <form:textarea path="description" id="description" rows="2"
                                           cssClass="form-control"
                                           cssErrorClass="form-control is-invalid"/>
                            <form:errors path="description" cssClass="invalid-feedback d-block"/>
                        </div>
                    </div>

                    <div class="d-flex gap-2 mt-4">
                        <button type="submit" class="btn btn-primary">Save Venue</button>
                        <a href="${pageContext.request.contextPath}${cancelUrl}"
                           class="btn btn-outline-secondary">Cancel</a>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
