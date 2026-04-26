<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Employee Registration - NepFoods</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="container my-5">
  <div class="row justify-content-center">
    <div class="col-md-6">
      <div class="card shadow">
        <div class="card-body p-4">

          <h3 class="text-center mb-4 text-success">Employee Registration</h3>

          <%-- Show error if any --%>
          <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">${errorMessage}</div>
          <% } %>

          <%-- POST to /employee/register — saves employee, shows summary --%>
          <form action="${pageContext.request.contextPath}/employee/register" method="post">

            <div class="mb-3">
              <label class="form-label">Name</label>
              <input type="text" name="name" class="form-control" required>
            </div>

            <div class="mb-3">
              <label class="form-label">Email</label>
              <input type="email" name="email" class="form-control" required>
            </div>

            <div class="mb-3">
              <label class="form-label">Contact Number (10 digits)</label>
              <input type="text" name="contactNumber" class="form-control"
                     pattern="\d{10}" title="Must be exactly 10 digits" required>
            </div>

            <div class="mb-3">
              <label class="form-label">Position</label>
              <input type="text" name="position" class="form-control" required>
            </div>

            <div class="d-grid">
              <button type="submit" class="btn btn-success">Register Employee</button>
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
