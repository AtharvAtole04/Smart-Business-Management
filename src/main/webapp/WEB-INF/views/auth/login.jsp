<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in | Smart Business</title>
    <style>
        * {box-sizing:border-box}
        body {margin:0; min-height:100vh; display:grid; place-items:center; background:#f2f5f9;
              color:#172840; font:1rem/1.5 system-ui,sans-serif}
        main {width:min(26rem,92%); padding:2.5rem; background:white; border:1px solid #dae1ec;
              border-radius:1rem; box-shadow:0 12px 36px #1728400c}
        strong {color:#2058bb}
        h1 {margin:.5rem 0 1.5rem; letter-spacing:-.04em}
        label {font-weight:600; font-size:.9rem}
        input, button {width:100%; font:inherit; padding:.7rem; border-radius:.45rem; border:1px solid #acbbcd}
        input {margin:.35rem 0 1.2rem}
        button {color:white; background:#1852b4; border:none; cursor:pointer; font-weight:600}
        button:hover {background:#113f8c}
        [role=alert] {color:#aa2731}
    </style>
</head>
<body>
<main>
    <strong>Smart Business Management</strong>
    <h1>Sign in</h1>
    <c:choose>
        <c:when test="${param.error != null}"><p role="alert">Sign-in failed. Check your email and password.</p></c:when>
        <c:when test="${param.logout != null}"><p role="status">You’ve signed out.</p></c:when>
    </c:choose>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <label for="email">Email address</label>
        <input id="email" name="email" type="email" maxlength="150" autocomplete="username" required>
        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        <button type="submit">Sign in</button>
    </form>
</main>
</body>
</html>
