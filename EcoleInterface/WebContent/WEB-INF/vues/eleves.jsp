<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Élèves" rubrique="eleve">
	<c:if test="${admin}"><p><e:lien action="neweleve" classe="bouton">Ajouter un élève</e:lien></p></c:if>
	<e:recherche action="alleleves" indication="Nom, numéro ou adresse" nombre="${fn:length(lesEleves)}" />
	<c:choose>
		<c:when test="${empty lesEleves}"><p class="vide">Aucun élève ne correspond.</p></c:when>
		<c:otherwise>
			<div class="tableau"><table>
				<thead><tr>
					<e:tri action="alleleves" colonne="nom" libelle="Nom" defaut="true" /><e:tri action="alleleves" colonne="num" libelle="Numéro" />
					<e:tri action="alleleves" colonne="age" libelle="Âge" /><e:tri action="alleleves" colonne="adresse" libelle="Adresse" />
					<e:tri action="alleleves" colonne="no" libelle="Chambre" /><c:if test="${admin}"><th scope="col">Actions</th></c:if>
				</tr></thead>
				<tbody><c:forEach var="el" items="${lesEleves}"><tr>
					<td><e:lien action="getelevebynum" nom="numelev" valeur="${el.num}"><c:out value="${el.nom}" /></e:lien></td>
					<td><c:out value="${el.num}" /></td><td>${el.age}</td><td><c:out value="${el.adresse}" /></td>
					<td><c:choose><c:when test="${el.no > 0}"><e:lien action="getchambrebyno" nom="no" valeur="${el.no}">${el.no}</e:lien></c:when><c:otherwise>Aucune</c:otherwise></c:choose></td>
					<c:if test="${admin}"><td><e:lien action="editeleve" nom="numelev" valeur="${el.num}">Modifier</e:lien></td></c:if>
				</tr></c:forEach></tbody>
			</table></div>
		</c:otherwise>
	</c:choose>
</e:page>
