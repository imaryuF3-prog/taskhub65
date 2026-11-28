<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>操作エラー | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<section class="panel form-panel">
<h1>操作エラー</h1>
<c:if test="${not empty message}"><p class="notice warning" role="status"><c:out value="${message}"/></p></c:if>
<c:choose>
  <c:when test="${not empty actor}"><a class="button secondary" href="${pageContext.request.contextPath}/tasks">一覧へ</a></c:when>
  <c:otherwise><a class="button secondary" href="${pageContext.request.contextPath}/login">ログインへ</a></c:otherwise>
</c:choose>
</section>
</main>
</body>
</html>
