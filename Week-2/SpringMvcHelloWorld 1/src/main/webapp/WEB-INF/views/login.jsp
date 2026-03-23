<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>NepFoods - Login</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="/css/style.css">

</head>
<body class="bg-light">

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">

      <div class="card shadow-sm">
        <div class="card-body p-4">

          <h3 class="text-center mb-4">Login to NepFoods</h3>

          <form action="login" method="post">

            <div class="mb-3">
              <label>Email</label>
              <input type="email" name="email" class="form-control" required>
            </div>

            <div class="mb-3">
              <label>Password</label>
              <input type="password" name="password" class="form-control" required>
            </div>

            <div class="d-grid">
              <button type="submit" class="btn btn-warning">Login</button>
            </div>

          </form>

        </div>
      </div>

    </div>
  </div>
</div>

</body>
</html>