package com.s4m.jee.ecole.inter.test;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Doublures de test (sans conteneur ni base de donnees) des objets de l'API Servlet,
 * construites avec {@link Proxy} : requete avec parametres/attributs, reponse qui memorise
 * la redirection, contexte qui memorise la page cible du forward.
 */
final class RequeteFactice {

	/** Chemin de contexte simule. */
	static final String CONTEXTE = "/EcoleInterface";

	/** Parametres de la requete. */
	final Map<String, String> parametres = new HashMap<>();
	/** Attributs poses sur la requete. */
	final Map<String, Object> attributs = new HashMap<>();
	/** Page cible du dernier forward ({@code null} si aucun). */
	String pageForward;
	/** URL de la derniere redirection ({@code null} si aucune). */
	String redirection;

	/**
	 * Cree une requete factice a partir de couples nom / valeur.
	 *
	 * @param couples nom1, valeur1, nom2, valeur2...
	 * @return la requete factice
	 */
	static RequeteFactice avec(String... couples) {
		RequeteFactice r = new RequeteFactice();
		for (int i = 0; i + 1 < couples.length; i += 2) {
			r.parametres.put(couples[i], couples[i + 1]);
		}
		return r;
	}

	/** @return la requete HTTP simulee */
	HttpServletRequest requete() {
		return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { HttpServletRequest.class }, (proxy, m, args) -> {
					switch (m.getName()) {
					case "getParameter":
						return parametres.get((String) args[0]);
					case "getAttribute":
						return attributs.get((String) args[0]);
					case "setAttribute":
						if (args[1] == null) {
							attributs.remove((String) args[0]);
						} else {
							attributs.put((String) args[0], args[1]);
						}
						return null;
					case "removeAttribute":
						attributs.remove((String) args[0]);
						return null;
					case "getContextPath":
						return CONTEXTE;
					case "getMethod":
						return "GET";
					case "getProtocol":
						return "HTTP/1.1";
					case "getCharacterEncoding":
						return "UTF-8";
					case "toString":
						return "RequeteFactice" + parametres;
					default:
						return defaut(m.getReturnType());
					}
				});
	}

	/** @return la reponse HTTP simulee (memorise {@code sendRedirect}) */
	HttpServletResponse reponse() {
		return (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { HttpServletResponse.class }, (proxy, m, args) -> {
					if ("sendRedirect".equals(m.getName())) {
						redirection = (String) args[0];
						return null;
					}
					return defaut(m.getReturnType());
				});
	}

	/** @return une configuration de servlet dont le contexte memorise la page du forward */
	ServletConfig config() {
		RequestDispatcher dispatcher = (RequestDispatcher) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { RequestDispatcher.class }, (proxy, m, args) -> defaut(m.getReturnType()));
		ServletContext contexte = (ServletContext) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { ServletContext.class }, (proxy, m, args) -> {
					if ("getRequestDispatcher".equals(m.getName())) {
						pageForward = (String) args[0];
						return dispatcher;
					}
					return defaut(m.getReturnType());
				});
		return (ServletConfig) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { ServletConfig.class }, (proxy, m, args) -> {
					switch (m.getName()) {
					case "getServletContext":
						return contexte;
					case "getServletName":
						return "ControleurPrincipal";
					case "getInitParameterNames":
						return Collections.emptyEnumeration();
					default:
						return defaut(m.getReturnType());
					}
				});
	}

	/**
	 * Valeur neutre pour un type de retour (evite les NullPointerException sur les primitifs).
	 *
	 * @param type type de retour
	 * @return 0, false ou null selon le type
	 */
	private static Object defaut(Class<?> type) {
		if (type == boolean.class) {
			return false;
		}
		if (type == int.class || type == long.class || type == short.class || type == byte.class) {
			return type == long.class ? 0L : 0;
		}
		if (type == double.class || type == float.class) {
			return 0.0;
		}
		return null;
	}

	/** @return le message d'erreur de saisie pose par le metier ({@code txterro}) */
	String erreurSaisie() {
		return (String) attributs.get("txterro");
	}
}
