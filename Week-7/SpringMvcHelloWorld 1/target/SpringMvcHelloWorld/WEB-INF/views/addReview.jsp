<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Leave a Review - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>
<div class="container section">
    <div class="form-card">
        <div class="card card-body">
            <h2 style="text-align:center;margin-bottom:1.5rem;color:var(--primary)">Share Your Experience</h2>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form action="${pageContext.request.contextPath}/reviews/add" method="post" enctype="multipart/form-data">

                <div class="form-group">
                    <label class="form-label">Food / Restaurant Name</label>
                    <input type="text" name="foodName" class="form-control" placeholder="e.g. Momo at Boudha" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Location</label>
                    <input type="text" name="location" class="form-control" placeholder="e.g. Boudha, Kathmandu" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Rating</label>
                    <div class="rating-input" id="starRating">
                        <input type="radio" name="rating" id="s5" value="5" required>
                        <label for="s5" title="5">★</label>
                        <input type="radio" name="rating" id="s4" value="4">
                        <label for="s4" title="4">★</label>
                        <input type="radio" name="rating" id="s3" value="3">
                        <label for="s3" title="3">★</label>
                        <input type="radio" name="rating" id="s2" value="2">
                        <label for="s2" title="2">★</label>
                        <input type="radio" name="rating" id="s1" value="1">
                        <label for="s1" title="1">★</label>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label">Your Review</label>
                    <textarea name="reviewText" class="form-control" rows="4"
                              placeholder="Tell others about the taste, service, value..." required></textarea>
                </div>

                <div class="form-group">
                    <label class="form-label">Photo (optional, max 5MB)</label>
                    <input type="file" name="image" class="form-control" accept="image/*">
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%">Post Review</button>
            </form>
            <hr class="divider">
            <p style="text-align:center">
                <a href="${pageContext.request.contextPath}/reviews" style="color:var(--muted);font-size:0.9rem">Cancel — Back to Reviews</a>
            </p>
        </div>
    </div>
</div>

<script>
// Simple star rating CSS fix for RTL star layouts
document.querySelectorAll('.rating-input label').forEach((label, index, all) => {
    label.addEventListener('click', () => {
        all.forEach(l => l.style.color = 'var(--star-off)');
        for (let i = index; i < all.length; i++) {
            all[i].style.color = 'var(--star-on)';
        }
    });
});
</script>
</body>
</html>
