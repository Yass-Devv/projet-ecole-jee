<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>École - Accueil</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="accueil" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Gestion de l'école</h1>
		<p>Choisissez une rubrique dans la barre de navigation ou utilisez les accès rapides ci-dessous.</p>
		<section class="grille">
			<div class="carte">
				<h2>Élèves</h2>
				<p>Ajout, recherche, modification d'adresse, suppression.</p>
				<div class="liens">
					<a class="bouton" href="${ctx}/eleve.jsp">Gérer</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alleleves">Liste</a>
				</div>
			</div>
			<div class="carte">
				<h2>Chambres</h2>
				<p>Ajout, prix, affectation / libération d'un occupant, suppression.</p>
				<div class="liens">
					<a class="bouton" href="${ctx}/chambre.jsp">Gérer</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=allchambres">Liste</a>
				</div>
			</div>
			<div class="carte">
				<h2>Livres</h2>
				<p>Catalogue, emprunts et retours.</p>
				<div class="liens">
					<a class="bouton" href="${ctx}/livre.jsp">Gérer</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alllivres">Liste</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=livresdispo">Disponibles</a>
				</div>
			</div>
			<div class="carte">
				<h2>UV</h2>
				<p>Unités de valeur : heures et coordinateur.</p>
				<div class="liens">
					<a class="bouton" href="${ctx}/uv.jsp">Gérer</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alluvs">Liste</a>
				</div>
			</div>
			<div class="carte">
				<h2>Inscriptions</h2>
				<p>Inscription des élèves aux UV et saisie des notes.</p>
				<div class="liens">
					<a class="bouton" href="${ctx}/inscrit.jsp">Gérer</a>
					<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=allinscrits">Liste</a>
				</div>
			</div>
		</section>
	</main>
</body>
</html>
