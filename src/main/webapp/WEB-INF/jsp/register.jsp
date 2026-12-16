<%@ include file="includes/header.jsp" %>

    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h3 class="mb-3">Create Account</h3>

                    <form:form modelAttribute="registerRequest" method="post"
                        action="${pageContext.request.contextPath}/register">
                        <div class="mb-3">
                            <label class="form-label" for="name">Full Name</label>
                            <form:input path="name" id="name" cssClass="form-control"
                                cssErrorClass="form-control is-invalid" placeholder="Sam Player" />
                            <form:errors path="name" cssClass="invalid-feedback d-block" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="email">Email</label>
                            <form:input path="email" id="email" cssClass="form-control"
                                cssErrorClass="form-control is-invalid" placeholder="you@example.com" />
                            <form:errors path="email" cssClass="invalid-feedback d-block" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="password">Password</label>
                            <form:password path="password" id="password" cssClass="form-control"
                                cssErrorClass="form-control is-invalid" showPassword="false" />
                            <div class="form-text">At least 6 characters.</div>
                            <form:errors path="password" cssClass="invalid-feedback d-block" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="role">Account Type</label>
                            <form:select path="role" id="role" cssClass="form-select"
                                cssErrorClass="form-select is-invalid">
                                <form:option value="USER" label="Player" />
                                <form:option value="OWNER" label="Turf Owner" />
                            </form:select>
                            <form:errors path="role" cssClass="invalid-feedback d-block" />
                        </div>

                        <button type="submit" class="btn btn-primary w-100">Register</button>
                    </form:form>

                    <p class="small text-muted mt-3 mb-0">
                        Already registered? <a href="<c:url value='/login'/>">Log in</a>
                    </p>
                </div>
            </div>
        </div>
    </div>

    <%@ include file="includes/footer.jsp" %>