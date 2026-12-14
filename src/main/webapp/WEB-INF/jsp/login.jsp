<%@ include file="includes/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-5">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h3 class="mb-3">Login</h3>

                <c:if test="${param.error != null}">
                    <div class="alert alert-danger">Invalid email or password.</div>
                </c:if>
                <c:if test="${param.logout != null}">
                    <div class="alert alert-info">You have been logged out.</div>
                </c:if>

                <form method="post" action="<c:url value='/login'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <input type="email" name="email" class="form-control" required autofocus>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Password</label>
                        <input type="password" name="password" class="form-control" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Sign In</button>
                </form>

                <hr class="my-3">
                <div class="small text-muted">
                    <strong>Demo Accounts:</strong><br>
                    User: <code>user@example.com</code> / <code>password123</code><br>
                    Owner: <code>owner@example.com</code> / <code>password123</code>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
