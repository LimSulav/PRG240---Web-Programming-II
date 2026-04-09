<!DOCTYPE html>
<html>
<head>
    <title>Employee Registration</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<h2>Employee Registration</h2>

<form id="employeeForm">
    <input type="text" id="name" placeholder="Name" required><br>
    <input type="email" id="email" placeholder="Email" required><br>
    <input type="text" id="contactNumber" placeholder="Contact Number" required><br>
    <input type="text" id="position" placeholder="Position" required><br>

    <button type="submit">Register</button>
</form>

<p id="error" style="color:red;"></p>

<script>
document.getElementById("employeeForm").addEventListener("submit", function(e) {
    e.preventDefault();

    const data = {
        name: document.getElementById("name").value,
        email: document.getElementById("email").value,
        contactNumber: document.getElementById("contactNumber").value,
        position: document.getElementById("position").value
    };

    fetch("http://localhost:8080/SpringMvcHelloWorld/api/register", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json"
        },
        body: JSON.stringify(data)
    })
    .then(res => res.json())
    .then(res => {
        if (res.status === "success") {

            window.location.href =
                "register/summary?name=" + data.name +
                "&email=" + data.email +
                "&contactNumber=" + data.contactNumber +
                "&position=" + data.position;

        } else {
            document.getElementById("error").innerText = "Validation error";
        }
    })
    .catch(err => {
        console.error(err);
        document.getElementById("error").innerText = "Server error";
    });
});
</script>

</body>
</html>