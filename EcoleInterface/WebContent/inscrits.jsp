<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Liste des inscriptions</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="inscrit" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1><c:out value="${empty titreListe ? 'Inscriptions' : titreListe}" /></h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens">
			<a class="bouton" href="${ctx}/inscrit.jsp">Gérer les inscriptions</a>
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=allinscrits">Toutes</a>
		</div>
		<c:choose>
			<c:when test="${empty lesInscrits}">
				<p class="vide">Aucune inscription à afficher.</p>
			</c:when>
			<c:otherwise>
				<table>
					<thead><tr><th>UV</th><th>Élève</th><th>Note</th></tr></thead>
					<tbody>
						<c:forEach items="${lesInscrits}" var="i">
							<tr>
								<td><c:out value="${i.code}" /></td>
								<td><c:out value="${i.num}" /></td>
								<td><c:out value="${empty i.note ? 'non noté' : i.note}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</c:otherwise>
		</c:choose>
	</main>
</body>
</html>
