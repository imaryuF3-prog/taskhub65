<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>タスク削除確認 | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<section class="panel form-panel">
<h1>タスク削除確認</h1>
<c:if test="${not empty message}"><p class="notice warning" role="status"><c:out value="${message}"/></p></c:if>
<h2><c:out value="${task.task().taskName()}"/></h2>
<dl class="task-detail">
  <div><dt>カテゴリ</dt><dd><c:out value="${task.categoryName()}"/></dd></div>
  <div><dt>期限</dt><dd><c:out value="${task.task().limitDate()}"/></dd></div>
  <div><dt>担当者</dt><dd><c:out value="${task.assigneeName()}"/></dd></div>
  <div><dt>ステータス</dt><dd><c:out value="${task.statusName()}"/></dd></div>
  <div class="wide"><dt>メモ</dt><dd class="preserve"><c:out value="${task.task().memo()}"/></dd></div>
</dl>
<form method="post" action="${pageContext.request.contextPath}/tasks/delete" class="actions">
  <input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'><input type="hidden" name="taskId" value="${task.task().taskId()}">
  <button class="danger" type="submit">削除を確定</button><a class="button secondary" href="${pageContext.request.contextPath}/tasks">取消</a>
</form>
</section>
</main>
</body>
</html>
