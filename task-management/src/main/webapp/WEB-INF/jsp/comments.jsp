<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>タスク・コメント | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<div class="page-title"><h1><c:out value="${task.task().taskName()}"/></h1><a class="button secondary" href="${pageContext.request.contextPath}/tasks">戻る</a></div>
<section class="panel"><dl class="task-detail">
  <div><dt>カテゴリ</dt><dd><c:out value="${task.categoryName()}"/></dd></div>
  <div><dt>期限</dt><dd><c:out value="${task.task().limitDate()}"/></dd></div>
  <div><dt>担当者</dt><dd><c:out value="${task.assigneeName()}"/></dd></div>
  <div><dt>ステータス</dt><dd><c:out value="${task.statusName()}"/></dd></div>
  <div class="wide"><dt>メモ</dt><dd class="preserve"><c:out value="${task.task().memo()}"/></dd></div>
</dl></section>
<section class="panel comments">
<h2>コメント</h2>
<c:if test="${not empty message}"><p class="notice" role="status"><c:out value="${message}"/></p></c:if><c:if test="${not empty emptyMessage}"><p class="empty"><c:out value="${emptyMessage}"/></p></c:if>
<c:forEach var="row" items="${comments}">
  <article class="comment">
    <div class="comment-header"><strong><c:out value="${row.authorName()}"/></strong><time><c:out value="${row.postedAt()}"/></time></div>
    <p class="preserve"><c:out value="${row.comment().comment()}"/></p>
    <c:if test="${actor.userId() eq row.comment().userId()}">
      <form method="post" action="${pageContext.request.contextPath}/tasks/comments/delete" data-confirm='<c:out value="${confirmMessage}"/>'>
        <input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'><input type="hidden" name="taskId" value="${task.task().taskId()}">
        <input type="hidden" name="commentId" value="${row.comment().commentId()}">
        <button class="secondary danger-text" type="submit" disabled>削除</button>
      </form>
    </c:if>
  </article>
</c:forEach>
<form class="form-stack comment-form" method="post" action="${pageContext.request.contextPath}/tasks/comments/new">
  <input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'><input type="hidden" name="taskId" value="${task.task().taskId()}">
  <div><label for="comment">新規コメント</label><textarea id="comment" name="comment" rows="3" required><c:out value="${comment}"/></textarea><c:if test="${not empty fieldMessages.comment}"><small class="field-error" id="comment-error"><c:out value="${fieldMessages.comment}"/></small></c:if></div>
  <button type="submit">投稿</button>
</form>
</section>
<script src="${pageContext.request.contextPath}/assets/comments.js" defer></script>
</main>
</body>
</html>
