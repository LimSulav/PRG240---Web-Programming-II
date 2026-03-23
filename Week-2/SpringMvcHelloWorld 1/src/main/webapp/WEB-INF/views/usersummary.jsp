<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>NepFoods - Registration Success</title>

<!-- Bootstrap CSS -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">

<!-- Optional Custom CSS -->
<link rel="stylesheet" href="/css/style.css">

</head>
<body class="bg-light">

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">

      <!-- Success Card -->
      <div class="card shadow-lg border-0 rounded-4">

        <div class="card-body p-4">

          <!-- Title -->
          <h2 class="text-center text-success mb-3">
            ✅ Registration Successful!
          </h2>

          <p class="text-center text-muted mb-4">
            Welcome to <strong>NepFoods</strong> 🎉
          </p>

          <!-- User Info -->
          <ul class="list-group list-group-flush">

            <li class="list-group-item">
              <strong>Full Name:</strong> ${user.fullName}
            </li>

            <li class="list-group-item">
              <strong>Email:</strong> ${user.email}
            </li>

            <li class="list-group-item">
              <strong>Phone:</strong> ${user.phone}
            </li>

            <li class="list-group-item">
              <strong>Password:</strong> ${user.password}
            </li>

          </ul>

          <!-- Button -->
          <div class="d-grid mt-4">
            <a href="register" class="btn btn-warning btn-lg">
              Register Another User
            </a>
          </div>

        </div>

      </div>

    </div>
  </div>
</div>

</body>
</html>