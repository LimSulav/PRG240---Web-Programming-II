<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
<title>Login Success</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>

<body class="bg-light">

<div class="container mt-5 text-center">

  <div class="card p-4 shadow">
    <h2 class="text-success">Login Successful!</h2>

    <p>Welcome, <strong>${user.fullName}</strong></p>

    <a href="${pageContext.request.contextPath}/" class="btn btn-warning">Go Home</a>
  </div>

</div>

</body>
</html>