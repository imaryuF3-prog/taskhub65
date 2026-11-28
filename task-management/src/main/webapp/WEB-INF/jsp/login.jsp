<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>ログイン | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<section class="panel narrow">
  <h1>ログイン</h1>
  <c:if test="${not empty message}"><p class="notice" role="status"><c:out value="${message}"/></p></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login" class="form-stack">
    <input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'>
    <div><label for="userId">ユーザID</label><input id="userId" type="text" name="userId" value='<c:out value="${userId}"/>' required autocomplete="username"><c:if test="${not empty fieldMessages.userId}"><small class="field-error" id="userId-error"><c:out value="${fieldMessages.userId}"/></small></c:if></div>
    <div><label for="password">パスワード</label><input id="password" type="password" name="password" required autocomplete="current-password"><c:if test="${not empty fieldMessages.password}"><small class="field-error" id="password-error"><c:out value="${fieldMessages.password}"/></small></c:if></div>
    <button type="submit">ログイン</button>
  </form>
</section>
</main>
</body>
</html>
