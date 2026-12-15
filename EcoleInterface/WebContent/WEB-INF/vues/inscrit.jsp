<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Inscription de ${lInscrit.nomEleve}" rubrique="inscrit">
	<div class="actions">
		<e:lien action="allinscrits" classe="bouton secondaire">Toutes les inscriptions</e:lien>
		<c:if test="${admin}"><e:formulaire action="deleteinscrit"><input type="hidden" name="code" value="<c:out value="${lInscrit.code}" />"><input type="hidden" name="num" value="<c:out value="${lInscrit.num}" />"><button class="danger">Annuler l'inscription</button></e:formulaire></c:if>
	</div>
	<section class="grille large">
		<div class="carte"><h2>Informations</h2><dl><dt>Élève</dt><dd><e:lien action="getelevebynum" nom="numelev" valeur="${lInscrit.num}"><c:out value="${lInscrit.nomEleve}" /></e:lien></dd><dt>UV</dt><dd><e:lien action="getuvbycode" nom="code" valeur="${lInscrit.code}"><c:out value="${empty lInscrit.intituleUv ? lInscrit.code : lInscrit.intituleUv}" /></e:lien></dd><dt>Note</dt><dd>${empty lInscrit.note ? 'Non noté' : lInscrit.note}</dd></dl></div>
		<c:if test="${admin}"><div class="carte"><h2>Noter</h2>
			<e:formulaire action="updatenote" classe="colonne"><input type="hidden" name="code" value="<c:out value="${lInscrit.code}" />"><input type="hidden" name="num" value="<c:out value="${lInscrit.num}" />">
				<e:champ nom="note" libelle="Note sur 20" valeur="${lInscrit.note}" facultatif="true" aide="Laisser vide pour effacer la note." /><button>Enregistrer</button></e:formulaire></div></c:if>
	</section>
</e:page>
