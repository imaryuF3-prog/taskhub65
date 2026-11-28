<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>メニュー | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<section class="panel">
  <h1>メニュー</h1>
  <div class="actions"><a class="button secondary" href="${pageContext.request.contextPath}/tasks">タスク一覧</a><a class="button" href="${pageContext.request.contextPath}/tasks/new">タスク登録</a></div>
  <form class="logout" method="post" action="${pageContext.request.contextPath}/logout"><input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'><button class="secondary" type="submit">ログアウト</button></form>
</section>
</main>
</body>
</html>
