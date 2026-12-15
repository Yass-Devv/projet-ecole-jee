<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Liste des livres</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="livre" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1><c:out value="${empty titreListe ? 'Livres' : titreListe}" /></h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens">
			<a class="bouton" href="${ctx}/livre.jsp">Gérer les livres</a>
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alllivres">Tous</a>
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=livresdispo">Disponibles</a>
		</div>
		<c:choose>
			<c:when test="${empty lesLivres}">
				<p class="vide">Aucun livre à afficher.</p>
			</c:when>
			<c:otherwise>
				<table>
					<thead><tr><th>Cote</th><th>Titre</th><th>Emprunteur</th><th>Date du prêt</th></tr></thead>
					<tbody>
						<c:forEach items="${lesLivres}" var="l">
							<tr>
								<td><c:out value="${l.cote}" /></td>
								<td><c:out value="${l.titre}" /></td>
								<td><c:out value="${empty l.num ? 'disponible' : l.num}" /></td>
								<td><c:out value="${l.datepret}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</c:otherwise>
		</c:choose>
	</main>
</body>
</html>
