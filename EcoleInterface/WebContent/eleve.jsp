<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Élèves</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Gestion des élèves</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens">
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alleleves">Liste de tous les élèves</a>
		</div>
		<section class="grille">
			<div class="carte">
				<h2>Ajouter un élève</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="addeleve">
					<label for="a-num">Numéro</label>
					<input id="a-num" type="text" name="numelev" maxlength="100" required>
					<label for="a-nom">Nom</label>
					<input id="a-nom" type="text" name="nomelev" maxlength="50" required>
					<label for="a-age">Âge <span class="aide">(1 à 127)</span></label>
					<input id="a-age" type="number" name="agelev" min="1" max="127" required>
					<label for="a-adr">Adresse</label>
					<input id="a-adr" type="text" name="adresselev" maxlength="200">
					<button type="submit">Ajouter</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rechercher un élève</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="getelevebynum">
					<label for="r-num">Numéro</label>
					<input id="r-num" type="text" name="numelev" required>
					<button type="submit">Rechercher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Modifier l'adresse</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updateeleve">
					<label for="m-num">Numéro</label>
					<input id="m-num" type="text" name="numelev" required>
					<label for="m-adr">Nouvelle adresse</label>
					<input id="m-adr" type="text" name="adresselev" maxlength="200" required>
					<button type="submit">Modifier</button>
				</form>
			</div>
			<div class="carte">
				<h2>Supprimer un élève</h2>
				<p>Refusé si l'élève occupe une chambre, a un livre ou des inscriptions.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="deleteEleveBynum">
					<label for="s-num">Numéro</label>
					<input id="s-num" type="text" name="numelev" required>
					<button type="submit" class="danger">Supprimer</button>
				</form>
			</div>
		</section>
	</main>
</body>
</html>
