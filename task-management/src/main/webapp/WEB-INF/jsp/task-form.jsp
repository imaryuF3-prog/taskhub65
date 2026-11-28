<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>タスク入力 | タスク管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
<header class="site-header"><div class="shell header-content"><span>タスク管理</span>
  <c:if test="${not empty actor}"><span class="identity"><c:out value="${actor.userName()}"/></span></c:if>
</div></header>
<main class="shell">
<c:set var="editing" value="${formMode eq 'edit'}"/>
<section class="panel form-panel">
  <h1>${editing ? 'タスク編集' : 'タスク登録'}</h1>
  <form class="form-stack" method="post" action="${pageContext.request.contextPath}/tasks/${editing ? 'edit' : 'new'}">
    <input type="hidden" name="csrfToken" value='<c:out value="${csrfToken}"/>'>
    <c:if test="${editing}"><input type="hidden" name="taskId" value="${taskForm.taskId()}"></c:if>
    <div><label for="taskName">タスク名</label><input id="taskName" type="text" name="taskName" value='<c:out value="${taskForm.taskName()}"/>' required><c:if test="${not empty fieldMessages.taskName}"><small class="field-error" id="taskName-error"><c:out value="${fieldMessages.taskName}"/></small></c:if></div>
    <div class="form-grid">
      <div><label for="categoryId">カテゴリ</label>
<select id="categoryId" name="categoryId" required>
  <option value="">選択してください</option>
  <c:forEach var="choice" items="${categories}">
    <c:choose>
      <c:when test="${taskForm.categoryId() eq choice.categoryId().toString()}"><option selected value='<c:out value="${choice.categoryId()}"/>'><c:out value="${choice.categoryName()}"/></option></c:when>
      <c:otherwise><option value='<c:out value="${choice.categoryId()}"/>'><c:out value="${choice.categoryName()}"/></option></c:otherwise>
    </c:choose>
  </c:forEach>
</select><c:if test="${not empty fieldMessages.categoryId}"><small class="field-error" id="categoryId-error"><c:out value="${fieldMessages.categoryId}"/></small></c:if></div>
      <div><label for="limitDate">期限（任意）</label>
        <c:choose>
          <c:when test="${editing}"><input id="limitDate" type="date" name="limitDate" value='<c:out value="${taskForm.limitDate()}"/>' ></c:when>
          <c:otherwise><input id="limitDate" type="date" name="limitDate" value='<c:out value="${taskForm.limitDate()}"/>' min="${today}"></c:otherwise>
        </c:choose><c:if test="${not empty fieldMessages.limitDate}"><small class="field-error" id="limitDate-error"><c:out value="${fieldMessages.limitDate}"/></small></c:if>
      </div>
      <div><label for="userId">担当者</label>
<select id="userId" name="userId" required>
  <option value="">選択してください</option>
  <c:forEach var="choice" items="${users}">
    <c:choose>
      <c:when test="${taskForm.userId() eq choice.userId()}"><option selected value='<c:out value="${choice.userId()}"/>'><c:out value="${choice.userName()}"/></option></c:when>
      <c:otherwise><option value='<c:out value="${choice.userId()}"/>'><c:out value="${choice.userName()}"/></option></c:otherwise>
    </c:choose>
  </c:forEach>
</select><c:if test="${not empty fieldMessages.userId}"><small class="field-error" id="userId-error"><c:out value="${fieldMessages.userId}"/></small></c:if></div>
      <div><label for="statusCode">ステータス</label>
<select id="statusCode" name="statusCode" required>
  <option value="">選択してください</option>
  <c:forEach var="choice" items="${statuses}">
    <c:choose>
      <c:when test="${taskForm.statusCode() eq choice.statusCode()}"><option selected value='<c:out value="${choice.statusCode()}"/>'><c:out value="${choice.statusName()}"/></option></c:when>
      <c:otherwise><option value='<c:out value="${choice.statusCode()}"/>'><c:out value="${choice.statusName()}"/></option></c:otherwise>
    </c:choose>
  </c:forEach>
</select><c:if test="${not empty fieldMessages.statusCode}"><small class="field-error" id="statusCode-error"><c:out value="${fieldMessages.statusCode}"/></small></c:if></div>
    </div>
    <div><label for="memo">メモ（任意）</label><textarea id="memo" name="memo" rows="4"><c:out value="${taskForm.memo()}"/></textarea><c:if test="${not empty fieldMessages.memo}"><small class="field-error" id="memo-error"><c:out value="${fieldMessages.memo}"/></small></c:if></div>
    <div class="actions">
      <button type="submit">${editing ? '保存' : '登録'}</button>
      <a class="button secondary" href="${pageContext.request.contextPath}/${editing ? 'tasks' : 'menu'}">${editing ? '取消' : '戻る'}</a>
    </div>
  </form>
</section>
</main>
</body>
</html>
