<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Liste des UV</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="uv" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1><c:out value="${empty titreListe ? 'UV' : titreListe}" /></h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens"><a class="bouton" href="${ctx}/uv.jsp">Gérer les UV</a></div>
		<c:choose>
			<c:when test="${empty lesUvs}">
				<p class="vide">Aucune UV à afficher.</p>
			</c:when>
			<c:otherwise>
				<table>
					<thead><tr><th>Code</th><th>Heures</th><th>Coordinateur</th><th></th></tr></thead>
					<tbody>
						<c:forEach items="${lesUvs}" var="u">
							<tr>
								<td><c:out value="${u.code}" /></td>
								<td><c:out value="${u.nbh}" /></td>
								<td><c:out value="${empty u.coord ? 'aucun' : u.coord}" /></td>
								<td>
									<c:url var="urlInscrits" value="/ControleurPrincipal">
										<c:param name="idaction" value="inscritsbyuv" />
										<c:param name="code" value="${u.code}" />
									</c:url>
									<a href="${urlInscrits}">Inscrits</a>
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
