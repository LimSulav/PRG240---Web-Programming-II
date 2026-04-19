<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - NepFoods</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-5">
      <div class="card shadow">
        <div class="card-body p-4">

          <h3 class="text-center mb-4 text-success">Login</h3>

          <%-- Spring sets "error" in model when credentials are wrong --%>
          <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">${error}</div>
          <% } %>

          <%-- POST to /login — UserController handles this --%>
          <form action="${pageContext.request.contextPath}/login" method="post">

            <div class="mb-3">
              <label class="form-label">Email</label>
              <input type="email" name="email" class="form-control" required>
            </div>

            <div class="mb-3">
              <label class="form-label">Password</label>
              <input type="password" name="password" class="form-control" required>
            </div>

            <div class="d-grid">
              <button type="submit" class="btn btn-warning">Login</button>
            </div>

            <div class="text-center mt-3">
              <a href="${pageContext.request.contextPath}/userregister">Don't have an account? Register</a>
            </div>

          </form>

        </div>
      </div>
    </div>
  </div>
</div>

</body>
</html>
