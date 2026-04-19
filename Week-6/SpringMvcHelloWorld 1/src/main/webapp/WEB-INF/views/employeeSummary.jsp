<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Employee Registered - NepFoods</title>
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

          <h3 class="text-success mb-4">Employee Registered!</h3>

          <table class="table table-bordered text-start">
            <tr>
              <th>Name</th>
              <td>${employee.name}</td>
            </tr>
            <tr>
              <th>Email</th>
              <td>${employee.email}</td>
            </tr>
            <tr>
              <th>Contact Number</th>
              <td>${employee.contactNumber}</td>
            </tr>
            <tr>
              <th>Position</th>
              <td>${employee.position}</td>
            </tr>
          </table>

          <div class="d-grid gap-2 mt-4">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-warning">
              Proceed to Login
            </a>
            <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-secondary">
              Register Another Employee
            </a>
          </div>

        </div>
      </div>
    </div>
  </div>
</div>

</body>
</html>
