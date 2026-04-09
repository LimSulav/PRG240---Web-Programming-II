<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
<title>Registration Success</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>

<body class="bg-light">

<div class="container mt-5">
  <div class="card shadow p-4 text-center">

    <h2 class="text-success">Registration Successful!</h2>

    <p><strong>Name:</strong> ${user.fullName}</p>
    <p><strong>Email:</strong> ${user.email}</p>
    <p><strong>Phone:</strong> ${user.phone}</p>

    <a href="${pageContext.request.contextPath}/login" class="btn btn-warning mt-3">Login Now</a>

  </div>
</div>

</body>
</html> 