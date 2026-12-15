<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="ancien" value="${empty leLivre ? param.ancien : leLivre.cote}" />
<e:page titre="${empty ancien ? 'Ajouter un livre' : 'Modifier un livre'}" rubrique="livre">
	<e:formulaire action="${empty ancien ? 'addlivre' : 'updatelivre'}" classe="carte etroit">
		<c:if test="${not empty ancien}"><input type="hidden" name="ancien" value="<c:out value="${ancien}" />"></c:if>
		<e:champ nom="cote" libelle="Cote" valeur="${leLivre.cote}" longueur="100" aide="Référence unique du livre." />
		<e:champ nom="titre" libelle="Titre" valeur="${leLivre.titre}" longueur="100" />
		<div class="actions"><button>Enregistrer</button><e:lien action="alllivres" classe="bouton secondaire">Annuler</e:lien></div>
	</e:formulaire>
</e:page>
