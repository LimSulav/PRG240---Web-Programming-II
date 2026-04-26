<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/">🍜 NepFoods</a>
    <div class="navbar-nav">
        <a class="nav-link" href="${pageContext.request.contextPath}/reviews">Browse Reviews</a>
        <c:choose>
            <c:when test="${not empty sessionScope.loggedInUser and sessionScope.loggedInUser.admin}">
                <span class="nav-greeting">🔑 Admin</span>
                <a class="nav-link" href="${pageContext.request.contextPath}/admin">Dashboard</a>
                <a class="nav-link" href="${pageContext.request.contextPath}/logout">Logout</a>
            </c:when>
            <c:when test="${not empty sessionScope.loggedInUser}">
                <span class="nav-greeting">Hi, ${sessionScope.loggedInUser.fullName}</span>
                <a class="nav-link" href="${pageContext.request.contextPath}/profile">My Profile</a>
                <a class="nav-link" href="${pageContext.request.contextPath}/reviews/add">Leave a Review</a>
                <a class="nav-link" href="${pageContext.request.contextPath}/logout">Logout</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-white btn-sm" href="${pageContext.request.contextPath}/userregister">Register</a>
                <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/login">Log In</a>
            </c:otherwise>
        </c:choose>
    </div>
</nav>
