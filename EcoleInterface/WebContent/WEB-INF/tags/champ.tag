<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Champ de formulaire. Apres une erreur, la valeur saisie est reprise a la place de la valeur enregistree --%>
<%@ attribute name="nom" required="true" %>
<%@ attribute name="libelle" required="true" %>
<%@ attribute name="valeur" required="false" type="java.lang.Object" %>
<%@ attribute name="type" required="false" %>
<%@ attribute name="aide" required="false" %>
<%@ attribute name="min" required="false" %>
<%@ attribute name="max" required="false" %>
<%@ attribute name="longueur" required="false" %>
<%@ attribute name="facultatif" required="false" type="java.lang.Boolean" %>
<%@ attribute name="auto" required="false" %>
<p class="champ">
	<label for="${nom}">${libelle}<c:if test="${facultatif}"> <small>(facultatif)</small></c:if></label>
	<input id="${nom}" name="${nom}" type="${empty type ? 'text' : type}"
		value="<c:out value="${not empty requestScope.txterro and type != 'password' ? param[nom] : valeur}" />"
		${empty min ? '' : ' min="'.concat(min).concat('"')}
		${empty max ? '' : ' max="'.concat(max).concat('"')}
		${empty longueur ? '' : ' maxlength="'.concat(longueur).concat('"')}
		${empty auto ? '' : ' autocomplete="'.concat(auto).concat('"')}
		${empty aide ? '' : ' aria-describedby="'.concat(nom).concat('-aide"')}
		${facultatif ? '' : ' required'}>
	<c:if test="${not empty aide}"><small id="${nom}-aide" class="aide">${aide}</small></c:if>
</p>
