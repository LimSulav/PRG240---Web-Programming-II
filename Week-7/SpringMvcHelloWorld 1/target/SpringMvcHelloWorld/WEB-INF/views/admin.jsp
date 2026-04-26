<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - NepFoods</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="nav.jsp"/>

<div class="container section">

    <h1 class="section-title">Admin Dashboard</h1>

    <%-- Stats --%>
    <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:1.5rem;margin-bottom:2.5rem">
        <div class="card card-body text-center" style="border-top:4px solid var(--primary)">
            <div style="font-size:2.5rem;font-weight:700;color:var(--primary)">${userCount}</div>
            <div style="color:var(--muted);font-size:0.95rem;margin-top:0.3rem">Registered Users</div>
        </div>
        <div class="card card-body" style="border-top:4px solid var(--secondary);display:flex;align-items:center;gap:1rem">
            <div style="font-size:2rem">📋</div>
            <div>
                <div style="font-weight:600">Admin Panel</div>
                <div style="color:var(--muted);font-size:0.85rem">Full access enabled</div>
            </div>
        </div>
    </div>

    <%-- Users table --%>
    <div class="card" style="margin-bottom:2rem">
        <div class="card-body">
            <h2 style="margin-bottom:1.25rem;color:var(--primary)">👥 Registered Users</h2>
            <c:choose>
                <c:when test="${empty users}">
                    <div class="alert alert-info">No users registered yet.</div>
                </c:when>
                <c:otherwise>
                    <div style="overflow-x:auto">
                        <table style="width:100%;border-collapse:collapse;font-size:0.95rem">
                            <thead>
                                <tr style="background:var(--bg);text-align:left">
                                    <th style="padding:0.75rem 1rem;border-bottom:2px solid var(--border)">#</th>
                                    <th style="padding:0.75rem 1rem;border-bottom:2px solid var(--border)">Name</th>
                                    <th style="padding:0.75rem 1rem;border-bottom:2px solid var(--border)">Email</th>
                                    <th style="padding:0.75rem 1rem;border-bottom:2px solid var(--border)">Phone</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="u" items="${users}" varStatus="s">
                                    <tr style="border-bottom:1px solid var(--border)">
                                        <td style="padding:0.75rem 1rem;color:var(--muted)">${s.count}</td>
                                        <td style="padding:0.75rem 1rem;font-weight:600">${u.fullName}</td>
                                        <td style="padding:0.75rem 1rem">${u.email}</td>
                                        <td style="padding:0.75rem 1rem">${u.phone}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="card card-body">
        <p style="color:var(--muted);font-size:0.9rem;margin:0">
            To delete reviews, visit the
            <a href="${pageContext.request.contextPath}/reviews" style="color:var(--primary)">Reviews page</a>
            — as admin you will see a Delete button on every review.
        </p>
    </div>

</div>

<footer style="background:var(--text);color:rgba(255,255,255,0.7);text-align:center;padding:1.5rem;margin-top:3rem">
    <p>&copy; 2024 NepFoods Admin</p>
</footer>
</body>
</html>
