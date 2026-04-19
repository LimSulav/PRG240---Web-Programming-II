<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>NepFoods</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { display: block; background-color: #f0f2f5; }
    </style>
</head>
<body>

    <!-- HEADER -->
    <div class="container-fluid bg-white shadow-sm py-3 mb-4">
        <div class="container d-flex justify-content-between align-items-center">
            <h4 class="mb-0 text-success">NepFoods</h4>
            <div class="d-flex gap-3 align-items-center">
                <a href="${pageContext.request.contextPath}/" class="text-decoration-none">Home</a>
                <a href="${pageContext.request.contextPath}/userregister" class="btn btn-outline-primary btn-sm">Register</a>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-warning btn-sm">Login</a>
            </div>
        </div>
    </div>

    <!-- HERO BANNER -->
    <div class="container mt-2">
        <div class="row align-items-center">
            <div class="col-md-6">
                <h1 class="fw-bold">Discover &amp; Review the <span class="text-success">Best Local Food</span> with NepFoods</h1>
                <p class="text-muted mt-3">Find the tastiest spots in town and share your food experiences.</p>
                <div class="d-flex gap-3 mt-4">
                    <a href="${pageContext.request.contextPath}/userregister" class="btn btn-success px-4">Register</a>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-warning px-4">Login</a>
                </div>
            </div>
            <div class="col-md-6 text-center mt-4 mt-md-0">
                <img src="https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500"
                     class="img-fluid rounded shadow" alt="Food">
            </div>
        </div>
    </div>

    <!-- WHY NEPFOODS -->
    <div class="container mt-5 text-center">
        <h2>Why NepFoods?</h2>
        <p class="text-muted">Discover the benefits of using NepFoods to find and review amazing local restaurants.</p>
    </div>

    <div class="container mt-4">
        <div class="row text-center">
            <div class="col-md-4 mb-4">
                <div class="p-4 shadow rounded bg-white">
                    <img src="https://cdn-icons-png.flaticon.com/128/54/54481.png" class="mb-3" alt="">
                    <h5>Find the Best Food</h5>
                    <p class="text-muted">Explore top-rated restaurants and discover hidden gems nearby.</p>
                </div>
            </div>
            <div class="col-md-4 mb-4">
                <div class="p-4 shadow rounded bg-white">
                    <img src="https://cdn-icons-png.flaticon.com/128/1828/1828970.png" class="mb-3" alt="">
                    <h5>Leave Honest Reviews</h5>
                    <p class="text-muted">Share your food experiences and help others make informed decisions.</p>
                </div>
            </div>
            <div class="col-md-4 mb-4">
                <div class="p-4 shadow rounded bg-white">
                    <img src="https://cdn-icons-png.flaticon.com/128/2415/2415237.png" class="mb-3" alt="">
                    <h5>Easy &amp; Convenient</h5>
                    <p class="text-muted">User-friendly app that makes finding and reviewing restaurants a breeze.</p>
                </div>
            </div>
        </div>
    </div>

    <div class="text-center mt-5 py-4 bg-white">
        <p class="text-muted mb-0">&copy; 2024 NepFoods. All rights reserved.</p>
    </div>

</body>
</html>
