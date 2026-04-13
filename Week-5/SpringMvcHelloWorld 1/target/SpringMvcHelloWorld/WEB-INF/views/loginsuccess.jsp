<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Welcome - NepFoods</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">
      <div class="card shadow">
        <div class="card-body p-4 text-center">

          <h2 class="text-success mb-3">Login Successful!</h2>

          <p class="lead">Welcome, <strong>${user.fullName}</strong></p>
          <p class="text-muted">${user.email}</p>

          <div class="d-grid gap-2 mt-4">
            <a href="${pageContext.request.contextPath}/employee/summary" class="btn btn-success">
              View Employee Summary
            </a>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger">
              Logout
            </a>
          </div>

        </div>
      </div>
    </div>
  </div>
</div>

</body>
</html>
