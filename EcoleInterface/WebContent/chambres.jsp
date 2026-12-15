<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Liste des chambres</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="chambre" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1><c:out value="${empty titreListe ? 'Chambres' : titreListe}" /></h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens"><a class="bouton" href="${ctx}/chambre.jsp">Gérer les chambres</a></div>
		<c:choose>
			<c:when test="${empty lesChambres}">
				<p class="vide">Aucune chambre à afficher.</p>
			</c:when>
			<c:otherwise>
				<table>
					<thead><tr><th>Numéro</th><th>Prix</th><th>Occupant</th><th></th></tr></thead>
					<tbody>
						<c:forEach items="${lesChambres}" var="ch">
							<tr>
								<td><c:out value="${ch.no}" /></td>
								<td><c:out value="${ch.prix}" /> &euro;</td>
								<td><c:out value="${empty ch.num ? 'libre' : ch.num}" /></td>
								<td>
									<c:url var="urlVoir" value="/ControleurPrincipal">
										<c:param name="idaction" value="getchambrebyno" />
										<c:param name="no" value="${ch.no}" />
									</c:url>
									<a href="${urlVoir}">Détail</a>
								</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</c:otherwise>
		</c:choose>
	</main>
</body>
</html>
