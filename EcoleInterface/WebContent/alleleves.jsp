<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>All Eleve</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Liste de tous les élèves</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens"><a class="bouton" href="${ctx}/eleve.jsp">Gérer les élèves</a></div>
		<c:choose>
			<c:when test="${empty allelevs}">
				<p class="vide">Aucun élève à afficher.</p>
			</c:when>
			<c:otherwise>
				<table>
					<thead>
						<tr><th>Numéro</th><th>Nom</th><th>Âge</th><th>Adresse</th><th>Chambre</th><th></th></tr>
					</thead>
					<tbody>
						<c:forEach items="${allelevs}" var="ele">
							<tr>
								<td><c:out value="${ele.num}" /></td>
								<td><c:out value="${ele.nom}" /></td>
								<td><c:out value="${ele.age}" /></td>
								<td><c:out value="${ele.adresse}" /></td>
								<td><c:out value="${ele.no > 0 ? ele.no : '-'}" /></td>
								<td>
									<c:url var="urlInscr" value="/ControleurPrincipal">
										<c:param name="idaction" value="inscritsbyeleve" />
										<c:param name="num" value="${ele.num}" />
									</c:url>
									<a href="${urlInscr}">Inscriptions</a>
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
