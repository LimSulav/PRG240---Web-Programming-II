<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>
<div class="container section">
    <c:choose>
        <c:when test="${not empty sessionScope.loggedInUser}">

            <div class="profile-header">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:1rem">
                    <div>
                        <h2>${user.fullName}</h2>
                        <p>📧 ${user.email}</p>
                        <p>📞 ${user.phone}</p>
                    </div>
                    <div class="profile-stat">
                        <div class="number">${reviews.size()}</div>
                        <div class="label">Reviews Posted</div>
                    </div>
                </div>
            </div>

            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1.5rem;flex-wrap:wrap;gap:1rem">
                <h2 class="section-title" style="margin-bottom:0">My Reviews</h2>
                <a href="${pageContext.request.contextPath}/reviews/add" class="btn btn-primary">+ Add New Review</a>
            </div>

            <c:choose>
                <c:when test="${empty reviews}">
                    <div class="empty-state">
                        <div class="icon">📝</div>
                        <h3>No reviews yet</h3>
                        <p style="margin:0.5rem 0 1.5rem">Share your first food experience with the community!</p>
                        <a href="${pageContext.request.contextPath}/reviews/add" class="btn btn-primary">Leave a Review</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="reviews-grid">
                        <c:forEach var="review" items="${reviews}">
                            <div class="card review-card">
                                <c:choose>
                                    <c:when test="${not empty review.imagePath}">
                                        <img src="${pageContext.request.contextPath}/${review.imagePath}" alt="${review.foodName}">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="no-image">🍜</div>
                                    </c:otherwise>
                                </c:choose>
                                <div class="card-body">
                                    <h3 class="card-title">${review.foodName}</h3>
                                    <p class="card-subtitle">📍 ${review.location}</p>
                                    <div class="stars">
                                        <c:forEach begin="1" end="5" var="i">
                                            <c:choose>
                                                <c:when test="${i <= review.rating}">★</c:when>
                                                <c:otherwise><span class="empty">★</span></c:otherwise>
                                            </c:choose>
                                        </c:forEach>
                                    </div>
                                    <p class="card-text" style="margin-top:0.5rem">${review.reviewText}</p>
                                    <div class="review-actions">
                                        <c:if test="${review.editable}">
                                            <a href="${pageContext.request.contextPath}/reviews/edit/${review.id}" class="btn btn-outline btn-sm">Edit</a>
                                        </c:if>
                                        <c:if test="${not review.editable}">
                                            <span class="badge badge-warning">Edit window closed</span>
                                        </c:if>
                                        <form action="${pageContext.request.contextPath}/reviews/delete/${review.id}" method="post" style="display:inline"
                                              onsubmit="return confirm('Delete this review?')">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>

        </c:when>
        <c:otherwise>
            <div class="empty-state" style="padding:5rem 1rem">
                <div class="icon">👤</div>
                <h2 style="margin-bottom:0.75rem">Register or Log In to See Your Profile</h2>
                <p style="margin-bottom:1.5rem;color:var(--muted)">Create an account to start leaving reviews and tracking your food journey.</p>
                <div style="display:flex;gap:1rem;justify-content:center;flex-wrap:wrap">
                    <a href="${pageContext.request.contextPath}/userregister" class="btn btn-primary">Register</a>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">Log In</a>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<footer style="background:var(--text);color:rgba(255,255,255,0.7);text-align:center;padding:1.5rem;margin-top:3rem">
    <p>&copy; 2024 NepFoods</p>
</footer>
</body>
</html>
