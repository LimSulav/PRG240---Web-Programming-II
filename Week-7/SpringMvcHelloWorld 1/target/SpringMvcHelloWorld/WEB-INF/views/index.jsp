<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>NepFoods - Discover & Review Local Food</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%-- NAV --%>
<nav class="navbar">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/">🍜 NepFoods</a>
    <div class="navbar-nav">
        <a class="nav-link" href="${pageContext.request.contextPath}/reviews">Browse Reviews</a>
        <c:choose>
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

<%-- HERO --%>
<div class="hero">
    <h1>Discover the Best Local Food</h1>
    <p>Real reviews from real food lovers. Find your next favourite spot in Nepal.</p>
    <div class="hero-buttons">
        <a href="${pageContext.request.contextPath}/reviews" class="btn btn-white">Browse Reviews</a>
        <c:choose>
            <c:when test="${not empty sessionScope.loggedInUser}">
                <a href="${pageContext.request.contextPath}/reviews/add" class="btn btn-secondary">Leave a Review</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/userregister" class="btn btn-secondary">Get Started</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%-- WHY NEPFOODS --%>
<div class="container section">
    <h2 class="section-title" style="text-align:center">Why NepFoods?</h2>
    <div style="display:grid; grid-template-columns: repeat(auto-fit, minmax(220px,1fr)); gap:1.5rem; text-align:center">
        <div class="card card-body">
            <div style="font-size:2.5rem;margin-bottom:0.75rem">🍽️</div>
            <h3 class="card-title">Find Great Food</h3>
            <p class="card-text">Browse honest reviews of local restaurants and street food all across Nepal.</p>
        </div>
        <div class="card card-body">
            <div style="font-size:2.5rem;margin-bottom:0.75rem">⭐</div>
            <h3 class="card-title">Leave Reviews</h3>
            <p class="card-text">Share your food experiences with photos, ratings, and detailed reviews.</p>
        </div>
        <div class="card card-body">
            <div style="font-size:2.5rem;margin-bottom:0.75rem">📍</div>
            <h3 class="card-title">Find Locations</h3>
            <p class="card-text">Every review includes the location so you can find it easily.</p>
        </div>
        <div class="card card-body">
            <div style="font-size:2.5rem;margin-bottom:0.75rem">👤</div>
            <h3 class="card-title">Your Profile</h3>
            <p class="card-text">Track all your reviews in one place from your personal profile page.</p>
        </div>
    </div>
</div>

<%-- HOW IT WORKS --%>
<div style="background:#fff; border-top: 1px solid var(--border); border-bottom: 1px solid var(--border);">
<div class="container section">
    <h2 class="section-title" style="text-align:center">How It Works</h2>
    <div style="display:grid; grid-template-columns: repeat(auto-fit,minmax(200px,1fr)); gap:2rem; text-align:center">
        <div>
            <div style="width:50px;height:50px;background:var(--primary);border-radius:50%;display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;color:#fff;font-weight:700;font-size:1.2rem">1</div>
            <h4>Register</h4>
            <p style="color:var(--muted);font-size:0.9rem;margin-top:0.4rem">Create your free NepFoods account in seconds.</p>
        </div>
        <div>
            <div style="width:50px;height:50px;background:var(--primary);border-radius:50%;display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;color:#fff;font-weight:700;font-size:1.2rem">2</div>
            <h4>Discover</h4>
            <p style="color:var(--muted);font-size:0.9rem;margin-top:0.4rem">Browse reviews from other food lovers around you.</p>
        </div>
        <div>
            <div style="width:50px;height:50px;background:var(--primary);border-radius:50%;display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;color:#fff;font-weight:700;font-size:1.2rem">3</div>
            <h4>Review</h4>
            <p style="color:var(--muted);font-size:0.9rem;margin-top:0.4rem">Share your experience with a photo, rating, and review.</p>
        </div>
    </div>
</div>
</div>

<footer style="background:var(--text);color:rgba(255,255,255,0.7);text-align:center;padding:1.5rem">
    <p>&copy; 2024 NepFoods. All rights reserved.</p>
</footer>

</body>
</html>
