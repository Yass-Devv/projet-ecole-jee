package com.s4m.jee.ecole.inter.controleur;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.s4m.jee.ecole.inter.metier.ChambreMetier;
import com.s4m.jee.ecole.inter.metier.EleveMetier;
import com.s4m.jee.ecole.inter.metier.InscritMetier;
import com.s4m.jee.ecole.inter.metier.LivreMetier;
import com.s4m.jee.ecole.inter.metier.MetierSupport;
import com.s4m.jee.ecole.inter.metier.UvMetier;

/**
 * Controleur unique de l'application (architecture MVC 2).
 *
 * <p>Toutes les requetes des formulaires arrivent ici avec un parametre {@code idaction}.
 * L'action est recherchee (sans tenir compte de la casse) dans la table {@link #ROUTES},
 * le traitement metier correspondant est execute et la requete est transmise (forward)
 * a la JSP qu'il retourne.</p>
 * <ul>
 *   <li>{@code idaction} absent ou vide : redirection vers {@code /index.jsp} ;</li>
 *   <li>{@code idaction} inconnu : forward vers {@code /WEB-INF/error.jsp} avec un message ;</li>
 *   <li>exception imprevue dans un traitement : forward vers la page d'erreur (jamais d'erreur HTTP 500).</li>
 * </ul>
 */
@WebServlet(urlPatterns = { "/ControleurPrincipal", "/MainServlet" })
public class ControleurPrincipal extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/** Page d'accueil (cible si {@code idaction} est absent). */
	public static final String PAGE_INDEX = "/index.jsp";

	/** Table de routage : action (en minuscules) vers traitement metier retournant la JSP cible. */
	private static final Map<String, Function<HttpServletRequest, String>> ROUTES = new LinkedHashMap<>();

	static {
		/* Eleve */
		ROUTES.put("addeleve", EleveMetier::processAddEleve);
		ROUTES.put("getelevebynum", EleveMetier::processGetEleveBynum);
		ROUTES.put("alleleves", EleveMetier::processGetAllEleves);
		ROUTES.put("getalleleves", EleveMetier::processGetAllEleves); // ancien nom (alleleveform.jsp)
		ROUTES.put("updateeleve", EleveMetier::processUpdateEleve);
		ROUTES.put("deleteelevebynum", EleveMetier::processDeleteEleve);
		/* Chambre */
		ROUTES.put("addchambre", ChambreMetier::processAddChambre);
		ROUTES.put("getchambrebyno", ChambreMetier::processGetChambreByNo);
		ROUTES.put("allchambres", ChambreMetier::processGetAllChambres);
		ROUTES.put("updatechambre", ChambreMetier::processUpdateChambre);
		ROUTES.put("deletechambrebyno", ChambreMetier::processDeleteChambre);
		/* Livre */
		ROUTES.put("addlivre", LivreMetier::processAddLivre);
		ROUTES.put("getlivrebycote", LivreMetier::processGetLivreByCote);
		ROUTES.put("alllivres", LivreMetier::processGetAllLivres);
		ROUTES.put("livresdispo", LivreMetier::processGetLivresDisponibles);
		ROUTES.put("emprunterlivre", LivreMetier::processEmprunterLivre);
		ROUTES.put("rendrelivre", LivreMetier::processRendreLivre);
		ROUTES.put("deletelivrebycote", LivreMetier::processDeleteLivre);
		/* Uv */
		ROUTES.put("adduv", UvMetier::processAddUv);
		ROUTES.put("getuvbycode", UvMetier::processGetUvByCode);
		ROUTES.put("alluvs", UvMetier::processGetAllUvs);
		ROUTES.put("updateuv", UvMetier::processUpdateUv);
		ROUTES.put("deleteuvbycode", UvMetier::processDeleteUv);
		/* Inscrit */
		ROUTES.put("addinscrit", InscritMetier::processAddInscrit);
		ROUTES.put("getinscrit", InscritMetier::processGetInscrit);
		ROUTES.put("allinscrits", InscritMetier::processGetAllInscrits);
		ROUTES.put("inscritsbyeleve", InscritMetier::processGetInscritsByEleve);
		ROUTES.put("inscritsbyuv", InscritMetier::processGetInscritsByUv);
		ROUTES.put("updatenote", InscritMetier::processUpdateNote);
		ROUTES.put("deleteinscrit", InscritMetier::processDeleteInscrit);
	}

	/** Constructeur par defaut (instancie par le conteneur de servlets). */
	public ControleurPrincipal() {
		super();
	}

	/**
	 * Normalise une valeur d'{@code idaction} : espaces supprimes, minuscules.
	 *
	 * @param idaction valeur brute (peut etre {@code null})
	 * @return l'action normalisee, chaine vide si absente
	 */
	public static String normaliser(String idaction) {
		return idaction == null ? "" : idaction.trim().toLowerCase(Locale.ROOT);
	}

	/**
	 * Recherche le traitement associe a une action.
	 *
	 * @param idaction valeur du parametre {@code idaction} (casse indifferente)
	 * @return le traitement, ou {@code null} si l'action est absente ou inconnue
	 */
	public static Function<HttpServletRequest, String> trouverTraitement(String idaction) {
		return ROUTES.get(normaliser(idaction));
	}

	/**
	 * Liste des actions reconnues par le controleur.
	 *
	 * @return ensemble non modifiable des actions (en minuscules)
	 */
	public static Set<String> actionsDisponibles() {
		return Collections.unmodifiableSet(ROUTES.keySet());
	}

	/**
	 * Aiguille la requete vers le traitement metier puis vers la JSP correspondante.
	 *
	 * @param request  requete HTTP
	 * @param response reponse HTTP
	 * @throws ServletException en cas d'erreur du forward
	 * @throws IOException      en cas d'erreur d'entree/sortie
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8"); // avant toute lecture de parametre (accents)
		String idaction = request.getParameter("idaction");

		if (normaliser(idaction).isEmpty()) {
			response.sendRedirect(request.getContextPath() + PAGE_INDEX);
			return;
		}

		Function<HttpServletRequest, String> traitement = trouverTraitement(idaction);
		String pagejsp;
		if (traitement == null) {
			request.setAttribute(MetierSupport.ATTR_ERREUR_TECHNIQUE, "Action inconnue : " + idaction);
			pagejsp = MetierSupport.PAGE_ERREUR;
		} else {
			try {
				pagejsp = traitement.apply(request);
			} catch (RuntimeException e) {
				log("Erreur inattendue pour l'action " + idaction, e);
				request.setAttribute(MetierSupport.ATTR_ERREUR_TECHNIQUE,
						"Erreur inattendue lors de l'action " + idaction + " : " + e.getClass().getSimpleName());
				pagejsp = MetierSupport.PAGE_ERREUR;
			}
			if (pagejsp == null) {
				request.setAttribute(MetierSupport.ATTR_ERREUR_TECHNIQUE, "Aucune page de resultat pour l'action " + idaction);
				pagejsp = MetierSupport.PAGE_ERREUR;
			}
		}
		this.getServletContext().getRequestDispatcher(pagejsp).forward(request, response);
	}

	/**
	 * Les formulaires en POST suivent le meme traitement qu'en GET.
	 *
	 * @param request  requete HTTP
	 * @param response reponse HTTP
	 * @throws ServletException en cas d'erreur du forward
	 * @throws IOException      en cas d'erreur d'entree/sortie
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doGet(request, response);
	}
}
