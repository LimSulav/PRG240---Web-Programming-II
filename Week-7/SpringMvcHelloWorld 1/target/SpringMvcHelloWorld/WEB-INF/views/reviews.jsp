<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Reviews - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>

<div class="container section">

    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:1rem;margin-bottom:1rem">
        <h1 class="section-title" style="margin-bottom:0">Food Reviews</h1>
        <c:choose>
            <c:when test="${not empty sessionScope.loggedInUser and not sessionScope.loggedInUser.admin}">
                <a href="${pageContext.request.contextPath}/reviews/add" class="btn btn-primary">+ Leave a Review</a>
            </c:when>
            <c:when test="${empty sessionScope.loggedInUser}">
                <a href="${pageContext.request.contextPath}/login?msg=review" class="btn btn-primary">+ Leave a Review</a>
            </c:when>
        </c:choose>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="sort-bar">
        <span style="color:var(--muted);font-size:0.9rem">Sort by:</span>
        <a href="?sort=newest" class="${sort == 'newest' || empty sort ? 'active' : ''}">Newest First</a>
        <a href="?sort=rating" class="${sort == 'rating' ? 'active' : ''}">Highest Rating</a>
    </div>

    <c:choose>
        <c:when test="${empty reviews}">
            <div class="empty-state">
                <div class="icon">🍽️</div>
                <h3>No reviews yet</h3>
                <p style="margin:0.5rem 0 1.5rem">Be the first to share your food experience!</p>
                <a href="${pageContext.request.contextPath}/userregister" class="btn btn-primary">Get Started</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="reviews-grid">
                <c:forEach var="review" items="${reviews}">
                    <div class="card review-card">

                        <c:choose>
                            <c:when test="${not empty review.imagePath}">
                                <img src="${pageContext.request.contextPath}/${review.imagePath}"
                                     alt="${review.foodName}">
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
                                <span style="font-size:0.85rem;color:var(--muted);margin-left:0.3rem">
                                    ${review.rating}/5
                                </span>
                            </div>

                            <p class="card-text" style="margin-top:0.6rem">${review.reviewText}</p>
                            <p style="font-size:0.8rem;color:var(--muted);margin-top:0.75rem">
                                By <strong>${review.reviewerName}</strong>
                            </p>

                            <%-- Owner actions --%>
                            <c:if test="${not empty sessionScope.loggedInUser
                                         and not sessionScope.loggedInUser.admin
                                         and sessionScope.loggedInUser.id == review.userId}">
                                <div class="review-actions">
                                    <c:choose>
                                        <c:when test="${review.editable}">
                                            <a href="${pageContext.request.contextPath}/reviews/edit/${review.id}"
                                               class="btn btn-outline btn-sm">Edit</a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-warning">Edit window closed</span>
                                        </c:otherwise>
                                    </c:choose>
                                    <form action="${pageContext.request.contextPath}/reviews/delete/${review.id}"
                                          method="post" style="display:inline"
                                          onsubmit="return confirm('Delete this review?')">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </c:if>

                            <%-- Admin delete --%>
                            <c:if test="${not empty sessionScope.loggedInUser and sessionScope.loggedInUser.admin}">
                                <div class="review-actions">
                                    <span class="badge badge-info">Admin</span>
                                    <form action="${pageContext.request.contextPath}/reviews/admin-delete/${review.id}"
                                          method="post" style="display:inline"
                                          onsubmit="return confirm('Delete this review permanently?')">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </c:if>

                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

</div>

<footer style="background:var(--text);color:rgba(255,255,255,0.7);text-align:center;padding:1.5rem;margin-top:3rem">
    <p>&copy; 2024 NepFoods</p>
</footer>
</body>
</html>
