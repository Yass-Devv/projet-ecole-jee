<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="${titreListe}" rubrique="inscrit">
	<c:if test="${admin}"><p><e:lien action="newinscrit" classe="bouton">Nouvelle inscription</e:lien></p></c:if>
	<e:recherche action="allinscrits" indication="Élève ou UV" nombre="${fn:length(lesInscrits)}">
		<label for="etat">Afficher</label><select id="etat" name="etat"><option value="">toutes</option><option value="note" ${param.etat == 'note' ? 'selected' : ''}>notées</option><option value="nonnote" ${param.etat == 'nonnote' ? 'selected' : ''}>non notées</option></select>
	</e:recherche>
	<c:choose>
		<c:when test="${empty lesInscrits}"><p class="vide">Aucune inscription ne correspond.</p></c:when>
		<c:otherwise>
			<div class="tableau"><table>
				<thead><tr><e:tri action="allinscrits" colonne="code" libelle="UV" defaut="true" /><e:tri action="allinscrits" colonne="nom" libelle="Élève" /><e:tri action="allinscrits" colonne="note" libelle="Note" /><th scope="col">Inscription</th></tr></thead>
				<tbody><c:forEach var="i" items="${lesInscrits}"><tr>
					<td><e:lien action="getuvbycode" nom="code" valeur="${i.code}"><c:out value="${empty i.intituleUv ? i.code : i.intituleUv}" /></e:lien></td><td><e:lien action="getelevebynum" nom="numelev" valeur="${i.num}"><c:out value="${i.nomEleve}" /></e:lien></td>
					<td>${empty i.note ? 'Non noté' : i.note}</td><td><e:lien action="getinscrit" nom="code" valeur="${i.code}" nom2="num" valeur2="${i.num}">${admin ? 'Noter ou annuler' : 'Détail'}</e:lien></td>
				</tr></c:forEach></tbody>
			</table></div>
		</c:otherwise>
	</c:choose>
</e:page>
