<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Livres" rubrique="livre">
	<c:if test="${admin}"><p><e:lien action="newlivre" classe="bouton">Ajouter un livre</e:lien></p></c:if>
	<e:recherche action="alllivres" indication="Titre ou cote" nombre="${fn:length(lesLivres)}">
		<label for="etat">Afficher</label><select id="etat" name="etat"><option value="">tous</option><option value="disponible" ${etat == 'disponible' ? 'selected' : ''}>disponibles</option><option value="emprunte" ${etat == 'emprunte' ? 'selected' : ''}>empruntés</option></select>
	</e:recherche>
	<c:choose>
		<c:when test="${empty lesLivres}"><p class="vide">Aucun livre ne correspond.</p></c:when>
		<c:otherwise>
			<div class="tableau"><table>
				<thead><tr><e:tri action="alllivres" colonne="titre" libelle="Titre" defaut="true" /><e:tri action="alllivres" colonne="cote" libelle="Cote" /><e:tri action="alllivres" colonne="num" libelle="État" /><e:tri action="alllivres" colonne="datepret" libelle="Emprunté le" /><c:if test="${admin}"><th scope="col">Actions</th></c:if></tr></thead>
				<tbody><c:forEach var="l" items="${lesLivres}"><tr>
					<td><e:lien action="getlivrebycote" nom="cote" valeur="${l.cote}"><c:out value="${l.titre}" /></e:lien></td><td><c:out value="${l.cote}" /></td>
					<td><c:choose><c:when test="${empty l.num}"><span class="etat libre">Disponible</span></c:when><c:otherwise><span class="etat occupe">Emprunté</span> par <e:lien action="getelevebynum" nom="numelev" valeur="${l.num}"><c:out value="${l.num}" /></e:lien></c:otherwise></c:choose></td>
					<td><fmt:formatDate value="${l.datepret}" pattern="dd/MM/yyyy" /></td>
					<c:if test="${admin}"><td><e:lien action="editlivre" nom="cote" valeur="${l.cote}">Modifier</e:lien></td></c:if>
				</tr></c:forEach></tbody>
			</table></div>
		</c:otherwise>
	</c:choose>
</e:page>
