<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>タスク一覧 | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<div class="page-title"><h1>タスク一覧</h1><a class="button secondary" href="${pageContext.request.contextPath}/menu">メニュー</a></div>
<c:if test="${not empty message}"><p class="notice" role="status"><c:out value="${message}"/></p></c:if>
<c:if test="${not empty emptyMessage}"><p class="empty"><c:out value="${emptyMessage}"/></p></c:if>
<c:if test="${not empty tasks}">
<div class="table-wrap">
<table>
  <thead><tr><th scope="col">タスク名</th><th scope="col">カテゴリ</th><th scope="col">期限</th><th scope="col">担当者</th><th scope="col">ステータス</th><th scope="col">メモ</th><th scope="col">操作</th></tr></thead>
  <tbody>
  <c:forEach var="row" items="${tasks}">
    <tr>
      <th scope="row"><a href="${pageContext.request.contextPath}/tasks/comments?id=${row.task().taskId()}"><c:out value="${row.task().taskName()}"/></a></th>
      <td><c:out value="${row.categoryName()}"/></td><td class="nowrap"><c:out value="${row.task().limitDate()}"/></td>
      <td><c:out value="${row.assigneeName()}"/></td><td><c:out value="${row.statusName()}"/></td><td class="preserve"><c:out value="${row.task().memo()}"/></td>
      <td class="nowrap"><c:if test="${actor.userId() eq row.task().userId()}">
        <a class="row-action" href="${pageContext.request.contextPath}/tasks/edit?id=${row.task().taskId()}">編集</a>
        <a class="row-action danger-text" href="${pageContext.request.contextPath}/tasks/delete?id=${row.task().taskId()}">削除</a>
      </c:if></td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
</c:if>
</main>
</body>
</html>
