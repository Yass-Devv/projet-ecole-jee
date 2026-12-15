<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Livres</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="livre" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Gestion des livres</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>

		<c:if test="${not empty leLivre}">
			<table class="detail">
				<tr><th>Cote</th><td><c:out value="${leLivre.cote}" /></td></tr>
				<tr><th>Titre</th><td><c:out value="${leLivre.titre}" /></td></tr>
				<tr><th>Emprunteur</th>
					<td><c:out value="${empty leLivre.num ? 'disponible' : leLivre.num}" /></td></tr>
				<c:if test="${not empty leLivre.datepret}">
					<tr><th>Date du prêt</th><td><c:out value="${leLivre.datepret}" /></td></tr>
				</c:if>
			</table>
		</c:if>

		<div class="liens">
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alllivres">Tous les livres</a>
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=livresdispo">Livres disponibles</a>
		</div>

		<section class="grille">
			<div class="carte">
				<h2>Ajouter un livre</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="addlivre">
					<label for="a-cote">Cote</label>
					<input id="a-cote" type="text" name="cote" maxlength="100" required>
					<label for="a-titre">Titre</label>
					<input id="a-titre" type="text" name="titre" maxlength="100" required>
					<button type="submit">Ajouter</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rechercher un livre</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="getlivrebycote">
					<label for="r-cote">Cote</label>
					<input id="r-cote" type="text" name="cote" required>
					<button type="submit">Rechercher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Emprunter</h2>
				<p>La date du prêt est la date du jour.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="emprunterlivre">
					<label for="e-cote">Cote</label>
					<input id="e-cote" type="text" name="cote" required>
					<label for="e-num">Élève emprunteur</label>
					<input id="e-num" type="text" name="num" required>
					<button type="submit">Emprunter</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rendre</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="rendrelivre">
					<label for="d-cote">Cote</label>
					<input id="d-cote" type="text" name="cote" required>
					<button type="submit">Enregistrer le retour</button>
				</form>
			</div>
			<div class="carte">
				<h2>Supprimer un livre</h2>
				<p>Refusé si le livre est en cours d'emprunt.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="deletelivrebycote">
					<label for="s-cote">Cote</label>
					<input id="s-cote" type="text" name="cote" required>
					<button type="submit" class="danger">Supprimer</button>
				</form>
			</div>
		</section>
	</main>
</body>
</html>
