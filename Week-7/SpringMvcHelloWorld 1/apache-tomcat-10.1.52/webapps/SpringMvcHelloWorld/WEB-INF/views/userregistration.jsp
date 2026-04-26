<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>
<div class="container section">
    <div class="form-card">
        <div class="card card-body">
            <h2 style="text-align:center;margin-bottom:1.5rem;color:var(--primary)">Create Your Account</h2>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form action="${pageContext.request.contextPath}/userregister" method="post">
                <div class="form-group">
                    <label class="form-label">Full Name</label>
                    <input type="text" name="fullName" class="form-control" placeholder="Your full name" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" placeholder="your@email.com" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Phone</label>
                    <input type="text" name="phone" class="form-control" placeholder="98XXXXXXXX" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Password</label>
                    <input type="password" name="password" class="form-control" placeholder="At least 6 characters" required>
                </div>
                <button type="submit" class="btn btn-primary" style="width:100%">Register</button>
            </form>
            <hr class="divider">
            <p style="text-align:center;color:var(--muted);font-size:0.9rem">
                Already have an account? <a href="${pageContext.request.contextPath}/login" style="color:var(--primary)">Log In</a>
            </p>
        </div>
    </div>
</div>
</body>
</html>
