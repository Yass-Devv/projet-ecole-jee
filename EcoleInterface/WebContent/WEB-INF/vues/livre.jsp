<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="${leLivre.titre}" rubrique="livre">
	<div class="actions">
		<e:lien action="alllivres" classe="bouton secondaire">Tous les livres</e:lien>
		<c:if test="${admin}">
			<e:lien action="editlivre" nom="cote" valeur="${leLivre.cote}" classe="bouton">Modifier</e:lien>
			<e:formulaire action="deletelivrebycote"><input type="hidden" name="cote" value="<c:out value="${leLivre.cote}" />"><button class="danger">Supprimer</button></e:formulaire>
		</c:if>
	</div>
	<section class="grille large">
		<div class="carte"><h2>Informations</h2><dl><dt>Cote</dt><dd><c:out value="${leLivre.cote}" /></dd><dt>État</dt><dd><span class="etat ${empty leLivre.num ? 'libre' : 'occupe'}">${empty leLivre.num ? 'Disponible' : 'Emprunté'}</span></dd></dl></div>
		<div class="carte"><h2>Emprunt</h2>
			<c:choose>
				<c:when test="${not empty leLivre.num}">
					<p>Emprunté par <e:lien action="getelevebynum" nom="numelev" valeur="${leLivre.num}"><c:out value="${leLivre.num}" /></e:lien> depuis le <fmt:formatDate value="${leLivre.datepret}" pattern="dd/MM/yyyy" />.</p>
					<c:if test="${admin}"><e:formulaire action="rendrelivre"><input type="hidden" name="cote" value="<c:out value="${leLivre.cote}" />"><button>Enregistrer le retour</button></e:formulaire></c:if>
				</c:when>
				<c:when test="${admin}">
					<e:formulaire action="emprunterlivre" classe="colonne"><input type="hidden" name="cote" value="<c:out value="${leLivre.cote}" />"><label for="num">Prêter à</label>
						<select id="num" name="num" required><option value="">Choisir un élève…</option><c:forEach var="el" items="${lesEleves}"><option value="<c:out value="${el.num}" />"><c:out value="${el.nom}" /></option></c:forEach></select><button>Prêter</button></e:formulaire>
				</c:when>
				<c:otherwise><p>Ce livre est disponible à la bibliothèque.</p></c:otherwise>
			</c:choose>
		</div>
	</section>
	<h2>Historique des emprunts</h2>
	<c:choose><c:when test="${empty historique}"><p class="vide">Ce livre n'a jamais été emprunté.</p></c:when><c:otherwise>
		<div class="tableau"><table><thead><tr><th scope="col">Élève</th><th scope="col">Emprunté le</th><th scope="col">Rendu le</th></tr></thead>
			<tbody><c:forEach var="m" items="${historique}"><tr><td><e:lien action="getelevebynum" nom="numelev" valeur="${m.num}"><c:out value="${m.nom}" /></e:lien></td><td><fmt:formatDate value="${m.dateEmprunt}" pattern="dd/MM/yyyy" /></td><td><c:choose><c:when test="${empty m.dateRetour}"><span class="etat attente">En cours</span></c:when><c:otherwise><fmt:formatDate value="${m.dateRetour}" pattern="dd/MM/yyyy" /></c:otherwise></c:choose></td></tr></c:forEach></tbody></table></div>
	</c:otherwise></c:choose>
</e:page>
