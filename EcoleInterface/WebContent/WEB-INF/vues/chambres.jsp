<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Chambres" rubrique="chambre">
	<c:if test="${admin}"><p><e:lien action="newchambre" classe="bouton">Ajouter une chambre</e:lien></p></c:if>
	<e:recherche action="allchambres" indication="Numéro" nombre="${fn:length(lesChambres)}">
		<label for="etat">Afficher</label><select id="etat" name="etat"><option value="">toutes</option><option value="libre" ${param.etat == 'libre' ? 'selected' : ''}>avec une place libre</option></select>
	</e:recherche>
	<c:choose>
		<c:when test="${empty lesChambres}"><p class="vide">Aucune chambre ne correspond.</p></c:when>
		<c:otherwise>
			<div class="tableau"><table>
				<thead><tr><e:tri action="allchambres" colonne="no" libelle="Chambre" defaut="true" /><e:tri action="allchambres" colonne="prix" libelle="Prix" /><e:tri action="allchambres" colonne="occupants" libelle="Occupation" /><th scope="col">État</th><c:if test="${admin}"><th scope="col">Actions</th></c:if></tr></thead>
				<tbody><c:forEach var="ch" items="${lesChambres}"><tr>
					<td><e:lien action="getchambrebyno" nom="no" valeur="${ch.no}">Chambre ${ch.no}</e:lien></td>
					<td><fmt:formatNumber value="${ch.prix}" minFractionDigits="2" maxFractionDigits="2" /> €</td><td>${ch.occupants} / ${ch.capacite}</td>
					<td><span class="etat ${ch.complete ? 'occupe' : 'libre'}">${ch.complete ? 'Complète' : 'Places libres'}</span></td>
					<c:if test="${admin}"><td><e:lien action="editchambre" nom="no" valeur="${ch.no}">Modifier</e:lien></td></c:if>
				</tr></c:forEach></tbody>
			</table></div>
		</c:otherwise>
	</c:choose>
</e:page>
