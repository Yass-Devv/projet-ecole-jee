<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="ancien" value="${empty lUv ? param.ancien : lUv.code}" />
<e:page titre="${empty ancien ? 'Ajouter une UV' : 'Modifier une UV'}" rubrique="uv">
	<e:formulaire action="${empty ancien ? 'adduv' : 'updateuv'}" classe="carte etroit">
		<c:if test="${not empty ancien}"><input type="hidden" name="ancien" value="<c:out value="${ancien}" />"></c:if>
		<e:champ nom="code" libelle="Code" valeur="${lUv.code}" longueur="100" aide="Le changer met aussi à jour les inscriptions." />
		<e:champ nom="intitule" libelle="Intitulé" valeur="${lUv.intitule}" longueur="150" />
		<e:champ nom="nbh" libelle="Nombre d'heures" type="number" valeur="${lUv.nbh}" min="1" max="127" />
		<e:champ nom="credits" libelle="Crédits" type="number" valeur="${lUv.credits}" min="0" max="60" />
		<e:champ nom="capacite" libelle="Nombre de places" type="number" valeur="${empty lUv ? 30 : lUv.capacite}" min="1" max="500" />
		<e:champ nom="coord" libelle="Responsable" valeur="${lUv.coord}" longueur="255" facultatif="true" />
		<div class="actions"><button>Enregistrer</button><e:lien action="alluvs" classe="bouton secondaire">Annuler</e:lien></div>
	</e:formulaire>
</e:page>
