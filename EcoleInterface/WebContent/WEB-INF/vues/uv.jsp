<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="${empty lUv.intitule ? lUv.code : lUv.intitule}" rubrique="uv">
	<div class="actions">
		<e:lien action="alluvs" classe="bouton secondaire">Toutes les UV</e:lien>
		<c:if test="${admin}">
			<e:lien action="edituv" nom="code" valeur="${lUv.code}" classe="bouton">Modifier</e:lien>
			<e:formulaire action="deleteuvbycode"><input type="hidden" name="code" value="<c:out value="${lUv.code}" />"><button class="danger">Supprimer</button></e:formulaire>
		</c:if>
	</div>
	<div class="carte"><h2>Informations</h2>
		<dl><dt>Code</dt><dd><c:out value="${lUv.code}" /></dd><dt>Heures</dt><dd>${lUv.nbh}</dd><dt>Crédits</dt><dd>${lUv.credits}</dd><dt>Responsable</dt><dd><c:out value="${empty lUv.coord ? 'Aucun' : lUv.coord}" /></dd><dt>Inscrits</dt><dd>${lUv.inscrits} / ${lUv.capacite} <meter min="0" max="${lUv.capacite}" value="${lUv.inscrits}">${lUv.inscrits}</meter></dd></dl>
	</div>
	<h2>Élèves inscrits</h2>
	<c:if test="${admin}"><p><c:choose><c:when test="${lUv.complete}">L'UV est complète.</c:when><c:otherwise><e:lien action="newinscrit" nom="code" valeur="${lUv.code}" classe="bouton">Inscrire un élève</e:lien></c:otherwise></c:choose></p></c:if>
	<c:choose><c:when test="${empty lesInscrits}"><p class="vide">Aucun élève inscrit.</p></c:when><c:otherwise>
		<div class="tableau"><table><thead><tr><th scope="col">Élève</th><th scope="col">Note</th><th scope="col">Inscription</th></tr></thead>
			<tbody><c:forEach var="i" items="${lesInscrits}"><tr><td><e:lien action="getelevebynum" nom="numelev" valeur="${i.num}"><c:out value="${i.nomEleve}" /></e:lien></td><td>${empty i.note ? 'Non noté' : i.note}</td><td><e:lien action="getinscrit" nom="code" valeur="${i.code}" nom2="num" valeur2="${i.num}">${admin ? 'Noter ou annuler' : 'Détail'}</e:lien></td></tr></c:forEach></tbody></table></div>
	</c:otherwise></c:choose>
</e:page>
