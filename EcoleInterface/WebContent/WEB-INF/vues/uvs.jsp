<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Unités de valeur" rubrique="uv">
	<c:if test="${admin}"><p><e:lien action="newuv" classe="bouton">Ajouter une UV</e:lien></p></c:if>
	<e:recherche action="alluvs" indication="Intitulé, code ou responsable" nombre="${fn:length(lesUvs)}" />
	<c:choose>
		<c:when test="${empty lesUvs}"><p class="vide">Aucune UV ne correspond.</p></c:when>
		<c:otherwise>
			<div class="tableau"><table>
				<thead><tr><e:tri action="alluvs" colonne="code" libelle="Code" defaut="true" /><e:tri action="alluvs" colonne="intitule" libelle="Intitulé" /><e:tri action="alluvs" colonne="nbh" libelle="Heures" /><e:tri action="alluvs" colonne="credits" libelle="Crédits" /><e:tri action="alluvs" colonne="coord" libelle="Responsable" /><e:tri action="alluvs" colonne="inscrits" libelle="Inscrits" /><c:if test="${admin}"><th scope="col">Actions</th></c:if></tr></thead>
				<tbody><c:forEach var="u" items="${lesUvs}"><tr>
					<td><e:lien action="getuvbycode" nom="code" valeur="${u.code}"><c:out value="${u.code}" /></e:lien></td><td><c:out value="${u.intitule}" /></td><td>${u.nbh}</td><td>${u.credits}</td><td><c:out value="${u.coord}" /></td>
					<td>${u.inscrits} / ${u.capacite}<c:if test="${u.complete}"> <span class="etat occupe">Complète</span></c:if></td>
					<c:if test="${admin}"><td><e:lien action="edituv" nom="code" valeur="${u.code}">Modifier</e:lien></td></c:if>
				</tr></c:forEach></tbody>
			</table></div>
		</c:otherwise>
	</c:choose>
</e:page>
