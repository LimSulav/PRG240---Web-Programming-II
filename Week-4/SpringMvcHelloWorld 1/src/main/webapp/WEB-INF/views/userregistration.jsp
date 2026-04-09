<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Register - NepFoods</title>
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">

<style>
body { background-color: #f8f9fa; }
.card { border-radius: 12px; }
</style>
</head>

<body>

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">

      <div class="card shadow">
        <div class="card-body p-4">

          <h3 class="text-center mb-4">Join NepFoods</h3>

          <!-- 🔥 FIXED FORM -->
          <form action="${pageContext.request.contextPath}/userregister" method="post" novalidate>

            <div class="mb-3">
              <label>Full Name</label>
              <input type="text" name="fullName" class="form-control" required>
            </div>

            <div class="mb-3">
              <label>Email</label>
              <input type="email" name="email" class="form-control" required>
            </div>

            <div class="mb-3">
              <label>Phone</label>
              <input type="text" name="phone" class="form-control" required>
            </div>

            <div class="mb-3">
              <label>Password</label>
              <input type="password" name="password" class="form-control" required>
            </div>

            <div class="d-grid">
              <button type="submit" class="btn btn-warning">Register</button>
            </div>

            <div class="text-center mt-3">
              <a href="${pageContext.request.contextPath}/login">Already have an account? Login</a>
            </div>

          </form>

        </div>
      </div>

    </div>
  </div>
</div>

</body>
</html>