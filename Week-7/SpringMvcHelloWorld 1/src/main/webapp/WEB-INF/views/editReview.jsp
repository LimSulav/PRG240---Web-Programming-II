<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Edit Review - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>
<div class="container section">
    <div class="form-card">
        <div class="card card-body">
            <h2 style="text-align:center;margin-bottom:0.5rem;color:var(--primary)">Edit Your Review</h2>
            <div class="alert alert-info" style="text-align:center;margin-bottom:1.5rem">
                You can edit this review within 24 hours of posting.
            </div>
            <form action="${pageContext.request.contextPath}/reviews/edit/${review.id}" method="post">

                <div class="form-group">
                    <label class="form-label">Food / Restaurant Name</label>
                    <input type="text" name="foodName" class="form-control" value="${review.foodName}" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Location</label>
                    <input type="text" name="location" class="form-control" value="${review.location}" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Rating (1-5)</label>
                    <input type="number" name="rating" class="form-control"
                           value="${review.rating}" min="1" max="5" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Your Review</label>
                    <textarea name="reviewText" class="form-control" rows="4" required>${review.reviewText}</textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%">Save Changes</button>
            </form>
            <hr class="divider">
            <p style="text-align:center">
                <a href="${pageContext.request.contextPath}/reviews" style="color:var(--muted);font-size:0.9rem">Cancel</a>
            </p>
        </div>
    </div>
</div>
</body>
</html>
