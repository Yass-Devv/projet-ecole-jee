<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>UV</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="uv" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Gestion des unités de valeur</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>

		<c:if test="${not empty laUv}">
			<table class="detail">
				<tr><th>Code</th><td><c:out value="${laUv.code}" /></td></tr>
				<tr><th>Nombre d'heures</th><td><c:out value="${laUv.nbh}" /></td></tr>
				<tr><th>Coordinateur</th>
					<td><c:out value="${empty laUv.coord ? 'aucun' : laUv.coord}" /></td></tr>
			</table>
		</c:if>

		<div class="liens">
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alluvs">Liste de toutes les UV</a>
		</div>

		<section class="grille">
			<div class="carte">
				<h2>Ajouter une UV</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="adduv">
					<label for="a-code">Code</label>
					<input id="a-code" type="text" name="code" maxlength="100" required>
					<label for="a-nbh">Nombre d'heures <span class="aide">(1 à 127)</span></label>
					<input id="a-nbh" type="number" name="nbh" min="1" max="127" required>
					<label for="a-coord">Coordinateur <span class="aide">(facultatif)</span></label>
					<input id="a-coord" type="text" name="coord" maxlength="255">
					<button type="submit">Ajouter</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rechercher une UV</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="getuvbycode">
					<label for="r-code">Code</label>
					<input id="r-code" type="text" name="code" required>
					<button type="submit">Rechercher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Modifier les heures</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updateuv">
					<label for="h-code">Code</label>
					<input id="h-code" type="text" name="code" required>
					<label for="h-nbh">Nombre d'heures <span class="aide">(1 à 127)</span></label>
					<input id="h-nbh" type="number" name="nbh" min="1" max="127" required>
					<button type="submit">Modifier</button>
				</form>
			</div>
			<div class="carte">
				<h2>Modifier le coordinateur</h2>
				<p>Laisser vide pour retirer le coordinateur.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updateuv">
					<label for="c-code">Code</label>
					<input id="c-code" type="text" name="code" required>
					<label for="c-coord">Coordinateur</label>
					<input id="c-coord" type="text" name="coord" maxlength="255">
					<button type="submit">Modifier</button>
				</form>
			</div>
			<div class="carte">
				<h2>Supprimer une UV</h2>
				<p>Refusé si des élèves y sont inscrits.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="deleteuvbycode">
					<label for="s-code">Code</label>
					<input id="s-code" type="text" name="code" required>
					<button type="submit" class="danger">Supprimer</button>
				</form>
			</div>
		</section>
	</main>
</body>
</html>
