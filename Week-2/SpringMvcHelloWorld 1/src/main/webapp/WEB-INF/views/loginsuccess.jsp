<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Login Successful</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="/css/style.css">

</head>
<body class="bg-light">

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">

      <div class="card shadow-lg border-0 rounded-4">
        <div class="card-body p-4 text-center">

          <h2 class="text-success">Login Successful!</h2>
          <p class="mt-3">Welcome back to NepFoods </p>

          <p><strong>Email:</strong> ${user.email}</p>
          <p><strong>Password:</strong> ********</p>

          <a href="register" class="btn btn-warning mt-3">Go to Register</a>

        </div>
      </div>

    </div>
  </div>
</div>

</body>
</html>