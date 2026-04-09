<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
<title>Login</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>

<body class="bg-light">

<div class="container mt-5">
  <div class="card p-4 shadow">

    <h3 class="text-center mb-4">Login</h3>

    <form action="${pageContext.request.contextPath}/login" method="post">

      <div class="mb-3">
        <input type="email" name="email" class="form-control" placeholder="Email" required>
      </div>

      <div class="mb-3">
        <input type="password" name="password" class="form-control" placeholder="Password" required>
      </div>

      <button class="btn btn-warning w-100">Login</button>

    </form>

    <p class="text-danger mt-2">${error}</p>

  </div>
</div>

</body>
</html>