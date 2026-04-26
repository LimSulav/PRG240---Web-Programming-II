<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>
<div class="container section">
    <div class="form-card">
        <div class="card card-body">
            <h2 style="text-align:center;margin-bottom:1.5rem;color:var(--primary)">Welcome Back</h2>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <c:if test="${not empty param.msg}">
                <div class="alert alert-info">Please log in to leave a review.</div>
            </c:if>
            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="form-group">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" placeholder="your@email.com" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Password</label>
                    <input type="password" name="password" class="form-control" placeholder="Your password" required>
                </div>
                <button type="submit" class="btn btn-primary" style="width:100%">Log In</button>
            </form>
            <hr class="divider">
            <p style="text-align:center;color:var(--muted);font-size:0.9rem">
                New to NepFoods? <a href="${pageContext.request.contextPath}/userregister" style="color:var(--primary)">Create an account</a>
            </p>
        </div>
    </div>
</div>
</body>
</html>
